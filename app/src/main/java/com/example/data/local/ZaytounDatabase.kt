package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserAccountEntity::class,
        CartItemEntity::class,
        FavoriteEntity::class,
        OrderEntity::class,
        OrderEventEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ZaytounDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun cartDao(): CartDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: ZaytounDatabase? = null

        fun getInstance(context: Context): ZaytounDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ZaytounDatabase::class.java,
                    "zaytoun_bladi_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
