package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        WalletEntity::class,
        LedgerEntryEntity::class,
        BetRecordEntity::class,
        FavoriteGameEntity::class,
        UsedPromoEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun walletDao(): WalletDao
    abstract fun ledgerDao(): LedgerDao
    abstract fun betRecordDao(): BetRecordDao
    abstract fun favoriteGameDao(): FavoriteGameDao
    abstract fun usedPromoDao(): UsedPromoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "fantastic_bet.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
