package com.example.data

import com.example.crypto.ChainAuditResult
import com.example.crypto.CryptoTransactionEngine
import com.example.crypto.LedgerVerificationInput
import com.example.crypto.ProvablyFairEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.Locale

sealed interface RepoResult<out T> {
    data class Success<T>(val data: T, val message: String) : RepoResult<T>
    data class Error(val message: String) : RepoResult<Nothing>
}

class FantasticBetRepository(private val db: AppDatabase) {
    val walletFlow: Flow<WalletEntity?> = db.walletDao().observeWallet()
    val ledgerFlow: Flow<List<LedgerEntryEntity>> = db.ledgerDao().observeAllDescending()
    val recentBetsFlow: Flow<List<BetRecordEntity>> = db.betRecordDao().observeRecentBets()
    val favoriteIdsFlow: Flow<List<String>> = db.favoriteGameDao().observeFavoriteIds()
    val usedPromoCodesFlow: Flow<List<String>> = db.usedPromoDao().observeUsedCodes()

    suspend fun ensureInitialized() = withContext(Dispatchers.IO) {
        val existing = db.walletDao().getWallet()
        if (existing == null) {
            val serverSeed = ProvablyFairEngine.generateServerSeed()
            val wallet = WalletEntity(
                id = 1,
                memberId = "6445734834",
                memberName = "TEMESGEN TEREFE",
                balanceEtb = 15.00,
                cashoutAvailableEtb = 0.00,
                wagerRemainingEtb = 1500.00,
                clientSeed = ProvablyFairEngine.generateClientSeed(),
                serverSeed = serverSeed,
                roundNonce = 1L
            )
            db.walletDao().upsert(wallet)

            // Create cryptographically signed Genesis welcome bonus block
            appendSignedLedgerEntry(
                txType = TransactionType.BONUS,
                railName = "SYSTEM",
                accountNumber = "GENESIS",
                accountHolder = wallet.memberName,
                amount = 15.00,
                referenceCode = "WELCOME-GENESIS-01",
                status = TransactionStatus.VERIFIED,
                note = "Welcome bonus credit (100x wagering, demo play)"
            )
        }
    }

    private suspend fun appendSignedLedgerEntry(
        txType: TransactionType,
        railName: String,
        accountNumber: String,
        accountHolder: String,
        amount: Double,
        referenceCode: String,
        status: TransactionStatus,
        note: String
    ): LedgerEntryEntity {
        val latest = db.ledgerDao().getLatestEntry()
        val previousHash = latest?.blockHash ?: CryptoTransactionEngine.GENESIS_HASH
        val sequenceIndex = (latest?.sequenceIndex ?: 0L) + 1L
        val txId = CryptoTransactionEngine.generateTxId()
        val timestamp = System.currentTimeMillis()

        val envelope = CryptoTransactionEngine.signLedgerEntry(
            txId = txId,
            previousHash = previousHash,
            txType = txType.name,
            railName = railName,
            accountNumber = accountNumber,
            amount = amount,
            referenceCode = referenceCode,
            status = status.name,
            timestamp = timestamp
        )

        val entity = LedgerEntryEntity(
            txId = txId,
            sequenceIndex = sequenceIndex,
            previousHash = previousHash,
            txType = txType.name,
            railName = railName,
            accountNumber = accountNumber,
            accountHolder = accountHolder,
            amount = amount,
            referenceCode = referenceCode,
            status = status.name,
            timestamp = timestamp,
            nonce = envelope.nonce,
            payloadDigest = envelope.payloadDigest,
            hmacSignature = envelope.hmacSignature,
            blockHash = envelope.blockHash,
            note = note
        )
        db.ledgerDao().insert(entity)
        return entity
    }

    suspend fun submitDeposit(
        rail: PaymentRail,
        amountEtb: Double,
        referenceCode: String,
        instantDemoCredit: Boolean
    ): RepoResult<LedgerEntryEntity> = withContext(Dispatchers.IO) {
        if (amountEtb < 100.0) {
            return@withContext RepoResult.Error("Minimum deposit is 100.00 ETB.")
        }
        val cleanRef = referenceCode.trim().uppercase(Locale.US)
        if (cleanRef.length < 6) {
            return@withContext RepoResult.Error("Enter a valid SMS / FT reference code (min 6 characters).")
        }
        if (db.ledgerDao().countByReferenceCode(cleanRef) > 0) {
            return@withContext RepoResult.Error("Replay blocked: Reference $cleanRef was already signed into the ledger.")
        }

        val wallet = db.walletDao().getWallet() ?: return@withContext RepoResult.Error("Wallet not ready.")
        val status = if (instantDemoCredit) TransactionStatus.SETTLED_LOCAL else TransactionStatus.PENDING_REVIEW
        val firstBonus = if (!wallet.firstDepositCompleted && instantDemoCredit) amountEtb * 0.50 else 0.0

        val note = if (instantDemoCredit) {
            if (firstBonus > 0) {
                "Signed demo credit via ${rail.displayName} (+${"%.2f".format(Locale.US, firstBonus)} ETB 1st deposit bonus)"
            } else {
                "Signed demo credit via ${rail.displayName}"
            }
        } else {
            "Pending manual verification for ${rail.displayName} transfer to ${rail.accountNumber}"
        }

        val entry = appendSignedLedgerEntry(
            txType = TransactionType.DEPOSIT,
            railName = rail.displayName,
            accountNumber = rail.accountNumber,
            accountHolder = rail.accountHolder,
            amount = amountEtb,
            referenceCode = cleanRef,
            status = status,
            note = note
        )

        if (instantDemoCredit) {
            if (firstBonus > 0) {
                appendSignedLedgerEntry(
                    txType = TransactionType.BONUS,
                    railName = "PROMO",
                    accountNumber = rail.accountNumber,
                    accountHolder = rail.accountHolder,
                    amount = firstBonus,
                    referenceCode = "BONUS50-$cleanRef",
                    status = TransactionStatus.SETTLED_LOCAL,
                    note = "+50% First Deposit Cashback Bonus (playable credit)"
                )
            }
            val addedWager = if (firstBonus > 0) firstBonus * 10.0 else 0.0
            db.walletDao().update(
                wallet.copy(
                    balanceEtb = wallet.balanceEtb + amountEtb + firstBonus,
                    cashoutAvailableEtb = wallet.cashoutAvailableEtb + amountEtb,
                    wagerRemainingEtb = (wallet.wagerRemainingEtb - amountEtb).coerceAtLeast(0.0) + addedWager,
                    firstDepositCompleted = true
                )
            )
            RepoResult.Success(
                entry,
                if (firstBonus > 0) {
                    "Signed ${entry.txId}: +${"%.2f".format(Locale.US, amountEtb)} ETB & +${"%.2f".format(Locale.US, firstBonus)} ETB bonus!"
                } else {
                    "Signed ${entry.txId}: +${"%.2f".format(Locale.US, amountEtb)} ETB credited to wallet."
                }
            )
        } else {
            RepoResult.Success(
                entry,
                "Cryptographic receipt ${entry.txId} logged as Pending Verification."
            )
        }
    }

    suspend fun submitWithdrawal(
        rail: PaymentRail,
        holderName: String,
        accountNumber: String,
        amountEtb: Double
    ): RepoResult<LedgerEntryEntity> = withContext(Dispatchers.IO) {
        val cleanName = holderName.trim()
        val cleanAccount = accountNumber.trim()
        if (cleanName.length < 2) {
            return@withContext RepoResult.Error("Enter account holder first/full name.")
        }
        if (cleanAccount.length < 8) {
            return@withContext RepoResult.Error("Enter a valid ${rail.displayName} phone or account number.")
        }
        if (amountEtb < 100.0 || amountEtb > 50_000.0) {
            return@withContext RepoResult.Error("Withdrawal amount must be between 100 and 50,000 ETB.")
        }

        val wallet = db.walletDao().getWallet() ?: return@withContext RepoResult.Error("Wallet not ready.")
        if (amountEtb > wallet.balanceEtb) {
            return@withContext RepoResult.Error("Insufficient balance (${"%.2f".format(Locale.US, wallet.balanceEtb)} ETB available).")
        }

        val ref = "WD-${CryptoTransactionEngine.generateNonce(4).uppercase(Locale.US)}"
        val entry = appendSignedLedgerEntry(
            txType = TransactionType.WITHDRAWAL,
            railName = rail.displayName,
            accountNumber = cleanAccount,
            accountHolder = cleanName.uppercase(Locale.US),
            amount = amountEtb,
            referenceCode = ref,
            status = TransactionStatus.PENDING_REVIEW,
            note = "Signed cashout request to ${rail.displayName} ($cleanAccount)"
        )

        db.walletDao().update(
            wallet.copy(
                balanceEtb = (wallet.balanceEtb - amountEtb).coerceAtLeast(0.0),
                cashoutAvailableEtb = (wallet.cashoutAvailableEtb - amountEtb).coerceAtLeast(0.0)
            )
        )
        RepoResult.Success(
            entry,
            "Cashout signed (${entry.txId}) · Pending review to ${rail.displayName} $cleanAccount"
        )
    }

    suspend fun verifyLedgerChain(): ChainAuditResult = withContext(Dispatchers.IO) {
        val entries = db.ledgerDao().getAllChronological()
        val inputs = entries.map {
            LedgerVerificationInput(
                txId = it.txId,
                previousHash = it.previousHash,
                txType = it.txType,
                railName = it.railName,
                accountNumber = it.accountNumber,
                amount = it.amount,
                referenceCode = it.referenceCode,
                status = it.status,
                timestamp = it.timestamp,
                nonce = it.nonce,
                storedPayloadDigest = it.payloadDigest,
                storedHmacSignature = it.hmacSignature,
                storedBlockHash = it.blockHash
            )
        }
        CryptoTransactionEngine.verifyChain(inputs)
    }

    suspend fun placeBet(amountEtb: Double, gameTitle: String): RepoResult<Pair<String, Long>> =
        withContext(Dispatchers.IO) {
            val wallet = db.walletDao().getWallet() ?: return@withContext RepoResult.Error("Wallet not ready.")
            if (amountEtb <= 0.0) {
                return@withContext RepoResult.Error("Stake must be greater than 0 ETB.")
            }
            if (amountEtb > wallet.balanceEtb) {
                return@withContext RepoResult.Error("Insufficient balance. Tap Deposit to add credits.")
            }
            val nonce = wallet.roundNonce
            val newServerSeed = wallet.serverSeed.ifBlank { ProvablyFairEngine.generateServerSeed() }
            val updated = wallet.copy(
                balanceEtb = (wallet.balanceEtb - amountEtb).coerceAtLeast(0.0),
                wagerRemainingEtb = (wallet.wagerRemainingEtb - amountEtb).coerceAtLeast(0.0),
                dailyLossEtb = wallet.dailyLossEtb + amountEtb,
                serverSeed = newServerSeed,
                roundNonce = nonce + 1L
            )
            db.walletDao().update(updated)
            appendSignedLedgerEntry(
                txType = TransactionType.WAGER,
                railName = "GAME",
                accountNumber = gameTitle.take(18),
                accountHolder = wallet.memberName,
                amount = amountEtb,
                referenceCode = "BET-${nonce}-${CryptoTransactionEngine.generateNonce(3).uppercase(Locale.US)}",
                status = TransactionStatus.VERIFIED,
                note = "Stake placed on $gameTitle (nonce #$nonce)"
            )
            RepoResult.Success(newServerSeed to nonce, "Bet placed")
        }

    suspend fun settleWin(
        gameId: String,
        gameTitle: String,
        betAmount: Double,
        multiplier: Double,
        payoutEtb: Double,
        serverSeed: String,
        clientSeed: String,
        nonce: Long
    ) = withContext(Dispatchers.IO) {
        val wallet = db.walletDao().getWallet() ?: return@withContext
        val serverHash = ProvablyFairEngine.hashSeed(serverSeed)
        db.betRecordDao().insert(
            BetRecordEntity(
                gameId = gameId,
                gameTitle = gameTitle,
                betAmount = betAmount,
                multiplier = multiplier,
                payoutAmount = payoutEtb,
                serverSeedHash = serverHash,
                clientSeed = clientSeed,
                nonce = nonce,
                timestamp = System.currentTimeMillis()
            )
        )
        if (payoutEtb > 0.0) {
            db.walletDao().update(
                wallet.copy(
                    balanceEtb = wallet.balanceEtb + payoutEtb,
                    cashoutAvailableEtb = wallet.cashoutAvailableEtb + payoutEtb,
                    dailyLossEtb = (wallet.dailyLossEtb - payoutEtb).coerceAtLeast(0.0)
                )
            )
            appendSignedLedgerEntry(
                txType = TransactionType.WIN_PAYOUT,
                railName = "GAME",
                accountNumber = gameTitle.take(18),
                accountHolder = wallet.memberName,
                amount = payoutEtb,
                referenceCode = "WIN-${nonce}-${CryptoTransactionEngine.generateNonce(3).uppercase(Locale.US)}",
                status = TransactionStatus.VERIFIED,
                note = "$gameTitle win at ${"%.2f".format(Locale.US, multiplier)}x"
            )
        }
    }

    suspend fun claimDailyCashback(): RepoResult<Double> = withContext(Dispatchers.IO) {
        val wallet = db.walletDao().getWallet() ?: return@withContext RepoResult.Error("Wallet not ready.")
        if (wallet.dailyLossEtb < 100.0) {
            return@withContext RepoResult.Error("Net loss must reach 100 ETB to unlock 10% cashback.")
        }
        val refund = wallet.dailyLossEtb * 0.10
        db.walletDao().update(
            wallet.copy(
                balanceEtb = wallet.balanceEtb + refund,
                dailyLossEtb = 0.0
            )
        )
        appendSignedLedgerEntry(
            txType = TransactionType.CASHBACK,
            railName = "PROMO",
            accountNumber = wallet.memberId,
            accountHolder = wallet.memberName,
            amount = refund,
            referenceCode = "CB-${CryptoTransactionEngine.generateNonce(4).uppercase(Locale.US)}",
            status = TransactionStatus.VERIFIED,
            note = "Daily 10% losses cashback claimed"
        )
        RepoResult.Success(refund, "Claimed ${"%.2f".format(Locale.US, refund)} ETB daily cashback!")
    }

    suspend fun redeemPromoCode(rawCode: String): RepoResult<Double> = withContext(Dispatchers.IO) {
        val code = rawCode.trim().uppercase(Locale.US)
        val promo = GameCatalog.promoCodes.firstOrNull { it.code == code }
            ?: return@withContext RepoResult.Error("Invalid code. Try FANTASTIC20, ABYSSINIA50, or WELCOME100.")
        if (db.usedPromoDao().isUsed(code) > 0) {
            return@withContext RepoResult.Error("Promo code $code has already been redeemed.")
        }
        val wallet = db.walletDao().getWallet() ?: return@withContext RepoResult.Error("Wallet not ready.")
        db.usedPromoDao().markUsed(UsedPromoEntity(code = code))
        db.walletDao().update(wallet.copy(balanceEtb = wallet.balanceEtb + promo.bonusEtb))
        appendSignedLedgerEntry(
            txType = TransactionType.BONUS,
            railName = "VOUCHER",
            accountNumber = code,
            accountHolder = wallet.memberName,
            amount = promo.bonusEtb,
            referenceCode = "VOUCH-$code",
            status = TransactionStatus.VERIFIED,
            note = promo.description
        )
        RepoResult.Success(promo.bonusEtb, "${promo.description} credited!")
    }

    suspend fun claimLuckySpinReward(prizeEtb: Double): RepoResult<Double> = withContext(Dispatchers.IO) {
        val wallet = db.walletDao().getWallet() ?: return@withContext RepoResult.Error("Wallet not ready.")
        val now = System.currentTimeMillis()
        db.walletDao().update(
            wallet.copy(
                balanceEtb = wallet.balanceEtb + prizeEtb,
                lastLuckySpinMillis = now
            )
        )
        if (prizeEtb > 0.0) {
            appendSignedLedgerEntry(
                txType = TransactionType.BONUS,
                railName = "SPIN",
                accountNumber = wallet.memberId,
                accountHolder = wallet.memberName,
                amount = prizeEtb,
                referenceCode = "SPIN-${CryptoTransactionEngine.generateNonce(4).uppercase(Locale.US)}",
                status = TransactionStatus.VERIFIED,
                note = "Daily Lucky Spin Wheel reward"
            )
        }
        RepoResult.Success(
            prizeEtb,
            if (prizeEtb > 0) "Won ${"%.2f".format(Locale.US, prizeEtb)} ETB on Lucky Spin!" else "Better luck on the next spin!"
        )
    }

    suspend fun updateClientSeed(newSeed: String) = withContext(Dispatchers.IO) {
        val clean = newSeed.trim().take(32).ifEmpty { ProvablyFairEngine.generateClientSeed() }
        val wallet = db.walletDao().getWallet() ?: return@withContext
        db.walletDao().update(wallet.copy(clientSeed = clean))
    }

    suspend fun rotateServerSeed(): RepoResult<String> = withContext(Dispatchers.IO) {
        val wallet = db.walletDao().getWallet() ?: return@withContext RepoResult.Error("Wallet not ready.")
        val freshSeed = ProvablyFairEngine.generateServerSeed()
        db.walletDao().update(wallet.copy(serverSeed = freshSeed, roundNonce = 1L))
        RepoResult.Success(ProvablyFairEngine.hashSeed(freshSeed), "Server seed rotated and hashed.")
    }

    suspend fun toggleFavorite(gameId: String, currentlyFavorite: Boolean) = withContext(Dispatchers.IO) {
        if (currentlyFavorite) {
            db.favoriteGameDao().remove(gameId)
        } else {
            db.favoriteGameDao().add(FavoriteGameEntity(gameId = gameId))
        }
    }

    suspend fun incrementInviteCount() = withContext(Dispatchers.IO) {
        val wallet = db.walletDao().getWallet() ?: return@withContext
        db.walletDao().update(wallet.copy(invitedFriends = wallet.invitedFriends + 1))
    }
}
