package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        ProductEntity::class,
        CartItemEntity::class,
        WishlistItemEntity::class,
        OrderEntity::class,
        ChatMessageEntity::class,
        AiRecommendationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TirumalaDatabase : RoomDatabase() {
    abstract fun tirumalaDao(): TirumalaDao

    companion object {
        @Volatile
        private var INSTANCE: TirumalaDatabase? = null

        fun getDatabase(context: Context): TirumalaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TirumalaDatabase::class.java,
                    "tirumala_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
