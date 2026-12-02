package com.example.MPAZ.Data.remote

import retrofit2.Response
import retrofit2.http.*

data class LoginRequestDto(
    val correo: String,
    val clave: String
)

data class CuentaUsuarioDto(
    val id: Long,
    val correo: String,
    val nombreCompleto: String,
    val perfil: String
)

data class ReservaEspacioDto(
    val codigoReserva: String = "",
    val salaId: String,
    val nombreSala: String,
    val bloqueHorario: String,
    val fechaSolicitud: String,
    val correoSolicitante: String,
    val nombreSolicitante: String,
    val motivoUso: String,
    val estadoActual: String = "PENDIENTE"
)

interface MpazApiService {

    @POST("api/v1/mpaz/auth/ingresar")
    suspend fun login(@Body request: LoginRequestDto): Response<CuentaUsuarioDto>

    @GET("api/v1/mpaz/reservas")
    suspend fun listarReservas(): Response<List<ReservaEspacioDto>>

    @GET("api/v1/mpaz/reservas/usuario/{correo}")
    suspend fun listarReservasUsuario(@Path("correo") correo: String): Response<List<ReservaEspacioDto>>

    @POST("api/v1/mpaz/reservas")
    suspend fun crearReserva(@Body reserva: ReservaEspacioDto): Response<ReservaEspacioDto>

    @PUT("api/v1/mpaz/reservas/{codigo}/estado")
    suspend fun cambiarEstado(
        @Path("codigo") codigo: String,
        @Body estadoMap: Map<String, String>
    ): Response<ReservaEspacioDto>

    @DELETE("api/v1/mpaz/reservas/{codigo}")
    suspend fun eliminarReserva(@Path("codigo") codigo: String): Response<Unit>
}