package com.example.MPAZ.Model

sealed class EvidenciaAdjunta {
    abstract fun obtenerResumenAdjunto(): String

    data object SinEvidencia : EvidenciaAdjunta() {
        override fun obtenerResumenAdjunto(): String = "Sin respaldo adjunto"
    }

    data class EvidenciaImagen(val nombre: String, val ruta: String) : EvidenciaAdjunta() {
        override fun obtenerResumenAdjunto(): String = "Fotografía adjunta: $nombre"
    }

    data class EvidenciaPdf(val nombre: String, val ruta: String) : EvidenciaAdjunta() {
        override fun obtenerResumenAdjunto(): String = "Documento PDF: $nombre"
    }
}

data class SolicitudReserva(
    val codigoReserva: String,
    val salaId: String,
    val nombreSala: String,
    val bloqueHorario: String,
    val fechaSolicitud: String,
    val correoSolicitante: String,
    val nombreSolicitante: String,
    val motivoUso: String,
    val estadoActual: String = "PENDIENTE",
    val esUrgente: Boolean = false,
    val motivoUrgencia: String = "",
    val motivoRechazo: String = "",
    val adjuntoRuta: String? = null,
    val adjuntoTipo: String? = null,
    val adjuntoNombre: String? = null
) {
    fun clasificarEvidencia(): EvidenciaAdjunta {
        if (adjuntoRuta.isNullOrBlank()) return EvidenciaAdjunta.SinEvidencia
        val nombreArchivo = adjuntoNombre ?: "archivo"
        return if (adjuntoTipo.equals("PDF", ignoreCase = true)) {
            EvidenciaAdjunta.EvidenciaPdf(nombreArchivo, adjuntoRuta)
        } else {
            EvidenciaAdjunta.EvidenciaImagen(nombreArchivo, adjuntoRuta)
        }
    }
}