package com.example.MPAZ.Data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // Reemplaza por la URL exacta que te entregue Render (terminada en /)
    private const val BASE_URL_MICROSERVICIO = "https://aplicacion-movil-mpaz.onrender.com/"
    private const val BASE_URL_FERIADOS_API = "https://apis.digital.gob.cl/"

    // 25s para tolerar el arranque en frío del plan gratuito de Render sin caer en modo local
    private val okHttpMicroservicio = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    // 5s para la API externa de feriados (si demora, no bloquea el flujo de la app)
    private val okHttpFeriados = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .build()

    val mpazService: MpazApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL_MICROSERVICIO)
            .client(okHttpMicroservicio)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MpazApiService::class.java)
    }

    val feriadosService: FeriadosApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL_FERIADOS_API)
            .client(okHttpFeriados)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FeriadosApiService::class.java)
    }
}