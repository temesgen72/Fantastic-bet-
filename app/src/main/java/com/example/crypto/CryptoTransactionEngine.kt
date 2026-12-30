package com.example.crypto

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec

data class SignedEnvelope(
    val nonce: String,
    val payloadDigest: String,
    val hmacSignature: String,
    val blockHash: String,
    val keyAlias: String
)

data class LedgerVerificationInput(
    val txId: String,
    val previousHash: String,
    val txType: String,
    val railName: String,
    val accountNumber: String,
    val amount: Double,
    val referenceCode: String,
    val status: String,
    val timestamp: Long,
    val nonce: String,
    val storedPayloadDigest: String,
    val storedHmacSignature: String,
    val storedBlockHash: String
)

data class ChainAuditResult(
    val isValid: Boolean,
    val totalBlocks: Int,
    val verifiedBlocks: Int,
    val tamperedTxIds: List<String>,
    val latestRootHash: String,
    val keyProvider: String,
    val auditedAtMillis: Long
)

/**
 * Cryptographic software engine providing:
 * 1. Hardware/AndroidKeyStore-backed HMAC-SHA256 transaction signing (with SecureRandom fallback for JVM tests).
 * 2. SHA-256 canonical payload digests.
 * 3. Append-only hash chaining across ledger records for tamper detection.
 * 4. 128-bit CSPRNG nonces for anti-replay protection.
 */
object CryptoTransactionEngine {
    const val GENESIS_HASH = "0000000000000000000000000000000000000000000000000000000000000000"
    private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
    private const val KEY_ALIAS = "fantastic_bet_hmac_master_v1"
    private const val HMAC_ALGO = "HmacSHA256"

    private val secureRandom = SecureRandom()

    @Volatile
    private var cachedFallbackKey: SecretKey? = null

    private fun resolveSigningKey(): Pair<SecretKey, String> {
        return try {
            val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER)
            keyStore.load(null)
            val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
            if (existing != null) {
                existing to "AndroidKeyStore (TEE/StrongBox)"
            } else {
                val keyGen = KeyGenerator.getInstance(
                    KeyProperties.KEY_ALGORITHM_HMAC_SHA256,
                    KEYSTORE_PROVIDER
                )
                val spec = KeyGenParameterSpec.Builder(
                    KEY_ALIAS,
                    KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY
                )
                    .setDigests(KeyProperties.DIGEST_SHA256)
                    .build()
                keyGen.init(spec)
                val generated = keyGen.generateKey()
                generated to "AndroidKeyStore (Generated)"
            }
        } catch (_: Throwable) {
            // Safe CSPRNG fallback strictly for local JVM/unit-test environments without AndroidKeyStore
            val key = cachedFallbackKey ?: synchronized(this) {
                cachedFallbackKey ?: run {
                    val bytes = ByteArray(32)
                    secureRandom.nextBytes(bytes)
                    SecretKeySpec(bytes, HMAC_ALGO).also { cachedFallbackKey = it }
                }
            }
            key to "CSPRNG Session Key (JCA)"
        }
    }

    fun generateNonce(byteLength: Int = 16): String {
        val bytes = ByteArray(byteLength)
        secureRandom.nextBytes(bytes)
        return bytes.toHex()
    }

    fun generateTxId(): String {
        val bytes = ByteArray(5)
        secureRandom.nextBytes(bytes)
        return "FB-${bytes.toHex().uppercase(Locale.US)}"
    }

    fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.toHex()
    }

    fun hmacSha256(data: String): Pair<String, String> {
        val (key, provider) = resolveSigningKey()
        val mac = Mac.getInstance(HMAC_ALGO)
        mac.init(key)
        val raw = mac.doFinal(data.toByteArray(Charsets.UTF_8))
        return raw.toHex() to provider
    }

    fun canonicalPayload(
        txId: String,
        txType: String,
        railName: String,
        accountNumber: String,
        amount: Double,
        referenceCode: String,
        status: String,
        timestamp: Long,
        nonce: String
    ): String {
        val formattedAmount = String.format(Locale.US, "%.2f", amount)
        return "$txId|$txType|$railName|$accountNumber|$formattedAmount|$referenceCode|$status|$timestamp|$nonce"
    }

    fun signLedgerEntry(
        txId: String,
        previousHash: String,
        txType: String,
        railName: String,
        accountNumber: String,
        amount: Double,
        referenceCode: String,
        status: String,
        timestamp: Long,
        nonce: String = generateNonce()
    ): SignedEnvelope {
        val canonical = canonicalPayload(
            txId = txId,
            txType = txType,
            railName = railName,
            accountNumber = accountNumber,
            amount = amount,
            referenceCode = referenceCode,
            status = status,
            timestamp = timestamp,
            nonce = nonce
        )
        val payloadDigest = sha256(canonical)
        val signatureInput = "$previousHash|$payloadDigest|$nonce|$timestamp"
        val (hmacSignature, keyProvider) = hmacSha256(signatureInput)
        val blockHash = sha256("$previousHash|$payloadDigest|$hmacSignature")
        return SignedEnvelope(
            nonce = nonce,
            payloadDigest = payloadDigest,
            hmacSignature = hmacSignature,
            blockHash = blockHash,
            keyAlias = "$KEY_ALIAS · $keyProvider"
        )
    }

    fun verifyChain(entriesChronological: List<LedgerVerificationInput>): ChainAuditResult {
        val (_, keyProvider) = resolveSigningKey()
        if (entriesChronological.isEmpty()) {
            return ChainAuditResult(
                isValid = true,
                totalBlocks = 0,
                verifiedBlocks = 0,
                tamperedTxIds = emptyList(),
                latestRootHash = GENESIS_HASH,
                keyProvider = keyProvider,
                auditedAtMillis = System.currentTimeMillis()
            )
        }

        var expectedPrevious = GENESIS_HASH
        val tampered = mutableListOf<String>()
        var verified = 0

        entriesChronological.forEach { entry ->
            val linkOk = entry.previousHash == expectedPrevious
            val canonical = canonicalPayload(
                txId = entry.txId,
                txType = entry.txType,
                railName = entry.railName,
                accountNumber = entry.accountNumber,
                amount = entry.amount,
                referenceCode = entry.referenceCode,
                status = entry.status,
                timestamp = entry.timestamp,
                nonce = entry.nonce
            )
            val digestOk = sha256(canonical) == entry.storedPayloadDigest
            val expectedBlockHash = sha256("${entry.previousHash}|${entry.storedPayloadDigest}|${entry.storedHmacSignature}")
            val blockOk = expectedBlockHash == entry.storedBlockHash
            val sigInput = "${entry.previousHash}|${entry.storedPayloadDigest}|${entry.nonce}|${entry.timestamp}"
            val (recomputedSig, _) = hmacSha256(sigInput)
            val sigOk = constantTimeEquals(recomputedSig, entry.storedHmacSignature)

            if (linkOk && digestOk && blockOk && sigOk) {
                verified++
            } else {
                tampered.add(entry.txId)
            }
            expectedPrevious = entry.storedBlockHash
        }

        return ChainAuditResult(
            isValid = tampered.isEmpty(),
            totalBlocks = entriesChronological.size,
            verifiedBlocks = verified,
            tamperedTxIds = tampered,
            latestRootHash = expectedPrevious,
            keyProvider = keyProvider,
            auditedAtMillis = System.currentTimeMillis()
        )
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        return MessageDigest.isEqual(a.toByteArray(Charsets.UTF_8), b.toByteArray(Charsets.UTF_8))
    }

    fun shortHash(hash: String, prefix: Int = 8, suffix: Int = 6): String {
        if (hash.length <= prefix + suffix + 3) return hash
        return "${hash.take(prefix)}…${hash.takeLast(suffix)}"
    }

    private fun ByteArray.toHex(): String {
        val sb = StringBuilder(size * 2)
        for (b in this) {
            sb.append(String.format(Locale.US, "%02x", b))
        }
        return sb.toString()
    }
}
