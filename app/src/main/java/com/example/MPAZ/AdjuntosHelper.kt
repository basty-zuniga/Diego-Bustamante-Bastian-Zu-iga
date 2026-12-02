package com.example.MPAZ

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File

object AdjuntosHelper {

    fun crearArchivoTemporalCamara(context: Context): Pair<File, Uri> {
        val carpeta = File(context.filesDir, "adjuntos").apply { mkdirs() }
        val archivo = File(carpeta, "foto_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            archivo
        )
        return archivo to uri
    }

    fun copiarUriAInterno(
        context: Context,
        uri: Uri,
        extensionPorDefecto: String
    ): Triple<String, String, String>? {
        return try {
            val carpeta = File(context.filesDir, "adjuntos").apply { mkdirs() }
            val nombreOriginal = obtenerNombreArchivo(context, uri)
                ?: "adjunto_${System.currentTimeMillis()}.$extensionPorDefecto"
            val archivoDestino = File(carpeta, "${System.currentTimeMillis()}_$nombreOriginal")

            context.contentResolver.openInputStream(uri)?.use { input ->
                archivoDestino.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            val tipo = if (
                extensionPorDefecto.equals("pdf", ignoreCase = true) ||
                nombreOriginal.endsWith(".pdf", ignoreCase = true)
            ) "PDF" else "IMAGEN"

            Triple(archivoDestino.absolutePath, tipo, nombreOriginal)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun obtenerNombreArchivo(context: Context, uri: Uri): String? {
        var nombre: String? = null
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && index >= 0) {
                nombre = cursor.getString(index)
            }
        }
        return nombre
    }

    fun abrirArchivoExterno(context: Context, rutaArchivo: String, tipo: String?) {
        try {
            val archivo = File(rutaArchivo)
            if (!archivo.exists()) {
                Toast.makeText(
                    context,
                    "El archivo adjunto no se encuentra en el dispositivo",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                archivo
            )
            val mime = if (tipo == "PDF") "application/pdf" else "image/*"
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mime)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Abrir adjunto con..."))
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "No hay aplicación instalada para abrir este archivo",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}