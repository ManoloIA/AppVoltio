package com.example.appvoltio.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appvoltio.model.Equipo
import com.example.appvoltio.model.Prueba
import com.example.appvoltio.repository.ClimaRepository
import com.example.appvoltio.repository.EquipoRepository
import com.example.appvoltio.repository.PruebaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ResumenViewModel(
    private val equipoId: Int,
    private val pruebaId: Int,
    private val equipoRepository: EquipoRepository,
    pruebaRepository: PruebaRepository,
    private val climaRepository: ClimaRepository
) : ViewModel() {

    val equipo: StateFlow<Equipo?> = equipoRepository.equipoPorId(equipoId)
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val pruebasDelEquipo: StateFlow<List<Prueba>> = pruebaRepository.pruebasDeEquipo(equipoId)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val prueba: StateFlow<Prueba?> = pruebasDelEquipo
        .map { lista -> lista.firstOrNull { it.id == pruebaId } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val comparacion: StateFlow<ComparacionPrueba?> = pruebasDelEquipo
        .map { lista -> calcularComparacion(lista, lista.firstOrNull { it.id == pruebaId }) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _clima = MutableStateFlow<ClimaUiState>(ClimaUiState.Cargando)
    val clima: StateFlow<ClimaUiState> = _clima.asStateFlow()

    init {
        viewModelScope.launch {
            val actual = equipoRepository.equipoPorId(equipoId).first()
            _clima.value = obtenerClimaUi(actual, climaRepository)
        }
    }
}
