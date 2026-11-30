package com.example.patasla.util

enum class PetStatus(val apiValue: String, val label: String, val filterLabel: String) {
    AVAILABLE("available", "Disponível para adoção", "Disponíveis"),
    PENDING("pending", "Em processo de adoção", "Em adoção"),
    SOLD("sold", "Adotado", "Adotados");

    companion object {
        fun fromApi(value: String?) = entries.firstOrNull { it.apiValue == value }
    }
}
