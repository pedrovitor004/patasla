package com.example.patasla.data.remote

import com.example.patasla.data.model.Category
import com.example.patasla.data.model.Pet
import com.example.patasla.data.model.Tag
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    val pets: PetApiService by lazy {
        val gson = GsonBuilder().registerTypeAdapter(Pet::class.java, petDeserializer).create()
        Retrofit.Builder()
            .baseUrl("https://petstore.swagger.io/v2/")
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(PetApiService::class.java)
    }
}

// A API pública pode retornar tipos diferentes dos descritos no Swagger.
private val petDeserializer = JsonDeserializer<Pet?> { json, _, _ ->
    val pet = json.asObject() ?: return@JsonDeserializer null
    val id = pet.get("id").asLong()?.takeIf { it > 0 }
        ?: return@JsonDeserializer null
    Pet(
        id = id,
        name = pet.get("name").asText()?.trim().orEmpty(),
        category = pet.get("category").asObject()?.let {
            Category(it.get("id").asLong(), it.get("name").asText())
        },
        photoUrls = pet.get("photoUrls").elements().mapNotNull { it.asText()?.trim() },
        tags = pet.get("tags").elements().mapNotNull { it.asObject() }.map {
            Tag(it.get("id").asLong(), it.get("name").asText())
        },
        status = pet.get("status").asText()
    )
}

private fun JsonElement?.asObject(): JsonObject? =
    this?.takeIf { it.isJsonObject }?.asJsonObject

private fun JsonElement?.asText(): String? =
    this?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }?.asString

private fun JsonElement?.asLong(): Long? =
    this?.takeIf { it.isJsonPrimitive && !it.asJsonPrimitive.isBoolean }
        ?.asString?.toLongOrNull()

private fun JsonElement?.elements(): List<JsonElement> =
    this?.takeIf { it.isJsonArray }?.asJsonArray?.toList().orEmpty()
