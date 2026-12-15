package com.example.MPAZ.Model

data class Puesto(
    val id: String,
    val nombre: String,
    val capacidad: Int,
    val equipamiento: String
) : RecursoInstitucional() {

    override fun obtenerCodigoIdentificador(): String = id

    override fun obtenerTituloVisible(): String = nombre

    override fun obtenerDescripcionOperativa(): String =
        "$nombre • Capacidad: $capacidad personas ($equipamiento)"
}