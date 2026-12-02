package com.example.appvoltio.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appvoltio.model.Usuario
import com.example.appvoltio.repository.Resultado
import com.example.appvoltio.repository.TipoError
import com.example.appvoltio.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class UsuariosViewModel(private val repository: UsuarioRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(UsuariosUiState())
    val uiState: StateFlow<UsuariosUiState> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            when (val resultado = repository.listar()) {
                is Resultado.Exito -> _uiState.update {
                    it.copy(usuarios = resultado.dato, error = null)
                }
                is Resultado.Error -> _uiState.update { it.copy(error = resultado.mensaje) }
            }
        }
    }

    fun iniciarEdicion(usuario: Usuario) {
        _uiState.update { it.copy(edicion = EdicionUsuario(usuario.id, usuario.usuario)) }
    }

    fun cancelarEdicion() {
        _uiState.update { it.copy(edicion = null) }
    }

    fun onEdicionUsuarioChange(valor: String) {
        _uiState.update {
            it.copy(edicion = it.edicion?.copy(usuario = valor, errorUsuario = null))
        }
    }

    fun onEdicionClaveChange(valor: String) {
        _uiState.update {
            it.copy(edicion = it.edicion?.copy(clave = valor, errorClave = null))
        }
    }

    fun guardarEdicion() {
        val edicion = _uiState.value.edicion ?: return

        val errorUsuario = when {
            edicion.usuario.isBlank() -> "Campo obligatorio"
            edicion.usuario.trim().length < 3 -> "Mínimo 3 caracteres"
            else -> null
        }
        val errorClave = if (edicion.clave.isNotBlank() && edicion.clave.length < 4) {
            "Mínimo 4 caracteres"
        } else {
            null
        }

        if (errorUsuario != null || errorClave != null) {
            _uiState.update {
                it.copy(edicion = edicion.copy(errorUsuario = errorUsuario, errorClave = errorClave))
            }
            return
        }

        viewModelScope.launch {
            val clave = edicion.clave.ifBlank { null }
            when (val resultado = repository.actualizar(edicion.id, edicion.usuario.trim(), clave)) {
                is Resultado.Exito -> {
                    _uiState.update { it.copy(edicion = null) }
                    cargar()
                }
                is Resultado.Error -> _uiState.update {
                    if (resultado.tipo == TipoError.DUPLICADO) {
                        it.copy(edicion = edicion.copy(errorUsuario = "Ese usuario ya existe"))
                    } else {
                        it.copy(edicion = null, error = resultado.mensaje)
                    }
                }
            }
        }
    }

    fun eliminar(usuario: Usuario) {
        viewModelScope.launch {
            when (val resultado = repository.eliminar(usuario.id)) {
                is Resultado.Exito -> cargar()
                is Resultado.Error -> _uiState.update { it.copy(error = resultado.mensaje) }
            }
        }
    }
}
