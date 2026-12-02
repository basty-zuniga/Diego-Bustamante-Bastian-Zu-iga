package com.example.MPAZ.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.MPAZ.Data.ReservaRepository
import com.example.MPAZ.Data.remote.FeriadoChileDto
import com.example.MPAZ.Logic.ValidadorReserva
import com.example.MPAZ.Model.ModuloHorario
import com.example.MPAZ.Model.Puesto
import com.example.MPAZ.Model.SolicitudReserva
import com.example.MPAZ.Model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ReservaUiState(
    val cargando: Boolean = false,
    val reservas: List<SolicitudReserva> = emptyList(),
    val usuarios: List<Usuario> = emptyList(),
    val salas: List<Puesto> = emptyList(),
    val modulos: List<ModuloHorario> = emptyList(),
    val feriados: List<FeriadoChileDto> = emptyList(),
    val alertaFeriado: String? = null,
    val mensajeFeedback: String? = null,
    val esError: Boolean = false
)

class ReservaViewModel(
    private val repository: ReservaRepository = ReservaRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ReservaUiState(
            usuarios = repository.listarUsuarios(),
            salas = repository.obtenerCatalogoSalas(),
            modulos = repository.obtenerModulosHorarios()
        )
    )
    val uiState: StateFlow<ReservaUiState> = _uiState.asStateFlow()

    init {
        refrescarDatos()
    }

    fun refrescarDatos() {
        _uiState.value = _uiState.value.copy(cargando = true)
        viewModelScope.launch {
            val listaReservas = repository.cargarReservas()
            val listaFeriados = repository.consultarFeriadosExternos()
            _uiState.value = _uiState.value.copy(
                cargando = false,
                reservas = listaReservas,
                usuarios = repository.listarUsuarios(),
                feriados = listaFeriados
            )
        }
    }

    fun registrarCuentaUsuario(nombre: String, correo: String, clave: String, perfil: String) {
        val res = repository.crearUsuario(nombre, correo, clave, perfil)
        res.fold(
            onSuccess = { usuario ->
                _uiState.value = _uiState.value.copy(
                    usuarios = repository.listarUsuarios(),
                    mensajeFeedback = "Cuenta creada para ${usuario.nombreCompleto} (${usuario.perfil}).",
                    esError = false
                )
            },
            onFailure = { err ->
                _uiState.value = _uiState.value.copy(
                    mensajeFeedback = err.message ?: "Error al crear usuario.",
                    esError = true
                )
            }
        )
    }

    fun eliminarCuentaUsuario(correo: String) {
        val res = repository.eliminarUsuario(correo)
        res.fold(
            onSuccess = {
                _uiState.value = _uiState.value.copy(
                    usuarios = repository.listarUsuarios(),
                    mensajeFeedback = "Cuenta $correo eliminada.",
                    esError = false
                )
            },
            onFailure = { err ->
                _uiState.value = _uiState.value.copy(
                    mensajeFeedback = err.message ?: "No se pudo eliminar la cuenta.",
                    esError = true
                )
            }
        )
    }

    fun verificarFechaFeriado(fecha: String) {
        val feriado = ValidadorReserva.buscarFeriadoEnFecha(fecha, _uiState.value.feriados)
        _uiState.value = _uiState.value.copy(
            alertaFeriado = feriado?.let { "Aviso API Feriados: ${it.nombre} (${it.fecha})" }
        )
    }

    fun registrarReserva(
        sala: Puesto,
        modulo: ModuloHorario,
        fecha: String,
        motivo: String,
        correoUsuario: String,
        nombreUsuario: String
    ) {
        val errorForm = ValidadorReserva.validarFormularioReserva(sala.id, modulo.id, fecha, motivo)
        if (errorForm != null) {
            _uiState.value = _uiState.value.copy(mensajeFeedback = errorForm, esError = true)
            return
        }

        _uiState.value = _uiState.value.copy(cargando = true, mensajeFeedback = null)
        val solicitud = SolicitudReserva(
            codigoReserva = "",
            salaId = sala.id,
            nombreSala = sala.nombre,
            bloqueHorario = "${modulo.etiqueta} (${modulo.rangoHoras})",
            fechaSolicitud = fecha.trim(),
            correoSolicitante = correoUsuario,
            nombreSolicitante = nombreUsuario,
            motivoUso = motivo.trim()
        )

        viewModelScope.launch {
            val resultado = repository.enviarNuevaReserva(solicitud)
            resultado.fold(
                onSuccess = {
                    val actualizadas = repository.cargarReservas()
                    _uiState.value = _uiState.value.copy(
                        cargando = false,
                        reservas = actualizadas,
                        mensajeFeedback = "Solicitud enviada correctamente al servidor.",
                        esError = false
                    )
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(
                        cargando = false,
                        mensajeFeedback = err.message ?: "Error al registrar",
                        esError = true
                    )
                }
            )
        }
    }

    fun gestionarEstado(codigoReserva: String, nuevoEstado: String) {
        _uiState.value = _uiState.value.copy(cargando = true)
        viewModelScope.launch {
            val res = repository.cambiarEstadoReserva(codigoReserva, nuevoEstado)
            res.fold(
                onSuccess = {
                    val actualizadas = repository.cargarReservas()
                    _uiState.value = _uiState.value.copy(
                        cargando = false,
                        reservas = actualizadas,
                        mensajeFeedback = "Reserva $codigoReserva marcada como $nuevoEstado.",
                        esError = false
                    )
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(
                        cargando = false,
                        mensajeFeedback = err.message,
                        esError = true
                    )
                }
            )
        }
    }

    fun eliminarSolicitud(codigoReserva: String) {
        _uiState.value = _uiState.value.copy(cargando = true)
        viewModelScope.launch {
            val res = repository.eliminarReserva(codigoReserva)
            res.fold(
                onSuccess = {
                    val actualizadas = repository.cargarReservas()
                    _uiState.value = _uiState.value.copy(
                        cargando = false,
                        reservas = actualizadas,
                        mensajeFeedback = "Reserva eliminada del sistema.",
                        esError = false
                    )
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(
                        cargando = false,
                        mensajeFeedback = err.message,
                        esError = true
                    )
                }
            )
        }
    }

    fun limpiarMensaje() {
        _uiState.value = _uiState.value.copy(mensajeFeedback = null)
    }
}