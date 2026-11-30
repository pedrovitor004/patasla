package com.example.patasla.data.remote

import com.example.patasla.data.model.Pet
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface PetApiService {
    @GET("pet/findByStatus")
    suspend fun findByStatus(@Query("status") status: List<String>): Response<List<Pet?>>

    @GET("pet/{petId}")
    suspend fun findById(@Path("petId") id: Long): Response<Pet>

    @POST("pet")
    suspend fun create(@Body pet: Pet): Response<Unit>

    @PUT("pet")
    suspend fun update(@Body pet: Pet): Response<Unit>

    @DELETE("pet/{petId}")
    suspend fun delete(@Path("petId") id: Long): Response<Unit>
}
