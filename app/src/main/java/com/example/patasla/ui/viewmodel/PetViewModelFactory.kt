package com.example.patasla.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.patasla.data.repository.PetRepository

class PetViewModelFactory(private val repository: PetRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        require(modelClass == PetViewModel::class.java)
        @Suppress("UNCHECKED_CAST")
        return PetViewModel(repository) as T
    }
}
