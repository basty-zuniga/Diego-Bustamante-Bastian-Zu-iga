package com.example.MPAZ.Logic

import com.example.MPAZ.Data.remote.FeriadoChileDto

object ValidadorReserva {

    fun validarCredenciales(correo: String, clave: String): String? {
        if (correo.isBlank()) return "Debe ingresar su correo institucional."
        if (!correo.contains("@") || !correo.contains(".")) return "Formato de correo inválido."
        if (clave.length < 6) return "La contraseña debe tener al menos 6 caracteres."
        return null
    }

    fun validarFormularioReserva(
        salaId: String,
        bloqueHorario: String,
        fecha: String,
        motivo: String
    ): String? {
        if (salaId.isBlank()) return "Seleccione un espacio o sala."
        if (bloqueHorario.isBlank()) return "Seleccione un bloque horario."
        if (!validarFormatoFecha(fecha)) return "La fecha debe tener formato AAAA-MM-DD (ej: 2026-12-10)."
        if (motivo.trim().length < 5) return "Indique el motivo pedagógico (mínimo 5 caracteres)."
        return null
    }

    fun validarFormatoFecha(fecha: String): Boolean {
        val regex = Regex("""^\d{4}-\d{2}-\d{2}$""")
        if (!regex.matches(fecha.trim())) return false
        val partes = fecha.trim().split("-")
        val mes = partes[1].toIntOrNull() ?: return false
        val dia = partes[2].toIntOrNull() ?: return false
        return mes in 1..12 && dia in 1..31
    }

    fun buscarFeriadoEnFecha(fecha: String, feriados: List<FeriadoChileDto>): FeriadoChileDto? {
        return feriados.find { it.fecha == fecha.trim() }
    }
}