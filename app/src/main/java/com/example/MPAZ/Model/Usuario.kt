package com.example.MPAZ.Model

abstract class PersonaInstitucional {
    abstract fun obtenerNombreVisible(): String
    abstract fun obtenerCorreoInstitucional(): String
    abstract fun obtenerEtiquetaRol(): String
    open fun puedeAprobarSolicitudes(): Boolean = false
    open fun puedeAuditarSistema(): Boolean = false
    open fun puedeGestionarUsuarios(): Boolean = false
    open fun puedePrepararEspacios(): Boolean = false
}

data class Usuario(
    val id: Long = 0L,
    val correo: String,
    val nombreCompleto: String,
    val perfil: String
) : PersonaInstitucional() {

    override fun obtenerNombreVisible(): String = nombreCompleto

    override fun obtenerCorreoInstitucional(): String = correo

    override fun obtenerEtiquetaRol(): String = when (perfil.uppercase()) {
        "COORDINADOR" -> "Coordinador Académico"
        "DIRECTIVO" -> "Directivo Institucional"
        "ENCARGADO_SALA" -> "Encargado de Salas y CRA"
        else -> "Docente"
    }

    override fun puedeAprobarSolicitudes(): Boolean =
        perfil.equals("COORDINADOR", ignoreCase = true)

    override fun puedeAuditarSistema(): Boolean =
        perfil.equals("DIRECTIVO", ignoreCase = true) ||
                perfil.equals("COORDINADOR", ignoreCase = true)

    override fun puedeGestionarUsuarios(): Boolean =
        perfil.equals("COORDINADOR", ignoreCase = true)

    override fun puedePrepararEspacios(): Boolean =
        perfil.equals("ENCARGADO_SALA", ignoreCase = true) ||
                perfil.equals("COORDINADOR", ignoreCase = true)
}