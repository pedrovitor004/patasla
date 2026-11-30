package com.example.patasla.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.patasla.data.local.entity.FavoritePetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoritePetDao {
    @Query("SELECT * FROM favorite_pets ORDER BY name COLLATE NOCASE, id")
    fun observeAll(): Flow<List<FavoritePetEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_pets WHERE id = :id)")
    suspend fun exists(id: Long): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(pet: FavoritePetEntity)

    @Update
    suspend fun update(pet: FavoritePetEntity)

    @Query("DELETE FROM favorite_pets WHERE id = :id")
    suspend fun remove(id: Long)
}
