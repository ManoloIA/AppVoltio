package com.example.appvoltio.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appvoltio.model.Equipo
import com.example.appvoltio.repository.EquipoRepository
import com.example.appvoltio.repository.Resultado
import com.example.appvoltio.repository.TipoError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegistroEquipoViewModel(private val repository: EquipoRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RegistroEquipoUiState())
    val uiState: StateFlow<RegistroEquipoUiState> = _uiState.asStateFlow()

    fun iniciarNuevo() {
        _uiState.value = RegistroEquipoUiState()
    }

    fun cargarParaEditar(equipoId: Int) {
        _uiState.value = RegistroEquipoUiState(equipoId = equipoId)
        viewModelScope.launch {
            val equipo = repository.equipoPorId(equipoId).first() ?: return@launch
            _uiState.value = RegistroEquipoUiState(
                equipoId = equipo.id,
                codigo = equipo.codigo,
                tipo = equipo.tipo,
                ubicacion = equipo.ubicacion,
                fotoUri = equipo.fotoUri,
                latitud = equipo.latitud,
                longitud = equipo.longitud
            )
        }
    }

    fun onCodigoChange(valor: String) {
        _uiState.update {
            it.copy(codigo = valor, errores = it.errores.copy(codigo = null, general = null))
        }
    }

    fun onTipoChange(valor: String) {
        _uiState.update {
            it.copy(tipo = valor, errores = it.errores.copy(tipo = null, general = null))
        }
    }

    fun onUbicacionChange(valor: String) {
        _uiState.update {
            it.copy(ubicacion = valor, errores = it.errores.copy(ubicacion = null, general = null))
        }
    }

    fun onFotoCapturada(uri: String) {
        _uiState.update { it.copy(fotoUri = uri, errores = it.errores.copy(foto = null)) }
    }

    fun onPermisoCamaraDenegado() {
        _uiState.update {
            it.copy(errores = it.errores.copy(foto = "Se necesita el permiso de cámara para tomar la foto"))
        }
    }

    fun onUbicacionGpsObtenida(latitud: Double, longitud: Double) {
        _uiState.update {
            it.copy(latitud = latitud, longitud = longitud, errores = it.errores.copy(gps = null))
        }
    }

    fun onUbicacionGpsNoDisponible() {
        _uiState.update {
            it.copy(errores = it.errores.copy(gps = "No se pudo obtener la ubicación. Revisa que el GPS esté activado."))
        }
    }

    fun onPermisoUbicacionDenegado() {
        _uiState.update {
            it.copy(errores = it.errores.copy(gps = "Se necesita el permiso de ubicación para registrar el GPS"))
        }
    }

    private fun validar(): Boolean {
        val estado = _uiState.value

        val errores = estado.errores.copy(
            codigo = if (estado.codigo.isBlank()) "Campo obligatorio" else null,
            tipo = if (estado.tipo.isBlank()) "Campo obligatorio" else null,
            ubicacion = if (estado.ubicacion.isBlank()) "Campo obligatorio" else null,
            general = null
        )

        _uiState.update { it.copy(errores = errores) }

        return errores.codigo == null && errores.tipo == null && errores.ubicacion == null
    }

    fun guardar(alGuardar: () -> Unit = {}) {
        if (!validar()) return

        val estado = _uiState.value
        val equipo = Equipo(
            id = estado.equipoId ?: 0,
            codigo = estado.codigo.trim(),
            tipo = estado.tipo,
            ubicacion = estado.ubicacion.trim(),
            fotoUri = estado.fotoUri,
            latitud = estado.latitud,
            longitud = estado.longitud
        )

        viewModelScope.launch {
            val resultado = if (estado.equipoId == null) {
                repository.guardar(equipo)
            } else {
                repository.actualizar(equipo)
            }

            when (resultado) {
                is Resultado.Exito -> {
                    _uiState.value = RegistroEquipoUiState()
                    alGuardar()
                }
                is Resultado.Error -> _uiState.update {
                    if (resultado.tipo == TipoError.DUPLICADO) {
                        it.copy(errores = it.errores.copy(codigo = "Ya existe un equipo con ese código"))
                    } else {
                        it.copy(errores = it.errores.copy(general = resultado.mensaje))
                    }
                }
            }
        }
    }
}
