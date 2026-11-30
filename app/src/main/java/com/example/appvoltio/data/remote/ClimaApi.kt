package com.example.appvoltio.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

// API externa: Open-Meteo (clima actual por latitud y longitud, sin clave)
interface ClimaApi {

    @GET("v1/forecast")
    suspend fun obtenerClima(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current") actual: String
    ): ClimaRespuesta
}
