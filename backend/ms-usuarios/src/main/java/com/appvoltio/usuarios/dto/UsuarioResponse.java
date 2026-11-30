package com.appvoltio.usuarios.dto;

import com.appvoltio.usuarios.model.Usuario;

public record UsuarioResponse(
        Long id,
        String usuario,
        boolean esAdmin
) {

    public static UsuarioResponse desde(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getUsuario(), usuario.isEsAdmin());
    }
}
