package com.example.crypto

import java.security.SecureRandom
import java.util.Locale
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.math.max
import kotlin.math.min

/**
 * Deterministic Provably Fair outcome engine using SHA-256 commitment + HMAC-SHA256(serverSeed, clientSeed:nonce).
 */
object ProvablyFairEngine {
    private val secureRandom = SecureRandom()

    fun generateServerSeed(): String {
        val bytes = ByteArray(32)
        secureRandom.nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(Locale.US, it) }
    }

    fun generateClientSeed(): String {
        val bytes = ByteArray(8)
        secureRandom.nextBytes(bytes)
        return "fb-${bytes.joinToString("") { "%02x".format(Locale.US, it) }}"
    }

    fun hashSeed(serverSeed: String): String = CryptoTransactionEngine.sha256(serverSeed)

    fun hmacHex(serverSeed: String, clientSeed: String, nonce: Long, cursor: Int = 0): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(serverSeed.toByteArray(Charsets.UTF_8), "HmacSHA256"))
        val message = "$clientSeed:$nonce:$cursor"
        return mac.doFinal(message.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(Locale.US, it) }
    }

    private fun floatFromHex(hex: String, offset: Int = 0): Double {
        val slice = hex.substring(offset, offset + 8)
        val value = slice.toLong(16)
        return value.toDouble() / 4294967296.0
    }

    /**
     * Classic crash multiplier curve with 4% house edge.
     */
    fun computeCrashMultiplier(serverSeed: String, clientSeed: String, nonce: Long): Double {
        val hex = hmacHex(serverSeed, clientSeed, nonce)
        val h = hex.substring(0, 13).toLong(16)
        // 1 in 25 instant 1.00x crash
        if (h % 25L == 0L) return 1.00
        val e = 4503599627370496.0 // 2^52
        val raw = (100.0 * e - h) / (e - h)
        val result = max(1.01, (raw / 100.0))
        return min(100.0, kotlin.math.floor(result * 100.0) / 100.0)
    }

    /**
     * 20 unique drawn Keno numbers from 1..80.
     */
    fun computeKenoDraw(serverSeed: String, clientSeed: String, nonce: Long): List<Int> {
        val pool = (1..80).toMutableList()
        val picked = mutableListOf<Int>()
        var cursor = 0
        while (picked.size < 20 && pool.isNotEmpty()) {
            val hex = hmacHex(serverSeed, clientSeed, nonce, cursor++)
            var offset = 0
            while (offset + 8 <= hex.length && picked.size < 20) {
                val r = floatFromHex(hex, offset)
                val idx = (r * pool.size).toInt().coerceIn(0, pool.lastIndex)
                picked.add(pool.removeAt(idx))
                offset += 8
            }
        }
        return picked
    }

    /**
     * Full shuffled 1..75 Bingo sequence.
     */
    fun computeBingoDraw(serverSeed: String, clientSeed: String, nonce: Long): List<Int> {
        val pool = (1..75).toMutableList()
        val order = mutableListOf<Int>()
        var cursor = 0
        while (pool.isNotEmpty()) {
            val hex = hmacHex(serverSeed, clientSeed, nonce, cursor++)
            var offset = 0
            while (offset + 8 <= hex.length && pool.isNotEmpty()) {
                val r = floatFromHex(hex, offset)
                val idx = (r * pool.size).toInt().coerceIn(0, pool.lastIndex)
                order.add(pool.removeAt(idx))
                offset += 8
            }
        }
        return order
    }

    /**
     * Plinko directions: true = right, false = left for each row.
     */
    fun computePlinkoPath(serverSeed: String, clientSeed: String, nonce: Long, rows: Int = 8): List<Boolean> {
        val hex = hmacHex(serverSeed, clientSeed, nonce, 0)
        return (0 until rows).map { i ->
            val byteVal = hex.substring(i * 2, i * 2 + 2).toInt(16)
            byteVal % 2 == 1
        }
    }

    /**
     * European Roulette number 0..36.
     */
    fun computeRouletteNumber(serverSeed: String, clientSeed: String, nonce: Long): Int {
        val hex = hmacHex(serverSeed, clientSeed, nonce, 0)
        return (floatFromHex(hex, 0) * 37.0).toInt().coerceIn(0, 36)
    }

    /**
     * 3x3 Slot reels symbol indices 0..5.
     */
    fun computeSlotReels(serverSeed: String, clientSeed: String, nonce: Long): List<Int> {
        val hex = hmacHex(serverSeed, clientSeed, nonce, 0)
        return (0 until 9).map { i ->
            val valByte = hex.substring(i * 2, i * 2 + 2).toInt(16)
            // Weighted toward lower symbols for balanced gameplay
            when (valByte % 16) {
                0, 1, 2, 3 -> 0
                4, 5, 6, 7 -> 1
                8, 9, 10 -> 2
                11, 12 -> 3
                13, 14 -> 4
                else -> 5 // Jackpot wild/crown
            }
        }
    }

    /**
     * Chicken Road / Step Crash: returns the lane index (1..7) where trap hits, or 8 if all safe!
     */
    fun computeSafeLanes(serverSeed: String, clientSeed: String, nonce: Long, riskMode: Int): Int {
        val hex = hmacHex(serverSeed, clientSeed, nonce, 0)
        val failChance = when (riskMode) {
            0 -> 0.20 // Easy
            1 -> 0.30 // Medium
            else -> 0.42 // Hard
        }
        var safeCount = 0
        for (lane in 0 until 7) {
            val r = floatFromHex(hex, lane * 8)
            if (r < failChance) break
            safeCount++
        }
        return safeCount
    }
}
