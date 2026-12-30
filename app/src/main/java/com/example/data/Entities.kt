package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wallet")
data class WalletEntity(
    @PrimaryKey val id: Int = 1,
    val memberId: String = "6445734834",
    val memberName: String = "TEMESGEN TEREFE",
    val balanceEtb: Double = 15.00,
    val cashoutAvailableEtb: Double = 0.00,
    val wagerRemainingEtb: Double = 1500.00,
    val dailyLossEtb: Double = 0.00,
    val firstDepositCompleted: Boolean = false,
    val lastLuckySpinMillis: Long = 0L,
    val invitedFriends: Int = 0,
    val clientSeed: String = "fantastic-bet-eth-01",
    val serverSeed: String = "",
    val roundNonce: Long = 1L
)

@Entity(tableName = "ledger_entries")
data class LedgerEntryEntity(
    @PrimaryKey val txId: String,
    val sequenceIndex: Long,
    val previousHash: String,
    val txType: String,
    val railName: String,
    val accountNumber: String,
    val accountHolder: String,
    val amount: Double,
    val referenceCode: String,
    val status: String,
    val timestamp: Long,
    val nonce: String,
    val payloadDigest: String,
    val hmacSignature: String,
    val blockHash: String,
    val note: String
)

@Entity(tableName = "bet_records")
data class BetRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val gameId: String,
    val gameTitle: String,
    val betAmount: Double,
    val multiplier: Double,
    val payoutAmount: Double,
    val serverSeedHash: String,
    val clientSeed: String,
    val nonce: Long,
    val timestamp: Long
)

@Entity(tableName = "favorite_games")
data class FavoriteGameEntity(
    @PrimaryKey val gameId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "used_promos")
data class UsedPromoEntity(
    @PrimaryKey val code: String,
    val redeemedAt: Long = System.currentTimeMillis()
)
