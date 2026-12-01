package com.example.patasla.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.patasla.data.local.entity.FavoritePetEntity
import com.example.patasla.data.model.Pet
import com.example.patasla.data.repository.asFavorite
import com.example.patasla.ui.components.*
import com.example.patasla.ui.viewmodel.LoadState

@Composable
fun PetDetailsScreen(
    state: LoadState<Pet>,
    savedPet: FavoritePetEntity?,
    listedPet: Pet?,
    submitting: Boolean,
    canManage: (Pet) -> Boolean,
    onRetry: () -> Unit,
    onFavorite: (FavoritePetEntity) -> Unit,
    onEdit: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 680.dp).fillMaxWidth()
                .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (state) {
                LoadState.Loading -> LoadingContent("Carregando detalhes…")
                is LoadState.Error -> {
                    val summary = savedPet ?: listedPet?.asFavorite()
                    if (summary != null) {
                        PetSummary(summary, savedPet != null, listedPet?.photoUrls.orEmpty()) {
                            onFavorite(summary)
                        }
                    }
                    ErrorContent(state.message, onRetry)
                }
                is LoadState.Ready -> {
                    val pet = state.value
                    val summary = pet.asFavorite()
                    PetSummary(summary, savedPet != null, pet.photoUrls) { onFavorite(summary) }
                    if (canManage(pet)) {
                        var confirm by rememberSaveable(pet.id) { mutableStateOf(false) }
                        if (submitting) {
                            LoadingContent("Excluindo animal…")
                        } else {
                            Button(
                                onClick = { onEdit(pet.id) },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Editar animal") }
                            OutlinedButton(
                                onClick = { confirm = true },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) { Text("Excluir animal") }
                        }
                        if (confirm && !submitting) {
                            AlertDialog(
                                onDismissRequest = { confirm = false },
                                title = { Text("Excluir animal?") },
                                text = { Text("O cadastro de ${pet.displayName} será removido da lista de adoção.") },
                                confirmButton = {
                                    TextButton(onClick = {
                                        confirm = false
                                        onDelete(pet.id)
                                    }) {
                                        Text("Excluir", color = MaterialTheme.colorScheme.error)
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { confirm = false }) { Text("Cancelar") }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PetSummary(
    pet: FavoritePetEntity,
    favorite: Boolean,
    photoUrls: List<String>,
    onFavorite: () -> Unit
) {
    Box {
        PetPhoto(
            pet.photoUrl, "Foto de ${pet.name}",
            Modifier.fillMaxWidth().heightIn(max = 360.dp).aspectRatio(1.35f).clip(RoundedCornerShape(20.dp)),
            alternateUrls = photoUrls
        )
        FavoriteButton(favorite, onFavorite, Modifier.align(Alignment.TopEnd).padding(10.dp))
    }
    Text(pet.name, style = MaterialTheme.typography.headlineLarge)
    Text(pet.category, color = MaterialTheme.colorScheme.onSurfaceVariant)
    StatusBadge(pet.status)
}
