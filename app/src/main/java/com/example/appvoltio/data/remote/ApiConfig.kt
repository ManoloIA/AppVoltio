package com.example.appvoltio.data.remote

object ApiConfig {
    // 10.0.2.2 es la dirección del computador vista desde el emulador de Android.
    // Para un celular físico, reemplazar por la IP del computador en la red local.
    const val HOST = "10.0.2.2"

    const val URL_EQUIPOS = "http://$HOST:8081/"
    const val URL_USUARIOS = "http://$HOST:8082/"
    const val URL_CLIMA = "https://api.open-meteo.com/"
}
