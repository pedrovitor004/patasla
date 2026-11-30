package com.example.patasla.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.patasla.data.local.entity.FavoritePetEntity
import com.example.patasla.ui.components.EmptyContent
import com.example.patasla.ui.components.PetCard

@Composable
fun FavoritesScreen(
    favorites: List<FavoritePetEntity>,
    onOpen: (Long) -> Unit,
    onRemove: (FavoritePetEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    if (favorites.isEmpty()) {
        EmptyContent("Seus favoritos aparecem aqui", "Toque no coração de um animal para guardá-lo.")
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(225.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(favorites, key = { it.id }) { pet ->
            PetCard(pet, favorite = true, onOpen = { onOpen(pet.id) }, onFavorite = { onRemove(pet) })
        }
    }
}
