package com.example.appvoltio.repository

import com.example.appvoltio.data.PruebaDao
import com.example.appvoltio.data.remote.EquiposApi
import com.example.appvoltio.data.remote.PruebaDto
import com.example.appvoltio.model.Prueba
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PruebaRepositoryTest {

    private val dao = mockk<PruebaDao>(relaxed = true)
    private val api = mockk<EquiposApi>()
    private val repositorio = PruebaRepository(dao, api)

    private val prueba1 = Prueba(1, 5, "2026-11-20", "10:30", 250.0, "MΩ", "Ok")
    private val dto1 = PruebaDto(1, 5, "2026-11-20", "10:30", 250.0, "MΩ", "Ok")
    private val pruebaNueva = Prueba(equipoId = 5, fecha = "2026-11-20", hora = "10:30", valorMedicion = 250.0, unidad = "MΩ", observaciones = "Ok")

    @Test
    fun pruebasDeEquipoEntregaLasPruebasDeRoom() = runBlocking {
        every { dao.observarPorEquipo(5) } returns flowOf(listOf(prueba1))

        assertEquals(listOf(prueba1), repositorio.pruebasDeEquipo(5).first())
    }

    @Test
    fun obtenerPorIdEntregaLaPruebaDeRoom() = runBlocking {
        coEvery { dao.obtenerPorId(1) } returns prueba1

        assertEquals(prueba1, repositorio.obtenerPorId(1))
    }

    @Test
    fun refrescarGuardaLasPruebasRemotasYBorraLasQueYaNoExisten() = runBlocking {
        coEvery { api.listarPruebas(5) } returns listOf(dto1)

        val resultado = repositorio.refrescarDeEquipo(5)

        assertTrue(resultado is Resultado.Exito)
        coVerify { dao.upsertTodos(listOf(prueba1)) }
        coVerify { dao.eliminarDeEquipoFueraDe(5, listOf(1)) }
    }

    @Test
    fun refrescarConListaVaciaBorraLasPruebasDelEquipo() = runBlocking {
        coEvery { api.listarPruebas(5) } returns emptyList()

        repositorio.refrescarDeEquipo(5)

        coVerify { dao.eliminarDeEquipo(5) }
        coVerify(exactly = 0) { dao.upsertTodos(any()) }
    }

    @Test
    fun refrescarSinConexionDevuelveError() = runBlocking {
        coEvery { api.listarPruebas(5) } throws IOException("sin red")

        val resultado = repositorio.refrescarDeEquipo(5)

        assertEquals(TipoError.SIN_CONEXION, (resultado as Resultado.Error).tipo)
    }

    @Test
    fun guardarEnviaLaPruebaAlEquipoYLaGuardaEnRoom() = runBlocking {
        coEvery { api.crearPrueba(5, any()) } returns dto1

        val resultado = repositorio.guardar(pruebaNueva)

        assertEquals(Resultado.Exito(prueba1), resultado)
        coVerify { api.crearPrueba(5, match { it.id == null && it.valorMedicion == 250.0 }) }
        coVerify { dao.upsert(prueba1) }
    }

    @Test
    fun guardarConErrorNoGuardaEnRoom() = runBlocking {
        coEvery { api.crearPrueba(5, any()) } throws IOException("sin red")

        val resultado = repositorio.guardar(pruebaNueva)

        assertTrue(resultado is Resultado.Error)
        coVerify(exactly = 0) { dao.upsert(any()) }
    }

    @Test
    fun actualizarEnviaElCambioYLoReflejaEnRoom() = runBlocking {
        val modificada = prueba1.copy(valorMedicion = 300.0)
        coEvery { api.actualizarPrueba(1, any()) } returns dto1.copy(valorMedicion = 300.0)

        val resultado = repositorio.actualizar(modificada)

        assertEquals(Resultado.Exito(modificada), resultado)
        coVerify { dao.upsert(modificada) }
    }

    @Test
    fun eliminarBorraEnElServidorYEnRoom() = runBlocking {
        coEvery { api.eliminarPrueba(1) } returns Unit

        val resultado = repositorio.eliminar(prueba1)

        assertTrue(resultado is Resultado.Exito)
        coVerify { dao.eliminar(prueba1) }
    }

    @Test
    fun eliminarConErrorConservaLaPruebaLocal() = runBlocking {
        coEvery { api.eliminarPrueba(1) } throws IOException("sin red")

        val resultado = repositorio.eliminar(prueba1)

        assertTrue(resultado is Resultado.Error)
        coVerify(exactly = 0) { dao.eliminar(any()) }
    }
}
