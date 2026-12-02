package com.example.MPAZ.Data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // IMPORTANTE: Cuando desplieguen en Render, reemplacen esta URL por la de su servicio
    // Ejemplo: "https://reservas-mpaz-api.onrender.com/"
    private const val BASE_URL_MICROSERVICIO = "https://reservas-mpaz-api.onrender.com/"
    private const val BASE_URL_FERIADOS_API = "https://apis.digital.gob.cl/"

    // Render en plan gratuito tarda ~30s en despertar si estuvo inactivo; aumentamos el timeout
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(40, TimeUnit.SECONDS)
        .readTimeout(40, TimeUnit.SECONDS)
        .writeTimeout(40, TimeUnit.SECONDS)
        .build()

    val mpazService: MpazApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL_MICROSERVICIO)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MpazApiService::class.java)
    }

    val feriadosService: FeriadosApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL_FERIADOS_API)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FeriadosApiService::class.java)
    }
}