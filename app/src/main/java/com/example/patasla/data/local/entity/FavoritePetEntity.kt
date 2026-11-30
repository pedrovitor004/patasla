package com.example.patasla.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_pets")
data class FavoritePetEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val category: String,
    val photoUrl: String?,
    val status: String?
)
