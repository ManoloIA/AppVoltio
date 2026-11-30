package com.example.appvoltio.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appvoltio.model.Equipo
import com.example.appvoltio.model.Prueba
import com.example.appvoltio.repository.ClimaRepository
import com.example.appvoltio.repository.EquipoRepository
import com.example.appvoltio.repository.PruebaRepository
import com.example.appvoltio.repository.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FichaEquipoViewModel(
    private val equipoId: Int,
    private val equipoRepository: EquipoRepository,
    private val pruebaRepository: PruebaRepository,
    private val climaRepository: ClimaRepository
) : ViewModel() {

    val equipo: StateFlow<Equipo?> = equipoRepository.equipoPorId(equipoId)
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val pruebas: StateFlow<List<Prueba>> = pruebaRepository.pruebasDeEquipo(equipoId)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val comparacion: StateFlow<ComparacionPrueba?> = pruebas
        .map { calcularComparacion(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _clima = MutableStateFlow<ClimaUiState>(ClimaUiState.Cargando)
    val clima: StateFlow<ClimaUiState> = _clima.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        refrescar()
    }

    /** Pide las pruebas del equipo al servidor y consulta el clima de su ubicación. */
    fun refrescar() {
        viewModelScope.launch {
            val resultado = pruebaRepository.refrescarDeEquipo(equipoId)
            _error.value = (resultado as? Resultado.Error)?.mensaje

            val actual = equipoRepository.equipoPorId(equipoId).first()
            _clima.value = obtenerClimaUi(actual, climaRepository)
        }
    }

    fun eliminar(alEliminar: () -> Unit) {
        val actual = equipo.value ?: return
        viewModelScope.launch {
            when (val resultado = equipoRepository.eliminar(actual)) {
                is Resultado.Exito -> alEliminar()
                is Resultado.Error -> _error.value = resultado.mensaje
            }
        }
    }

    fun eliminarPrueba(prueba: Prueba) {
        viewModelScope.launch {
            val resultado = pruebaRepository.eliminar(prueba)
            _error.value = (resultado as? Resultado.Error)?.mensaje
        }
    }
}
