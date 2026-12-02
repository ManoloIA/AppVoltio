package com.example.appvoltio.repository

import com.example.appvoltio.data.EquipoDao
import com.example.appvoltio.data.remote.EquipoDto
import com.example.appvoltio.data.remote.EquiposApi
import com.example.appvoltio.errorHttp
import com.example.appvoltio.model.Equipo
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

class EquipoRepositoryTest {

    private val dao = mockk<EquipoDao>(relaxed = true)
    private val api = mockk<EquiposApi>()
    private val repositorio = EquipoRepository(dao, api)

    private val equipo1 = Equipo(id = 1, codigo = "TR-001", tipo = "Transformador", ubicacion = "Norte")
    private val dto1 = EquipoDto(id = 1, codigo = "TR-001", tipo = "Transformador", ubicacion = "Norte")
    private val equipoNuevo = Equipo(codigo = "TR-001", tipo = "Transformador", ubicacion = "Norte")

    @Test
    fun observarTodosEntregaLosEquiposDeRoom() = runBlocking {
        every { dao.observarTodos() } returns flowOf(listOf(equipo1))

        assertEquals(listOf(equipo1), repositorio.observarTodos().first())
    }

    @Test
    fun equipoPorIdEntregaElEquipoDeRoom() = runBlocking {
        every { dao.observarPorId(1) } returns flowOf(equipo1)

        assertEquals(equipo1, repositorio.equipoPorId(1).first())
    }

    @Test
    fun refrescarGuardaLosEquiposRemotosYBorraLosQueYaNoExisten() = runBlocking {
        coEvery { api.listarEquipos() } returns listOf(dto1)

        val resultado = repositorio.refrescar()

        assertTrue(resultado is Resultado.Exito)
        coVerify { dao.upsertTodos(listOf(equipo1)) }
        coVerify { dao.eliminarFueraDe(listOf(1)) }
    }

    @Test
    fun refrescarConListaVaciaBorraLosEquiposLocales() = runBlocking {
        coEvery { api.listarEquipos() } returns emptyList()

        repositorio.refrescar()

        coVerify { dao.eliminarTodos() }
        coVerify(exactly = 0) { dao.upsertTodos(any()) }
    }

    @Test
    fun refrescarSinConexionDevuelveErrorYNoTocaRoom() = runBlocking {
        coEvery { api.listarEquipos() } throws IOException("sin red")

        val resultado = repositorio.refrescar()

        assertEquals(TipoError.SIN_CONEXION, (resultado as Resultado.Error).tipo)
        coVerify(exactly = 0) { dao.upsertTodos(any()) }
        coVerify(exactly = 0) { dao.eliminarTodos() }
    }

    @Test
    fun guardarEnviaElEquipoSinIdYLoGuardaConElIdDelServidor() = runBlocking {
        coEvery { api.crearEquipo(any()) } returns dto1

        val resultado = repositorio.guardar(equipoNuevo)

        assertEquals(Resultado.Exito(equipo1), resultado)
        coVerify { api.crearEquipo(match { it.id == null && it.codigo == "TR-001" }) }
        coVerify { dao.upsert(equipo1) }
    }

    @Test
    fun guardarConCodigoDuplicadoDevuelveErrorYNoGuardaEnRoom() = runBlocking {
        coEvery { api.crearEquipo(any()) } throws errorHttp(409, """{"mensaje":"Ya existe un equipo con ese código"}""")

        val resultado = repositorio.guardar(equipoNuevo)

        assertEquals(TipoError.DUPLICADO, (resultado as Resultado.Error).tipo)
        coVerify(exactly = 0) { dao.upsert(any()) }
    }

    @Test
    fun actualizarEnviaElCambioAlServidorYLoReflejaEnRoom() = runBlocking {
        val modificado = equipo1.copy(ubicacion = "Planta Quilicura")
        coEvery { api.actualizarEquipo(1, any()) } returns dto1.copy(ubicacion = "Planta Quilicura")

        val resultado = repositorio.actualizar(modificado)

        assertEquals(Resultado.Exito(modificado), resultado)
        coVerify { dao.upsert(modificado) }
    }

    @Test
    fun actualizarConErrorDelServidorNoCambiaRoom() = runBlocking {
        coEvery { api.actualizarEquipo(1, any()) } throws errorHttp(404)

        val resultado = repositorio.actualizar(equipo1)

        assertEquals(TipoError.NO_ENCONTRADO, (resultado as Resultado.Error).tipo)
        coVerify(exactly = 0) { dao.upsert(any()) }
    }

    @Test
    fun eliminarBorraEnElServidorYEnRoom() = runBlocking {
        coEvery { api.eliminarEquipo(1) } returns Unit

        val resultado = repositorio.eliminar(equipo1)

        assertTrue(resultado is Resultado.Exito)
        coVerify { dao.eliminar(equipo1) }
    }

    @Test
    fun eliminarConErrorDelServidorConservaElEquipoLocal() = runBlocking {
        coEvery { api.eliminarEquipo(1) } throws IOException("sin red")

        val resultado = repositorio.eliminar(equipo1)

        assertTrue(resultado is Resultado.Error)
        coVerify(exactly = 0) { dao.eliminar(any()) }
    }
}
