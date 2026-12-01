package com.example.patasla.data.repository

import android.content.SharedPreferences
import com.example.patasla.data.local.dao.FavoritePetDao
import com.example.patasla.data.local.entity.FavoritePetEntity
import com.example.patasla.data.model.PATASLA_TAG
import com.example.patasla.data.model.Pet
import com.example.patasla.data.model.Tag
import com.example.patasla.data.remote.PetApiService
import com.example.patasla.util.PetStatus
import java.security.SecureRandom
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.Response

class PetRepository(
    private val api: PetApiService,
    private val dao: FavoritePetDao,
    private val ownership: SharedPreferences
) {
    val favorites = dao.observeAll()
    private val favoriteChanges = Mutex()
    private val random = SecureRandom()

    suspend fun list(status: PetStatus?): List<Pet> {
        val statuses = status?.let { listOf(it) } ?: PetStatus.entries
        return api.findByStatus(statuses.map { it.apiValue }).requiredBody()
            .filterNotNull()
            .distinctBy { it.id }
    }

    suspend fun details(id: Long): Pet =
        api.findById(id).requiredBody().takeIf { it.id == id }
            ?: throw PetDataException("O servidor retornou um animal diferente do solicitado.")

    suspend fun create(draft: Pet) {
        // IDs abaixo de 2^53 preservam a precisão inclusive em clientes JavaScript.
        val id = (random.nextLong() and ((1L shl 52) - 1)) + (1L shl 52)
        api.create(draft.copy(id = id, tags = listOf(Tag(null, PATASLA_TAG)))).checkStatus()
        ownership.edit().putBoolean(id.toString(), true).apply()
    }

    suspend fun update(id: Long, draft: Pet) = favoriteChanges.withLock {
        val original = requireOwned(id)
        val updated = draft.copy(id = original.id, tags = original.tags)
        api.update(updated).checkStatus()
        dao.update(updated.asFavorite())
    }

    suspend fun delete(id: Long) = favoriteChanges.withLock {
        requireOwned(id)
        api.delete(id).checkStatus()
        ownership.edit().remove(id.toString()).apply()
        dao.remove(id)
    }

    suspend fun toggleFavorite(pet: FavoritePetEntity) = favoriteChanges.withLock {
        if (dao.exists(pet.id)) dao.remove(pet.id) else dao.insert(pet)
    }

    suspend fun refreshFavorite(pet: Pet) = favoriteChanges.withLock {
        dao.update(pet.asFavorite())
    }

    fun canManage(pet: Pet): Boolean =
        pet.isFromPatasLa && ownership.getBoolean(pet.id.toString(), false)

    private suspend fun requireOwned(id: Long): Pet = details(id).also {
        if (!canManage(it)) {
            throw PetDataException("Somente cadastros feitos nesta instalação podem ser alterados.")
        }
    }
}

private fun Response<*>.checkStatus() {
    if (isSuccessful) return
    errorBody()?.close()
    val message = when (code()) {
        404 -> "O animal não foi encontrado."
        429 -> "O servidor recebeu muitas solicitações. Aguarde um pouco."
        in 500..599 -> "O serviço de adoção está indisponível no momento."
        else -> "O serviço de adoção recusou a solicitação."
    }
    throw PetDataException(message)
}

private fun <T> Response<T>.requiredBody(): T {
    checkStatus()
    return body() ?: throw PetDataException("O servidor retornou dados incompletos.")
}

class PetDataException(message: String) : Exception(message)

fun Pet.asFavorite() = FavoritePetEntity(id, displayName, categoryName, photoUrl, status)
