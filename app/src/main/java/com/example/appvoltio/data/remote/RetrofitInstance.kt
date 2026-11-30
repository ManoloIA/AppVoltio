package com.example.appvoltio.data.remote

import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {

    private val cliente: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    private fun crear(urlBase: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(urlBase)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val equiposApi: EquiposApi by lazy { crear(ApiConfig.URL_EQUIPOS).create(EquiposApi::class.java) }

    val usuariosApi: UsuariosApi by lazy { crear(ApiConfig.URL_USUARIOS).create(UsuariosApi::class.java) }

    val climaApi: ClimaApi by lazy { crear(ApiConfig.URL_CLIMA).create(ClimaApi::class.java) }
}
