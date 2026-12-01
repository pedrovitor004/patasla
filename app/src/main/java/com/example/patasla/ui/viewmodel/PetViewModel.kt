package com.example.patasla.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.patasla.data.local.entity.FavoritePetEntity
import com.example.patasla.data.model.Category
import com.example.patasla.data.model.Pet
import com.example.patasla.data.repository.PetDataException
import com.example.patasla.data.repository.PetRepository
import com.example.patasla.util.PetStatus
import com.google.gson.JsonParseException
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PetViewModel(private val repository: PetRepository) : ViewModel() {
    private val _list = MutableStateFlow(PetListState())
    val list = _list.asStateFlow()
    private val _details = MutableStateFlow(PetDetailsState())
    val details = _details.asStateFlow()
    private val _submitting = MutableStateFlow(false)
    val submitting = _submitting.asStateFlow()

    private val _messages = Channel<PetMessage>(Channel.UNLIMITED)
    val messages = _messages.receiveAsFlow()
    val favorites = repository.favorites
        .catch { _messages.send(PetMessage("Não foi possível abrir os favoritos.")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private var listJob: Job? = null
    private var detailsJob: Job? = null

    init {
        reloadList()
    }

    fun canManage(pet: Pet): Boolean = repository.canManage(pet)

    fun search(query: String) = _list.update { it.copy(query = query) }

    fun onlyPatasLa(enabled: Boolean) = _list.update { it.copy(onlyPatasLa = enabled) }

    fun selectStatus(status: PetStatus?) {
        if (_list.value.status == status) return
        _list.update { it.copy(status = status) }
        reloadList()
    }

    fun reloadList() {
        listJob?.cancel()
        val status = _list.value.status
        _list.update { it.copy(result = LoadState.Loading) }
        listJob = viewModelScope.launch {
            val result = load { repository.list(status) }
            _list.update { it.copy(result = result) }
        }
    }

    fun loadDetails(id: Long) {
        detailsJob?.cancel()
        _details.value = PetDetailsState(id)
        detailsJob = viewModelScope.launch {
            val result = load { repository.details(id) }
            _details.value = PetDetailsState(id, result)
            if (result is LoadState.Ready) {
                try {
                    repository.refreshFavorite(result.value)
                } catch (error: Exception) {
                    _messages.send(PetMessage(error.userMessage()))
                }
            }
        }
    }

    fun toggleFavorite(pet: FavoritePetEntity) {
        viewModelScope.launch {
            try {
                repository.toggleFavorite(pet)
            } catch (error: Exception) {
                _messages.send(PetMessage(error.userMessage()))
            }
        }
    }

    fun save(id: Long?, input: PetFormInput, originalCategory: Category?) {
        if (!input.isValid) return
        val category = originalCategory?.takeIf { it.name == input.category }
            ?: Category(null, input.category)
        val pet = Pet(
            id = id ?: 0,
            name = input.name.trim(),
            category = category,
            photoUrls = listOf(input.photo.trim()),
            tags = emptyList(),
            status = input.status?.apiValue
        )
        submit(if (id == null) "Animal cadastrado." else "Cadastro atualizado.") {
            if (id == null) repository.create(pet) else repository.update(id, pet)
        }
    }

    fun delete(id: Long) = submit("Animal excluído.") { repository.delete(id) }

    private fun submit(success: String, operation: suspend () -> Unit) {
        if (!_submitting.compareAndSet(expect = false, update = true)) return
        viewModelScope.launch {
            try {
                operation()
                reloadList()
                _messages.send(PetMessage(success, returnAfterSuccess = true))
            } catch (error: Exception) {
                _messages.send(PetMessage(error.userMessage()))
            } finally {
                _submitting.value = false
            }
        }
    }
}

private suspend fun <T> load(fetch: suspend () -> T): LoadState<T> = try {
    LoadState.Ready(fetch())
} catch (error: Exception) {
    LoadState.Error(error.userMessage())
}

private fun Exception.userMessage(): String = when (this) {
    is CancellationException -> throw this
    is PetDataException -> message.orEmpty()
    is JsonParseException, is IllegalStateException -> "Ocorreu um problema ao processar os dados."
    is IOException -> "Não foi possível conectar. Verifique a internet e tente novamente."
    else -> "Não foi possível concluir a operação. Tente novamente."
}
