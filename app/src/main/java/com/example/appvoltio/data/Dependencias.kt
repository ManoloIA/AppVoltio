package com.example.appvoltio.data

import android.app.Application
import com.example.appvoltio.data.remote.RetrofitInstance
import com.example.appvoltio.repository.ClimaRepository
import com.example.appvoltio.repository.EquipoRepository
import com.example.appvoltio.repository.PruebaRepository
import com.example.appvoltio.repository.UsuarioRepository

/** Punto único donde se arman los repositorios con su base de datos local y su API remota. */
object Dependencias {

    fun equipoRepository(app: Application) =
        EquipoRepository(AppDatabase.obtener(app).equipoDao(), RetrofitInstance.equiposApi)

    fun pruebaRepository(app: Application) =
        PruebaRepository(AppDatabase.obtener(app).pruebaDao(), RetrofitInstance.equiposApi)

    fun usuarioRepository() = UsuarioRepository(RetrofitInstance.usuariosApi)

    fun climaRepository() = ClimaRepository(RetrofitInstance.climaApi)
}
