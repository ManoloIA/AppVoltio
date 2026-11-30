package com.example.appvoltio.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appvoltio.model.Equipo
import com.example.appvoltio.repository.EquipoRepository
import com.example.appvoltio.repository.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ListaEquiposViewModel(private val repository: EquipoRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ListaEquiposUiState())
    val uiState: StateFlow<ListaEquiposUiState> = _uiState.asStateFlow()

    private var todos: List<Equipo> = emptyList()

    init {
        viewModelScope.launch {
            repository.observarTodos().collect { lista ->
                todos = lista
                aplicarFiltro(_uiState.value.busqueda)
            }
        }
    }

    /** Pide los equipos al servidor y actualiza la copia local. */
    fun cargar() {
        viewModelScope.launch {
            when (val resultado = repository.refrescar()) {
                is Resultado.Exito -> _uiState.update { it.copy(error = null) }
                is Resultado.Error -> _uiState.update { it.copy(error = resultado.mensaje) }
            }
        }
    }

    fun onBusquedaChange(texto: String) {
        aplicarFiltro(texto)
    }

    private fun aplicarFiltro(texto: String) {
        val consulta = texto.trim()
        val filtrados = if (consulta.isEmpty()) {
            todos
        } else {
            todos.filter {
                it.codigo.contains(consulta, ignoreCase = true) ||
                    it.ubicacion.contains(consulta, ignoreCase = true)
            }
        }
        _uiState.update { it.copy(busqueda = texto, equipos = filtrados) }
    }
}
