package com.example.appvoltio.repository

import com.google.gson.Gson
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import retrofit2.HttpException

sealed class Resultado<out T> {
    data class Exito<out T>(val dato: T) : Resultado<T>()
    data class Error(val tipo: TipoError, val mensaje: String) : Resultado<Nothing>()
}

enum class TipoError {
    SIN_CONEXION,
    DUPLICADO,
    NO_ENCONTRADO,
    CREDENCIALES,
    INVALIDO,
    SERVIDOR
}

private data class ErrorServidor(val mensaje: String? = null)

/**
 * Ejecuta una llamada al servidor y convierte las excepciones de red en un [Resultado.Error],
 * para que los ViewModel nunca se caigan por un problema de conexión.
 */
suspend fun <T> llamadaSegura(bloque: suspend () -> T): Resultado<T> {
    return try {
        Resultado.Exito(bloque())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        Resultado.Error(tipoDe(e.code()), mensajeDe(e))
    } catch (e: IOException) {
        Resultado.Error(TipoError.SIN_CONEXION, "No hay conexión con el servidor")
    } catch (e: Exception) {
        Resultado.Error(TipoError.SERVIDOR, "Respuesta inesperada del servidor")
    }
}

private fun tipoDe(codigo: Int): TipoError = when (codigo) {
    400 -> TipoError.INVALIDO
    401 -> TipoError.CREDENCIALES
    404 -> TipoError.NO_ENCONTRADO
    409 -> TipoError.DUPLICADO
    else -> TipoError.SERVIDOR
}

private fun mensajeDe(e: HttpException): String {
    val delServidor = try {
        val cuerpo = e.response()?.errorBody()?.string()
        Gson().fromJson(cuerpo, ErrorServidor::class.java)?.mensaje
    } catch (ex: Exception) {
        null
    }
    return delServidor ?: when (e.code()) {
        400 -> "Los datos enviados no son válidos"
        401 -> "Usuario o contraseña incorrectos"
        404 -> "No se encontró el registro en el servidor"
        409 -> "El registro ya existe"
        else -> "Error del servidor"
    }
}
