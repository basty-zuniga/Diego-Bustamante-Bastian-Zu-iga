package com.example.MPAZ.Data

import com.example.MPAZ.Data.remote.*
import com.example.MPAZ.Model.ModuloHorario
import com.example.MPAZ.Model.Puesto
import com.example.MPAZ.Model.SolicitudReserva
import com.example.MPAZ.Model.Usuario

open class ReservaRepository(
    private val apiService: MpazApiService = RetrofitClient.mpazService,
    private val feriadosService: FeriadosApiService = RetrofitClient.feriadosService,
    private val localDb: MpazDatabaseHelper? = null
) {

    companion object {
        // Cuentas institucionales (se pueden crear, editar clave y eliminar desde Coordinación Académica)
        private val usuariosMemoria = mutableListOf(
            Triple(Usuario(1, "admin@marcelapaz.cl", "Coordinación Académica", "COORDINADOR"), "admin123", true),
            Triple(Usuario(2, "diego@marcelapaz.cl", "Diego Bustamante", "DOCENTE"), "123456", true),
            Triple(Usuario(3, "bastian@marcelapaz.cl", "Bastián Zúñiga", "DOCENTE"), "123456", true)
        )

        // Respaldo local en memoria de reservas
        private val respaldoMemoria = mutableListOf(
            SolicitudReserva(
                codigoReserva = "MPAZ-101",
                salaId = "SALA-CRA",
                nombreSala = "Biblioteca CRA Marcela Paz",
                bloqueHorario = "Bloque 1 (Mañana) (08:15 - 09:45)",
                fechaSolicitud = "2026-12-03",
                correoSolicitante = "diego@marcelapaz.cl",
                nombreSolicitante = "Diego Bustamante",
                motivoUso = "Taller de comprensión lectora",
                estadoActual = "PENDIENTE"
            )
        )

        // Conserva urgencia y rutas de archivos adjuntos aunque el DTO remoto no los incluya
        private data class DatosExtraSolicitud(
            val esUrgente: Boolean,
            val motivoUrgencia: String,
            val adjuntoRuta: String?,
            val adjuntoTipo: String?,
            val adjuntoNombre: String?
        )

        private val extrasPorCodigo = mutableMapOf<String, DatosExtraSolicitud>()
        private val extrasPorClaveCompuesta = mutableMapOf<String, DatosExtraSolicitud>()

        private fun claveCompuesta(s: SolicitudReserva): String =
            "${s.salaId}|${s.fechaSolicitud.trim()}|${s.bloqueHorario.trim()}|${s.correoSolicitante.trim().lowercase()}"

        private fun registrarExtras(s: SolicitudReserva) {
            if (s.esUrgente || s.motivoUrgencia.isNotBlank() || !s.adjuntoRuta.isNullOrBlank()) {
                val extra = DatosExtraSolicitud(
                    esUrgente = s.esUrgente,
                    motivoUrgencia = s.motivoUrgencia,
                    adjuntoRuta = s.adjuntoRuta,
                    adjuntoTipo = s.adjuntoTipo,
                    adjuntoNombre = s.adjuntoNombre
                )
                if (s.codigoReserva.isNotBlank()) {
                    extrasPorCodigo[s.codigoReserva] = extra
                }
                extrasPorClaveCompuesta[claveCompuesta(s)] = extra
            }
        }

        private fun enriquecerConExtras(s: SolicitudReserva): SolicitudReserva {
            val extra = extrasPorCodigo[s.codigoReserva] ?: extrasPorClaveCompuesta[claveCompuesta(s)]
            return if (extra != null) {
                if (s.codigoReserva.isNotBlank()) {
                    extrasPorCodigo[s.codigoReserva] = extra
                }
                s.copy(
                    esUrgente = extra.esUrgente,
                    motivoUrgencia = extra.motivoUrgencia,
                    adjuntoRuta = extra.adjuntoRuta,
                    adjuntoTipo = extra.adjuntoTipo,
                    adjuntoNombre = extra.adjuntoNombre
                )
            } else {
                s
            }
        }
    }

    open fun obtenerCatalogoSalas(): List<Puesto> = listOf(
        Puesto("SALA-CRA", "Biblioteca CRA Marcela Paz", 30, "Proyector, Rincón de Lectura, Audio"),
        Puesto("LAB-COMP", "Laboratorio de Computación", 25, "25 PCs, Pizarra Interactiva, Wi-Fi"),
        Puesto("AUD-PP", "Auditorio Papelucho", 80, "Sonido Amplificado, Telón, Escenario"),
        Puesto("SALA-ART", "Taller de Artes y Escritura", 20, "Mesas Grupales, Material Didáctico")
    )

    open fun obtenerModulosHorarios(): List<ModuloHorario> = listOf(
        ModuloHorario("M1", "Bloque 1 (Mañana)", "08:15 - 09:45"),
        ModuloHorario("M2", "Bloque 2 (Media Mañana)", "10:00 - 11:30"),
        ModuloHorario("M3", "Bloque 3 (Mediodía)", "11:45 - 13:15"),
        ModuloHorario("M4", "Bloque 4 (Tarde)", "14:15 - 15:45")
    )

    // --- GESTIÓN DE CUENTAS (ADMIN) ---
    open fun listarUsuarios(): List<Usuario> = usuariosMemoria.map { it.first }

    open fun crearUsuario(nombre: String, correo: String, clave: String, perfil: String): Result<Usuario> {
        val correoLimpio = correo.trim().lowercase()
        val claveLimpia = clave.trim()
        val nombreLimpio = nombre.trim()

        if (nombreLimpio.length < 3) return Result.failure(Exception("El nombre debe tener al menos 3 caracteres."))
        if (!correoLimpio.contains("@") || !correoLimpio.contains(".")) return Result.failure(Exception("Correo inválido."))
        if (claveLimpia.length < 6) return Result.failure(Exception("La contraseña debe tener al menos 6 caracteres."))
        if (usuariosMemoria.any { it.first.correo == correoLimpio }) {
            return Result.failure(Exception("Ya existe una cuenta con ese correo."))
        }

        val nuevoId = (usuariosMemoria.maxOfOrNull { it.first.id } ?: 0L) + 1L
        val nuevoUsuario = Usuario(nuevoId, correoLimpio, nombreLimpio, perfil)
        usuariosMemoria.add(Triple(nuevoUsuario, claveLimpia, false))
        return Result.success(nuevoUsuario)
    }

    open fun actualizarClaveUsuario(correo: String, nuevaClave: String): Result<Unit> {
        val correoLimpio = correo.trim().lowercase()
        val claveLimpia = nuevaClave.trim()
        if (claveLimpia.length < 6) {
            return Result.failure(IllegalArgumentException("La contraseña debe tener al menos 6 caracteres."))
        }
        val index = usuariosMemoria.indexOfFirst { it.first.correo.equals(correoLimpio, ignoreCase = true) }
        if (index == -1) {
            return Result.failure(IllegalArgumentException("Usuario no encontrado."))
        }
        usuariosMemoria[index] = usuariosMemoria[index].copy(second = claveLimpia)
        return Result.success(Unit)
    }

    open fun eliminarUsuario(correo: String): Result<Boolean> {
        val correoLimpio = correo.trim().lowercase()
        val entrada = usuariosMemoria.find { it.first.correo == correoLimpio }
            ?: return Result.failure(Exception("Usuario no encontrado."))
        if (entrada.first.correo == "admin@marcelapaz.cl") {
            return Result.failure(Exception("No se puede eliminar la cuenta principal de administración."))
        }
        usuariosMemoria.remove(entrada)
        return Result.success(true)
    }

    // --- AUTENTICACIÓN ---
    open suspend fun autenticar(correo: String, clave: String): Result<Usuario> {
        val correoLimpio = correo.trim().lowercase()
        val claveLimpia = clave.trim()

        return try {
            val response = apiService.login(LoginRequestDto(correoLimpio, claveLimpia))
            if (response.isSuccessful && response.body() != null && response.body()!!.correo.isNotBlank()) {
                val dto = response.body()!!
                Result.success(Usuario(dto.id, dto.correo, dto.nombreCompleto, dto.perfil))
            } else {
                autenticarRespaldoInstitucional(correoLimpio, claveLimpia)
                    ?: Result.failure(Exception("Credenciales incorrectas o usuario no registrado."))
            }
        } catch (e: Exception) {
            autenticarRespaldoInstitucional(correoLimpio, claveLimpia)
                ?: Result.failure(Exception("Error de conexión con Render: ${e.message}"))
        }
    }

    private fun autenticarRespaldoInstitucional(correo: String, clave: String): Result<Usuario>? {
        val encontrado = usuariosMemoria.find { it.first.correo == correo && it.second == clave }
        return encontrado?.let { Result.success(it.first) }
    }

    // --- RESERVAS ---
    open suspend fun cargarReservas(): List<SolicitudReserva> {
        return try {
            val response = apiService.listarReservas()
            if (response.isSuccessful && response.body() != null) {
                val mapeadas = response.body()!!.map { enriquecerConExtras(it.toModel()) }
                respaldoMemoria.clear()
                respaldoMemoria.addAll(mapeadas)
                localDb?.reemplazarCacheReservas(mapeadas)
                mapeadas
            } else {
                obtenerListaLocalEnriquecida()
            }
        } catch (e: Exception) {
            obtenerListaLocalEnriquecida()
        }
    }

    private fun obtenerListaLocalEnriquecida(): List<SolicitudReserva> {
        val base = localDb?.obtenerReservasLocales()?.ifEmpty { respaldoMemoria.toList() }
            ?: respaldoMemoria.toList()
        return base.map { enriquecerConExtras(it) }
    }

    open suspend fun enviarNuevaReserva(solicitud: SolicitudReserva): Result<SolicitudReserva> {
        registrarExtras(solicitud)
        return try {
            val response = apiService.crearReserva(solicitud.toDto())
            if (response.isSuccessful && response.body() != null) {
                val creada = enriquecerConExtras(response.body()!!.toModel())
                registrarExtras(creada)
                respaldoMemoria.removeAll { it.codigoReserva == creada.codigoReserva }
                respaldoMemoria.add(0, creada)
                localDb?.reemplazarCacheReservas(respaldoMemoria)
                Result.success(creada)
            } else if (response.code() == 409) {
                Result.failure(Exception("Conflicto: El espacio ya está reservado en ese bloque."))
            } else {
                guardarEnRespaldoLocal(solicitud)
            }
        } catch (e: Exception) {
            guardarEnRespaldoLocal(solicitud)
        }
    }

    private fun guardarEnRespaldoLocal(solicitud: SolicitudReserva): Result<SolicitudReserva> {
        val hayChoque = respaldoMemoria.any {
            it.salaId == solicitud.salaId &&
                    it.bloqueHorario == solicitud.bloqueHorario &&
                    it.fechaSolicitud == solicitud.fechaSolicitud &&
                    it.estadoActual != "RECHAZADA"
        }
        if (hayChoque) {
            return Result.failure(Exception("Conflicto: El espacio ya está reservado en ese bloque y fecha."))
        }
        val nueva = solicitud.copy(codigoReserva = "MPAZ-${(102..999).random()}")
        registrarExtras(nueva)
        respaldoMemoria.add(0, nueva)
        localDb?.reemplazarCacheReservas(respaldoMemoria)
        return Result.success(nueva)
    }

    open suspend fun cambiarEstadoReserva(codigo: String, nuevoEstado: String): Result<SolicitudReserva> {
        return try {
            val response = apiService.cambiarEstado(codigo, mapOf("estado" to nuevoEstado))
            if (response.isSuccessful && response.body() != null) {
                val actualizada = enriquecerConExtras(response.body()!!.toModel())
                val idx = respaldoMemoria.indexOfFirst { it.codigoReserva == codigo }
                if (idx != -1) {
                    respaldoMemoria[idx] = actualizada
                } else {
                    respaldoMemoria.add(0, actualizada)
                }
                localDb?.reemplazarCacheReservas(respaldoMemoria)
                Result.success(actualizada)
            } else {
                actualizarEstadoLocal(codigo, nuevoEstado)
            }
        } catch (e: Exception) {
            actualizarEstadoLocal(codigo, nuevoEstado)
        }
    }

    private fun actualizarEstadoLocal(codigo: String, nuevoEstado: String): Result<SolicitudReserva> {
        val idx = respaldoMemoria.indexOfFirst { it.codigoReserva == codigo }
        if (idx == -1) return Result.failure(Exception("Reserva no encontrada."))
        val actualizada = enriquecerConExtras(respaldoMemoria[idx].copy(estadoActual = nuevoEstado))
        respaldoMemoria[idx] = actualizada
        localDb?.reemplazarCacheReservas(respaldoMemoria)
        return Result.success(actualizada)
    }

    open suspend fun eliminarReserva(codigo: String): Result<Boolean> {
        return try {
            val response = apiService.eliminarReserva(codigo)
            respaldoMemoria.removeAll { it.codigoReserva == codigo }
            localDb?.reemplazarCacheReservas(respaldoMemoria)
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.success(true)
            }
        } catch (e: Exception) {
            respaldoMemoria.removeAll { it.codigoReserva == codigo }
            localDb?.reemplazarCacheReservas(respaldoMemoria)
            Result.success(true)
        }
    }

    open suspend fun consultarFeriadosExternos(): List<FeriadoChileDto> {
        return try {
            val response = feriadosService.obtenerFeriadosChile()
            if (response.isSuccessful && response.body() != null && response.body()!!.isNotEmpty()) {
                response.body()!!
            } else {
                feriadosRespaldo2026()
            }
        } catch (e: Exception) {
            feriadosRespaldo2026()
        }
    }

    private fun feriadosRespaldo2026(): List<FeriadoChileDto> = listOf(
        FeriadoChileDto("Inmaculada Concepción", "2026-12-08", "Religioso", "1"),
        FeriadoChileDto("Navidad", "2026-12-25", "Religioso", "1")
    )

    private fun ReservaEspacioDto.toModel() = SolicitudReserva(
        codigoReserva = codigoReserva,
        salaId = salaId,
        nombreSala = nombreSala,
        bloqueHorario = bloqueHorario,
        fechaSolicitud = fechaSolicitud,
        correoSolicitante = correoSolicitante,
        nombreSolicitante = nombreSolicitante,
        motivoUso = motivoUso,
        estadoActual = estadoActual
    )

    private fun SolicitudReserva.toDto() = ReservaEspacioDto(
        codigoReserva = codigoReserva,
        salaId = salaId,
        nombreSala = nombreSala,
        bloqueHorario = bloqueHorario,
        fechaSolicitud = fechaSolicitud,
        correoSolicitante = correoSolicitante,
        nombreSolicitante = nombreSolicitante,
        motivoUso = motivoUso,
        estadoActual = estadoActual
    )
}