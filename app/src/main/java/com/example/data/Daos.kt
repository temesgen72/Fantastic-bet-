package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WalletDao {
    @Query("SELECT * FROM wallet WHERE id = 1")
    fun observeWallet(): Flow<WalletEntity?>

    @Query("SELECT * FROM wallet WHERE id = 1")
    suspend fun getWallet(): WalletEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(wallet: WalletEntity)

    @Update
    suspend fun update(wallet: WalletEntity)
}

@Dao
interface LedgerDao {
    @Query("SELECT * FROM ledger_entries ORDER BY sequenceIndex DESC")
    fun observeAllDescending(): Flow<List<LedgerEntryEntity>>

    @Query("SELECT * FROM ledger_entries ORDER BY sequenceIndex ASC")
    suspend fun getAllChronological(): List<LedgerEntryEntity>

    @Query("SELECT * FROM ledger_entries ORDER BY sequenceIndex DESC LIMIT 1")
    suspend fun getLatestEntry(): LedgerEntryEntity?

    @Query("SELECT COUNT(*) FROM ledger_entries WHERE referenceCode = :refCode AND referenceCode != ''")
    suspend fun countByReferenceCode(refCode: String): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entry: LedgerEntryEntity)
}

@Dao
interface BetRecordDao {
    @Query("SELECT * FROM bet_records ORDER BY timestamp DESC LIMIT 100")
    fun observeRecentBets(): Flow<List<BetRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: BetRecordEntity)
}

@Dao
interface FavoriteGameDao {
    @Query("SELECT gameId FROM favorite_games")
    fun observeFavoriteIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun add(favorite: FavoriteGameEntity)

    @Query("DELETE FROM favorite_games WHERE gameId = :gameId")
    suspend fun remove(gameId: String)
}

@Dao
interface UsedPromoDao {
    @Query("SELECT code FROM used_promos")
    fun observeUsedCodes(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM used_promos WHERE code = :code")
    suspend fun isUsed(code: String): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun markUsed(promo: UsedPromoEntity)
}
