package com.example.appvoltio.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface EquiposApi {

    @GET("api/equipos")
    suspend fun listarEquipos(): List<EquipoDto>

    @POST("api/equipos")
    suspend fun crearEquipo(@Body equipo: EquipoDto): EquipoDto

    @PUT("api/equipos/{id}")
    suspend fun actualizarEquipo(@Path("id") id: Int, @Body equipo: EquipoDto): EquipoDto

    @DELETE("api/equipos/{id}")
    suspend fun eliminarEquipo(@Path("id") id: Int)

    @GET("api/equipos/{id}/pruebas")
    suspend fun listarPruebas(@Path("id") equipoId: Int): List<PruebaDto>

    @POST("api/equipos/{id}/pruebas")
    suspend fun crearPrueba(@Path("id") equipoId: Int, @Body prueba: PruebaDto): PruebaDto

    @PUT("api/pruebas/{id}")
    suspend fun actualizarPrueba(@Path("id") id: Int, @Body prueba: PruebaDto): PruebaDto

    @DELETE("api/pruebas/{id}")
    suspend fun eliminarPrueba(@Path("id") id: Int)
}
