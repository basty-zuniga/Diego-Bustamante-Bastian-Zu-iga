package com.example.MPAZ.Model

data class SolicitudReserva(
    val codigoReserva: String,
    val salaId: String,
    val nombreSala: String,
    val bloqueHorario: String,
    val fechaSolicitud: String,
    val correoSolicitante: String,
    val nombreSolicitante: String,
    val motivoUso: String,
    val estadoActual: String = "PENDIENTE"
)