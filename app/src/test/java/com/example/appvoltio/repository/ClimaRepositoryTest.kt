package com.example.appvoltio.repository

import com.example.appvoltio.data.remote.ClimaActualDto
import com.example.appvoltio.data.remote.ClimaApi
import com.example.appvoltio.data.remote.ClimaRespuesta
import com.example.appvoltio.model.Clima
import io.mockk.coEvery
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ClimaRepositoryTest {

    private val api = mockk<ClimaApi>()
    private val repositorio = ClimaRepository(api)

    private val variables = "temperature_2m,relative_humidity_2m"

    @Test
    fun obtenerDevuelveTemperaturaYHumedad() = runBlocking {
        coEvery { api.obtenerClima(-33.4, -70.6, variables) } returns
            ClimaRespuesta(ClimaActualDto(18.5, 60.0))

        val resultado = repositorio.obtener(-33.4, -70.6)

        assertEquals(Resultado.Exito(Clima(18.5, 60)), resultado)
    }

    @Test
    fun obtenerRedondeaLaHumedad() = runBlocking {
        coEvery { api.obtenerClima(1.0, 2.0, variables) } returns
            ClimaRespuesta(ClimaActualDto(10.0, 59.6))

        val resultado = repositorio.obtener(1.0, 2.0)

        assertEquals(Resultado.Exito(Clima(10.0, 60)), resultado)
    }

    @Test
    fun respuestaSinDatosActualesEsErrorDelServidor() = runBlocking {
        coEvery { api.obtenerClima(1.0, 2.0, variables) } returns ClimaRespuesta(null)

        val resultado = repositorio.obtener(1.0, 2.0)

        assertEquals(TipoError.SERVIDOR, (resultado as Resultado.Error).tipo)
    }

    @Test
    fun respuestaSinTemperaturaEsErrorDelServidor() = runBlocking {
        coEvery { api.obtenerClima(1.0, 2.0, variables) } returns
            ClimaRespuesta(ClimaActualDto(null, 50.0))

        val resultado = repositorio.obtener(1.0, 2.0)

        assertEquals(TipoError.SERVIDOR, (resultado as Resultado.Error).tipo)
    }

    @Test
    fun respuestaSinHumedadEsErrorDelServidor() = runBlocking {
        coEvery { api.obtenerClima(1.0, 2.0, variables) } returns
            ClimaRespuesta(ClimaActualDto(12.0, null))

        val resultado = repositorio.obtener(1.0, 2.0)

        assertEquals(TipoError.SERVIDOR, (resultado as Resultado.Error).tipo)
    }

    @Test
    fun sinConexionDevuelveError() = runBlocking {
        coEvery { api.obtenerClima(1.0, 2.0, variables) } throws IOException("sin red")

        val resultado = repositorio.obtener(1.0, 2.0)

        assertEquals(TipoError.SIN_CONEXION, (resultado as Resultado.Error).tipo)
    }
}
