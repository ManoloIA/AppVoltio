package com.example.appvoltio

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

/** Crea una HttpException como la que lanzaría Retrofit ante un error del servidor. */
fun errorHttp(codigo: Int, cuerpo: String = ""): HttpException {
    val body = cuerpo.toResponseBody("application/json".toMediaType())
    return HttpException(Response.error<Any>(codigo, body))
}
