package com.example.MPAZ.Model

data class ModuloHorario(
    val id: String,
    val etiqueta: String,
    val rangoHoras: String
) : RecursoInstitucional() {

    override fun obtenerCodigoIdentificador(): String = id

    override fun obtenerTituloVisible(): String = etiqueta

    override fun obtenerDescripcionOperativa(): String =
        "$etiqueta ($rangoHoras)"
}