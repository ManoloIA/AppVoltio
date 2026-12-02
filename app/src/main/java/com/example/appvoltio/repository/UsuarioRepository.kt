package com.example.appvoltio.repository

import com.example.appvoltio.data.remote.ActualizarUsuarioRequest
import com.example.appvoltio.data.remote.LoginRequest
import com.example.appvoltio.data.remote.UsuarioRequest
import com.example.appvoltio.data.remote.UsuariosApi
import com.example.appvoltio.data.remote.aModelo
import com.example.appvoltio.model.Usuario

class UsuarioRepository(private val api: UsuariosApi) {

    suspend fun login(usuario: String, clave: String): Resultado<Usuario> = llamadaSegura {
        api.login(LoginRequest(usuario, clave)).aModelo()
    }

    suspend fun listar(): Resultado<List<Usuario>> = llamadaSegura {
        api.listar().map { it.aModelo() }
    }

    suspend fun crear(usuario: String, clave: String): Resultado<Usuario> = llamadaSegura {
        api.crear(UsuarioRequest(usuario, clave)).aModelo()
    }

    suspend fun actualizar(id: Int, usuario: String, clave: String?): Resultado<Usuario> = llamadaSegura {
        api.actualizar(id, ActualizarUsuarioRequest(usuario, clave)).aModelo()
    }

    suspend fun eliminar(id: Int): Resultado<Unit> = llamadaSegura {
        api.eliminar(id)
    }
}
