package com.example.patasla.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.patasla.R
import com.example.patasla.data.local.entity.FavoritePetEntity
import com.example.patasla.data.model.isPhotoUrl

@Composable
fun PetCard(
    pet: FavoritePetEntity,
    favorite: Boolean,
    onOpen: () -> Unit,
    onFavorite: () -> Unit,
    alternateUrls: List<String> = emptyList()
) {
    Card(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box {
            PetPhoto(
                pet.photoUrl, "Foto de ${pet.name}", Modifier.fillMaxWidth().height(164.dp),
                alternateUrls
            )
            FavoriteButton(
                favorite, onFavorite,
                Modifier.align(Alignment.TopEnd).padding(8.dp)
            )
        }
        Column(
            Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                pet.name, style = MaterialTheme.typography.titleMedium,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Row(Modifier.fillMaxWidth()) {
                Text(
                    pet.category, style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            StatusBadge(pet.status)
        }
    }
}

@Composable
fun PetPhoto(
    url: String?,
    description: String,
    modifier: Modifier = Modifier,
    alternateUrls: List<String> = emptyList()
) {
    val urls = remember(url, alternateUrls) {
        (listOfNotNull(url) + alternateUrls).filter(::isPhotoUrl).distinct()
    }
    var photoIndex by remember(urls) { mutableIntStateOf(0) }
    val currentUrl = urls.getOrNull(photoIndex)
    Box(
        modifier.background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painterResource(R.drawable.ic_paw),
            contentDescription = null,
            modifier = Modifier.size(40.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        if (currentUrl != null) {
            AsyncImage(
                model = currentUrl,
                contentDescription = description,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                onError = {
                    if (urls.getOrNull(photoIndex) == currentUrl) photoIndex++
                }
            )
        }
    }
}

@Composable
fun FavoriteButton(favorite: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(
        onClick = onClick,
        modifier = modifier.clip(CircleShape).background(MaterialTheme.colorScheme.surface)
    ) {
        Icon(
            if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = if (favorite) "Remover dos favoritos" else "Adicionar aos favoritos",
            tint = if (favorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        )
    }
}
