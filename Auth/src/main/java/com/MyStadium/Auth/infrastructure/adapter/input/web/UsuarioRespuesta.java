package com.MyStadium.Auth.infrastructure.adapter.input.web;

import com.MyStadium.Auth.domain.entity.Usuario;

public record UsuarioRespuesta(String id, String correo, String rol) {
    public static UsuarioRespuesta desde(Usuario usuario) {
        return new UsuarioRespuesta(usuario.getId(), usuario.getCorreo(), usuario.getRol());
    }
}
