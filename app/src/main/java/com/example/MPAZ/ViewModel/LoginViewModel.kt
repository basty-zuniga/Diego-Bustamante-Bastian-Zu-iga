package com.example.MPAZ.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.MPAZ.Data.ReservaRepository
import com.example.MPAZ.Logic.ValidadorReserva
import com.example.MPAZ.Model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val cargando: Boolean = false,
    val usuarioAutenticado: Usuario? = null,
    val mensajeError: String? = null
)

class LoginViewModel(
    private val repository: ReservaRepository = ReservaRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun iniciarSesion(correo: String, clave: String) {
        val errorValidacion = ValidadorReserva.validarCredenciales(correo, clave)
        if (errorValidacion != null) {
            _uiState.value = LoginUiState(mensajeError = errorValidacion)
            return
        }

        _uiState.value = LoginUiState(cargando = true)
        viewModelScope.launch {
            val resultado = repository.autenticar(correo.trim(), clave.trim())
            resultado.fold(
                onSuccess = { usuario ->
                    _uiState.value = LoginUiState(usuarioAutenticado = usuario)
                },
                onFailure = { error ->
                    _uiState.value = LoginUiState(mensajeError = error.message ?: "Error al iniciar sesión")
                }
            )
        }
    }

    fun registrarUsuario(nombre: String, correo: String, clave: String, perfil: String) {
        val resultado = repository.crearUsuario(nombre, correo, clave, perfil)
        resultado.onFailure { error ->
            _uiState.value = _uiState.value.copy(
                mensajeError = error.message ?: "No se pudo registrar el usuario."
            )
        }
    }

    fun recuperarClave(correo: String, nuevaClave: String) {
        val resultado = repository.actualizarClaveUsuario(correo, nuevaClave)
        resultado.onFailure { error ->
            _uiState.value = _uiState.value.copy(
                mensajeError = error.message ?: "No se pudo restablecer la contraseña."
            )
        }
    }

    fun limpiarError() {
        _uiState.value = _uiState.value.copy(mensajeError = null)
    }
}