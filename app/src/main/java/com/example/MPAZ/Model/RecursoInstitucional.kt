package com.example.MPAZ.Model

/**
 * Clase base abstracta que demuestra Herencia y Polimorfismo en la capa Model.
 * Define el contrato común para los recursos físicos y temporales del establecimiento.
 */
abstract class RecursoInstitucional {
    abstract fun obtenerCodigoIdentificador(): String
    abstract fun obtenerTituloVisible(): String
    abstract fun obtenerDescripcionOperativa(): String

    open fun esRecursoValido(): Boolean =
        obtenerCodigoIdentificador().isNotBlank() && obtenerTituloVisible().isNotBlank()
}