package com.example.patasla.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.patasla.R
import com.example.patasla.data.local.entity.FavoritePetEntity
import com.example.patasla.data.repository.asFavorite
import com.example.patasla.ui.components.*
import com.example.patasla.ui.viewmodel.LoadState
import com.example.patasla.ui.viewmodel.PetListState
import com.example.patasla.util.PetStatus

@Composable
fun PetListScreen(
    state: PetListState,
    favorites: Set<Long>,
    onQuery: (String) -> Unit,
    onStatus: (PetStatus?) -> Unit,
    onOnlyPatasLa: (Boolean) -> Unit,
    onOpen: (Long) -> Unit,
    onFavorite: (FavoritePetEntity) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(225.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                    Row(
                        Modifier.fillMaxWidth().padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            "Encontre um novo amigo",
                            Modifier.weight(1f),
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Icon(
                            painterResource(R.drawable.ic_paw), null, Modifier.size(44.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                OutlinedTextField(
                    value = state.query,
                    onValueChange = onQuery,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    label = { Text("Pesquisar por nome ou tipo") },
                    leadingIcon = { Icon(Icons.Filled.Search, null) },
                    trailingIcon = {
                        if (state.query.isNotEmpty()) {
                            IconButton(onClick = { onQuery("") }) { Icon(Icons.Filled.Close, "Limpar pesquisa") }
                        }
                    }
                )
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(state.status == null, { onStatus(null) }, { Text("Todos") })
                    PetStatus.entries.forEach { status ->
                        FilterChip(state.status == status, { onStatus(status) }, { Text(status.filterLabel) })
                    }
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Somente animais do PatasLá", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = state.onlyPatasLa,
                        onCheckedChange = onOnlyPatasLa,
                        modifier = Modifier.padding(start = 8.dp).semantics {
                            contentDescription = "Somente animais do PatasLá"
                        }
                    )
                }
            }
        }
        when (val result = state.result) {
            LoadState.Loading -> item(span = { GridItemSpan(maxLineSpan) }) { LoadingContent() }
            is LoadState.Error -> item(span = { GridItemSpan(maxLineSpan) }) {
                ErrorContent(result.message, onRetry)
            }
            is LoadState.Ready -> {
                val pets = state.filter(result.value)
                if (pets.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EmptyContent("Nenhum animal encontrado", "Altere os filtros ou tente outro nome.")
                    }
                }
                items(pets, key = { it.id }) { pet ->
                    val summary = pet.asFavorite()
                    PetCard(
                        summary, pet.id in favorites, { onOpen(pet.id) }, { onFavorite(summary) },
                        alternateUrls = pet.photoUrls
                    )
                }
            }
        }
    }
}
