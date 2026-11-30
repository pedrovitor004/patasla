package com.example.patasla.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.patasla.data.local.dao.FavoritePetDao
import com.example.patasla.data.local.entity.FavoritePetEntity

@Database(entities = [FavoritePetEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoritePets(): FavoritePetDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, AppDatabase::class.java, "patasla.db"
            ).build().also { instance = it }
        }
    }
}
