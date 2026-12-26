package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AccountEntity::class,
        PostEntity::class,
        NotificationEntity::class,
        DirectMessageEntity::class,
        TrendEntity::class,
        WalletTransactionEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class LocalXDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun postDao(): PostDao
    abstract fun notificationDao(): NotificationDao
    abstract fun directMessageDao(): DirectMessageDao
    abstract fun trendDao(): TrendDao
    abstract fun walletDao(): WalletDao

    companion object {
        @Volatile
        private var INSTANCE: LocalXDatabase? = null

        fun getInstance(context: Context): LocalXDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LocalXDatabase::class.java,
                    "localx.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
