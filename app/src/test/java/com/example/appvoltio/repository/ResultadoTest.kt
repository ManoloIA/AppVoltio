package com.example.appvoltio.repository

import com.example.appvoltio.errorHttp
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ResultadoTest {

    private fun comoError(resultado: Resultado<*>): Resultado.Error {
        assertTrue(resultado is Resultado.Error)
        return resultado as Resultado.Error
    }

    @Test
    fun devuelveExitoConElDatoCuandoLaLlamadaResulta() = runBlocking {
        val resultado = llamadaSegura { 42 }

        assertEquals(Resultado.Exito(42), resultado)
    }

    @Test
    fun convierteConflictoEnDuplicadoConElMensajeDelServidor() = runBlocking {
        val resultado = llamadaSegura<Unit> {
            throw errorHttp(409, """{"mensaje":"Ya existe un equipo con ese código"}""")
        }

        val error = comoError(resultado)
        assertEquals(TipoError.DUPLICADO, error.tipo)
        assertEquals("Ya existe un equipo con ese código", error.mensaje)
    }

    @Test
    fun convierteSolicitudInvalidaEnInvalido() = runBlocking {
        val resultado = llamadaSegura<Unit> { throw errorHttp(400) }

        val error = comoError(resultado)
        assertEquals(TipoError.INVALIDO, error.tipo)
        assertEquals("Los datos enviados no son válidos", error.mensaje)
    }

    @Test
    fun convierteNoAutorizadoEnCredenciales() = runBlocking {
        val resultado = llamadaSegura<Unit> { throw errorHttp(401) }

        val error = comoError(resultado)
        assertEquals(TipoError.CREDENCIALES, error.tipo)
        assertEquals("Usuario o contraseña incorrectos", error.mensaje)
    }

    @Test
    fun convierteNoEncontradoEnNoEncontrado() = runBlocking {
        val resultado = llamadaSegura<Unit> { throw errorHttp(404) }

        val error = comoError(resultado)
        assertEquals(TipoError.NO_ENCONTRADO, error.tipo)
        assertEquals("No se encontró el registro en el servidor", error.mensaje)
    }

    @Test
    fun usaUnMensajePorDefectoSiElCuerpoNoEsJson() = runBlocking {
        val resultado = llamadaSegura<Unit> { throw errorHttp(409, "esto no es json") }

        val error = comoError(resultado)
        assertEquals(TipoError.DUPLICADO, error.tipo)
        assertEquals("El registro ya existe", error.mensaje)
    }

    @Test
    fun convierteErrorDelServidorEnServidor() = runBlocking {
        val resultado = llamadaSegura<Unit> { throw errorHttp(500) }

        val error = comoError(resultado)
        assertEquals(TipoError.SERVIDOR, error.tipo)
        assertEquals("Error del servidor", error.mensaje)
    }

    @Test
    fun convierteUnProblemaDeRedEnSinConexion() = runBlocking {
        val resultado = llamadaSegura<Unit> { throw IOException("sin red") }

        val error = comoError(resultado)
        assertEquals(TipoError.SIN_CONEXION, error.tipo)
        assertEquals("No hay conexión con el servidor", error.mensaje)
    }

    @Test
    fun convierteCualquierOtroErrorEnServidor() = runBlocking {
        val resultado = llamadaSegura<Unit> { throw IllegalStateException("inesperado") }

        val error = comoError(resultado)
        assertEquals(TipoError.SERVIDOR, error.tipo)
        assertEquals("Respuesta inesperada del servidor", error.mensaje)
    }
}
