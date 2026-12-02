package com.example.MPAZ.Data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.MPAZ.Model.SolicitudReserva

class MpazDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "mpaz_local.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE reservas_cache (
                codigo_reserva TEXT PRIMARY KEY,
                sala_id TEXT,
                nombre_sala TEXT,
                bloque_horario TEXT,
                fecha_solicitud TEXT,
                correo_solicitante TEXT,
                nombre_solicitante TEXT,
                motivo_uso TEXT,
                estado_actual TEXT
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS reservas_cache")
        onCreate(db)
    }

    fun reemplazarCacheReservas(lista: List<SolicitudReserva>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("reservas_cache", null, null)
            for (item in lista) {
                val valores = ContentValues().apply {
                    put("codigo_reserva", item.codigoReserva)
                    put("sala_id", item.salaId)
                    put("nombre_sala", item.nombreSala)
                    put("bloque_horario", item.bloqueHorario)
                    put("fecha_solicitud", item.fechaSolicitud)
                    put("correo_solicitante", item.correoSolicitante)
                    put("nombre_solicitante", item.nombreSolicitante)
                    put("motivo_uso", item.motivoUso)
                    put("estado_actual", item.estadoActual)
                }
                db.insert("reservas_cache", null, valores)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun obtenerReservasLocales(): List<SolicitudReserva> {
        val resultado = mutableListOf<SolicitudReserva>()
        val cursor = readableDatabase.rawQuery("SELECT * FROM reservas_cache", null)
        cursor.use {
            while (it.moveToNext()) {
                resultado.add(
                    SolicitudReserva(
                        codigoReserva = it.getString(0),
                        salaId = it.getString(1),
                        nombreSala = it.getString(2),
                        bloqueHorario = it.getString(3),
                        fechaSolicitud = it.getString(4),
                        correoSolicitante = it.getString(5),
                        nombreSolicitante = it.getString(6),
                        motivoUso = it.getString(7),
                        estadoActual = it.getString(8)
                    )
                )
            }
        }
        return resultado
    }
}