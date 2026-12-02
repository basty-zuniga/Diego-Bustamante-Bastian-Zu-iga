package com.example.MPAZ.Data.remote

import retrofit2.Response
import retrofit2.http.GET

data class FeriadoChileDto(
    val nombre: String,
    val fecha: String,
    val irrenunciable: String? = null,
    val tipo: String? = null
)

interface FeriadosApiService {
    @GET("fl/feriados")
    suspend fun obtenerFeriadosChile(): Response<List<FeriadoChileDto>>
}