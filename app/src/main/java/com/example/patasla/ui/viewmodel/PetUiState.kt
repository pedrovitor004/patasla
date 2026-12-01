package com.example.patasla.ui.viewmodel

import com.example.patasla.data.model.Pet
import com.example.patasla.data.model.isPhotoUrl
import com.example.patasla.util.PetStatus

sealed interface LoadState<out T> {
    data object Loading : LoadState<Nothing>
    data class Ready<T>(val value: T) : LoadState<T>
    data class Error(val message: String) : LoadState<Nothing>
}

data class PetListState(
    val status: PetStatus? = null,
    val query: String = "",
    val onlyPatasLa: Boolean = false,
    val result: LoadState<List<Pet>> = LoadState.Loading
) {
    fun filter(pets: List<Pet>): List<Pet> {
        val searchTerm = query.trim()
        return pets.filter { pet ->
            (!onlyPatasLa || pet.isFromPatasLa) &&
                (pet.displayName.contains(searchTerm, ignoreCase = true) ||
                    pet.categoryName.contains(searchTerm, ignoreCase = true))
        }.distinctBy { pet ->
            if (pet.isFromPatasLa) {
                listOf(pet.id)
            } else {
                listOf(
                    pet.displayName.trim().lowercase(),
                    pet.categoryName.trim().lowercase(),
                    pet.status,
                    pet.photoUrl
                )
            }
        }
    }
}

data class PetDetailsState(val id: Long? = null, val result: LoadState<Pet> = LoadState.Loading)

data class PetFormInput(val name: String, val category: String, val photo: String, val status: PetStatus?) {
    val nameError get() = "Informe o nome do animal.".takeIf { name.isBlank() }
    val categoryError get() = "Selecione uma categoria.".takeIf { category.isBlank() }
    val photoError get() = "Informe uma URL válida que comece com https://.".takeUnless { isPhotoUrl(photo.trim()) }
    val statusError get() = "Selecione a situação de adoção.".takeIf { status == null }
    val isValid get() = listOf(nameError, categoryError, photoError, statusError).all { it == null }
}

data class PetMessage(val text: String, val returnAfterSuccess: Boolean = false)
