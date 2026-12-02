package com.example.appvoltio.data.remote

import com.google.gson.annotations.SerializedName

data class EquipoDto(
    val id: Int? = null,
    val codigo: String? = null,
    val tipo: String? = null,
    val ubicacion: String? = null,
    val fotoUri: String? = null,
    val latitud: Double? = null,
    val longitud: Double? = null
)

data class PruebaDto(
    val id: Int? = null,
    val equipoId: Int? = null,
    val fecha: String? = null,
    val hora: String? = null,
    val valorMedicion: Double? = null,
    val unidad: String? = null,
    val observaciones: String? = null
)

data class UsuarioDto(
    val id: Int? = null,
    val usuario: String? = null,
    val esAdmin: Boolean? = null
)

data class LoginRequest(
    val usuario: String,
    val clave: String
)

data class UsuarioRequest(
    val usuario: String,
    val clave: String
)

data class ActualizarUsuarioRequest(
    val usuario: String,
    val clave: String?
)

data class ErrorDto(
    val mensaje: String? = null
)

data class ClimaRespuesta(
    val current: ClimaActualDto? = null
)

data class ClimaActualDto(
    @field:SerializedName("temperature_2m") val temperatura: Double? = null,
    @field:SerializedName("relative_humidity_2m") val humedad: Double? = null
)
