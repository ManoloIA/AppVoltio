package com.example.appvoltio.repository

import com.example.appvoltio.data.remote.ClimaApi
import com.example.appvoltio.model.Clima
import kotlin.math.roundToInt

/** Consume la API externa Open-Meteo para conocer el clima del lugar donde está el equipo. */
class ClimaRepository(private val api: ClimaApi) {

    suspend fun obtener(latitud: Double, longitud: Double): Resultado<Clima> = llamadaSegura {
        val actual = api.obtenerClima(latitud, longitud, VARIABLES).current
            ?: error("Respuesta sin datos de clima")
        Clima(
            temperatura = actual.temperatura ?: error("Respuesta sin temperatura"),
            humedad = (actual.humedad ?: error("Respuesta sin humedad")).roundToInt()
        )
    }

    private companion object {
        const val VARIABLES = "temperature_2m,relative_humidity_2m"
    }
}
