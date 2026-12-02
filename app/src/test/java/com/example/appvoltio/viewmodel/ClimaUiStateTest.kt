package com.example.appvoltio.viewmodel

import com.example.appvoltio.model.Clima
import com.example.appvoltio.model.Equipo
import com.example.appvoltio.repository.ClimaRepository
import com.example.appvoltio.repository.Resultado
import com.example.appvoltio.repository.TipoError
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ClimaUiStateTest {

    private val climaRepository = mockk<ClimaRepository>()

    private val equipoConGps = Equipo(
        id = 1, codigo = "TR-001", tipo = "Transformador", ubicacion = "Norte",
        latitud = -33.4, longitud = -70.6
    )

    @Test
    fun sinEquipoNoHayUbicacion() = runBlocking {
        assertEquals(ClimaUiState.SinUbicacion, obtenerClimaUi(null, climaRepository))
    }

    @Test
    fun equipoSinCoordenadasNoConsultaElClima() = runBlocking {
        val equipo = Equipo(id = 1, codigo = "TR-001", tipo = "T", ubicacion = "Norte")

        val estado = obtenerClimaUi(equipo, climaRepository)

        assertEquals(ClimaUiState.SinUbicacion, estado)
        coVerify(exactly = 0) { climaRepository.obtener(any(), any()) }
    }

    @Test
    fun equipoSoloConLatitudNoConsultaElClima() = runBlocking {
        val equipo = Equipo(id = 1, codigo = "TR-001", tipo = "T", ubicacion = "Norte", latitud = -33.4)

        assertEquals(ClimaUiState.SinUbicacion, obtenerClimaUi(equipo, climaRepository))
    }

    @Test
    fun climaDisponibleCuandoLaApiResponde() = runBlocking {
        coEvery { climaRepository.obtener(-33.4, -70.6) } returns Resultado.Exito(Clima(18.5, 60))

        val estado = obtenerClimaUi(equipoConGps, climaRepository)

        assertEquals(ClimaUiState.Disponible(18.5, 60), estado)
    }

    @Test
    fun climaNoDisponibleCuandoLaApiFalla() = runBlocking {
        coEvery { climaRepository.obtener(-33.4, -70.6) } returns
            Resultado.Error(TipoError.SIN_CONEXION, "No hay conexión")

        val estado = obtenerClimaUi(equipoConGps, climaRepository)

        assertEquals(ClimaUiState.NoDisponible("Clima no disponible por ahora"), estado)
    }
}
