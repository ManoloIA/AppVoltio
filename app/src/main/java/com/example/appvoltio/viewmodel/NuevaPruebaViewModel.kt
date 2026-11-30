package com.example.appvoltio.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appvoltio.model.Prueba
import com.example.appvoltio.repository.PruebaRepository
import com.example.appvoltio.repository.Resultado
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Sirve para registrar una prueba nueva (pruebaId = null) o para editar una existente.
 * Al editar se conservan la fecha y la hora originales de la medición.
 */
class NuevaPruebaViewModel(
    private val equipoId: Int,
    private val pruebaId: Int?,
    private val repository: PruebaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NuevaPruebaUiState(pruebaId = pruebaId))
    val uiState: StateFlow<NuevaPruebaUiState> = _uiState.asStateFlow()

    private var pruebaOriginal: Prueba? = null

    init {
        if (pruebaId != null) {
            viewModelScope.launch {
                val prueba = repository.obtenerPorId(pruebaId) ?: return@launch
                pruebaOriginal = prueba
                _uiState.update {
                    it.copy(
                        valorMedicion = prueba.valorMedicion.toString(),
                        unidad = prueba.unidad,
                        observaciones = prueba.observaciones
                    )
                }
            }
        }
    }

    fun onValorMedicionChange(valor: String) {
        _uiState.update {
            it.copy(valorMedicion = valor, errores = it.errores.copy(valorMedicion = null, general = null))
        }
    }

    fun onUnidadChange(valor: String) {
        _uiState.update {
            it.copy(unidad = valor, errores = it.errores.copy(unidad = null, general = null))
        }
    }

    fun onObservacionesChange(valor: String) {
        _uiState.update { it.copy(observaciones = valor) }
    }

    private fun validar(): Boolean {
        val estado = _uiState.value

        val errorValor = when {
            estado.valorMedicion.isBlank() -> "Campo obligatorio"
            estado.valorMedicion.replace(",", ".")
                .toDoubleOrNull() == null -> "Ingrese un número válido"

            else -> null
        }

        val errores = NuevaPruebaErrores(
            valorMedicion = errorValor,
            unidad = if (estado.unidad.isBlank()) "Campo obligatorio" else null
        )
        _uiState.update { it.copy(errores = errores) }

        return errores.valorMedicion == null && errores.unidad == null
    }

    fun guardar(alGuardar: (Int) -> Unit = {}) {
        if (pruebaId != null && pruebaOriginal == null) return
        if (!validar()) return

        val estado = _uiState.value
        val valor = estado.valorMedicion.replace(",", ".").toDouble()
        val unidad = estado.unidad.trim()
        val observaciones = estado.observaciones.trim()

        viewModelScope.launch {
            val original = pruebaOriginal
            val resultado = if (original != null) {
                repository.actualizar(
                    original.copy(
                        valorMedicion = valor,
                        unidad = unidad,
                        observaciones = observaciones
                    )
                )
            } else {
                repository.guardar(
                    Prueba(
                        equipoId = equipoId,
                        fecha = LocalDate.now().toString(),
                        hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")),
                        valorMedicion = valor,
                        unidad = unidad,
                        observaciones = observaciones
                    )
                )
            }

            when (resultado) {
                is Resultado.Exito -> {
                    _uiState.value = NuevaPruebaUiState()
                    alGuardar(resultado.dato.id)
                }
                is Resultado.Error -> _uiState.update {
                    it.copy(errores = it.errores.copy(general = resultado.mensaje))
                }
            }
        }
    }
}
