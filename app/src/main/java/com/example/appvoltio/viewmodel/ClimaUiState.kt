package com.example.appvoltio.viewmodel

import com.example.appvoltio.model.Equipo
import com.example.appvoltio.repository.ClimaRepository
import com.example.appvoltio.repository.Resultado

sealed class ClimaUiState {
    data object Cargando : ClimaUiState()
    data object SinUbicacion : ClimaUiState()
    data class Disponible(val temperatura: Double, val humedad: Int) : ClimaUiState()
    data class NoDisponible(val mensaje: String) : ClimaUiState()
}

/** Consulta el clima del lugar del equipo (API externa) y lo convierte en estado de pantalla. */
suspend fun obtenerClimaUi(equipo: Equipo?, climaRepository: ClimaRepository): ClimaUiState {
    val latitud = equipo?.latitud
    val longitud = equipo?.longitud
    if (latitud == null || longitud == null) return ClimaUiState.SinUbicacion

    return when (val resultado = climaRepository.obtener(latitud, longitud)) {
        is Resultado.Exito -> ClimaUiState.Disponible(
            resultado.dato.temperatura,
            resultado.dato.humedad
        )
        is Resultado.Error -> ClimaUiState.NoDisponible("Clima no disponible por ahora")
    }
}
