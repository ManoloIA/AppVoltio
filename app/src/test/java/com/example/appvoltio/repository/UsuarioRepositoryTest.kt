package com.example.appvoltio.repository

import com.example.appvoltio.data.remote.ActualizarUsuarioRequest
import com.example.appvoltio.data.remote.LoginRequest
import com.example.appvoltio.data.remote.UsuarioDto
import com.example.appvoltio.data.remote.UsuarioRequest
import com.example.appvoltio.data.remote.UsuariosApi
import com.example.appvoltio.errorHttp
import com.example.appvoltio.model.Usuario
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UsuarioRepositoryTest {

    private val api = mockk<UsuariosApi>()
    private val repositorio = UsuarioRepository(api)

    @Test
    fun loginCorrectoDevuelveElUsuario() = runBlocking {
        coEvery { api.login(LoginRequest("admin", "admin123")) } returns UsuarioDto(1, "admin", true)

        val resultado = repositorio.login("admin", "admin123")

        assertEquals(Resultado.Exito(Usuario(1, "admin", true)), resultado)
    }

    @Test
    fun loginIncorrectoDevuelveErrorDeCredenciales() = runBlocking {
        coEvery { api.login(any()) } throws errorHttp(401, """{"mensaje":"Usuario o contraseña incorrectos"}""")

        val resultado = repositorio.login("admin", "mala")

        assertEquals(TipoError.CREDENCIALES, (resultado as Resultado.Error).tipo)
    }

    @Test
    fun listarDevuelveLosUsuarios() = runBlocking {
        coEvery { api.listar() } returns listOf(UsuarioDto(1, "admin", true), UsuarioDto(2, "tecnico1", false))

        val resultado = repositorio.listar()

        assertEquals(
            Resultado.Exito(listOf(Usuario(1, "admin", true), Usuario(2, "tecnico1", false))),
            resultado
        )
    }

    @Test
    fun crearEnviaUsuarioYClave() = runBlocking {
        coEvery { api.crear(UsuarioRequest("tecnico1", "1234")) } returns UsuarioDto(2, "tecnico1", false)

        val resultado = repositorio.crear("tecnico1", "1234")

        assertEquals(Resultado.Exito(Usuario(2, "tecnico1", false)), resultado)
    }

    @Test
    fun crearUsuarioExistenteDevuelveDuplicado() = runBlocking {
        coEvery { api.crear(any()) } throws errorHttp(409, """{"mensaje":"Ese usuario ya existe"}""")

        val resultado = repositorio.crear("admin", "1234")

        assertEquals(TipoError.DUPLICADO, (resultado as Resultado.Error).tipo)
    }

    @Test
    fun actualizarEnviaLosNuevosDatos() = runBlocking {
        coEvery { api.actualizar(2, ActualizarUsuarioRequest("tecnico2", null)) } returns UsuarioDto(2, "tecnico2", false)

        val resultado = repositorio.actualizar(2, "tecnico2", null)

        assertEquals(Resultado.Exito(Usuario(2, "tecnico2", false)), resultado)
    }

    @Test
    fun eliminarDevuelveExito() = runBlocking {
        coEvery { api.eliminar(2) } returns Unit

        assertTrue(repositorio.eliminar(2) is Resultado.Exito)
    }

    @Test
    fun eliminarAdministradorDevuelveConflicto() = runBlocking {
        coEvery { api.eliminar(1) } throws errorHttp(409, """{"mensaje":"No se puede eliminar al administrador"}""")

        val resultado = repositorio.eliminar(1)

        assertEquals("No se puede eliminar al administrador", (resultado as Resultado.Error).mensaje)
    }
}
