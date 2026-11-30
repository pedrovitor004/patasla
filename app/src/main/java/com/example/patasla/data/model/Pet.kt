package com.example.patasla.data.model

import java.net.URI

const val PATASLA_TAG = "patasla-ifpb"

data class Pet(
    val id: Long,
    val name: String,
    val category: Category?,
    val photoUrls: List<String>,
    val tags: List<Tag>,
    val status: String?
) {
    val isFromPatasLa: Boolean get() = tags.any { it.name == PATASLA_TAG }
    val displayName: String get() = name.ifBlank { "Animal sem nome" }
    val categoryName: String get() = category?.name?.takeIf { it.isNotBlank() } ?: "Sem categoria"
    val photoUrl: String? get() = photoUrls.firstOrNull(::isPhotoUrl)
}

fun isPhotoUrl(value: String): Boolean {
    val uri = runCatching { URI(value) }.getOrNull() ?: return false
    return uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
}
