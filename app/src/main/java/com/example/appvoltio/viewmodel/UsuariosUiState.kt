package com.example.appvoltio.viewmodel

import com.example.appvoltio.model.Usuario

data class EdicionUsuario(
    val id: Int,
    val usuario: String,
    val clave: String = "",
    val errorUsuario: String? = null,
    val errorClave: String? = null
)

data class UsuariosUiState(
    val usuarios: List<Usuario> = emptyList(),
    val error: String? = null,
    val edicion: EdicionUsuario? = null
)
