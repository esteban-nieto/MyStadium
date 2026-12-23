package com.MyStadium.Auth.domain.usecase;

import com.MyStadium.Auth.domain.entity.Usuario;
import com.MyStadium.Auth.domain.gateway.UsuarioGateway;
import com.MyStadium.Auth.domain.gateway.EncriptadorGateway;
import com.MyStadium.Auth.domain.gateway.TokenGateway;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UsuarioUseCase {
    // Se compara contra este hash cuando el correo no existe, así el tiempo de respuesta no lo delata
    private static final String HASH_SENUELO = "$2a$10$yRotOK.lT7UV9fwl/GX8VuP1.IDJBIzQqUD1hq1ak0Wqj5q6eQbca";
    private final UsuarioGateway usuarioGateway;
    private final EncriptadorGateway encriptadorGateway;
    private final TokenGateway tokenGateway;

    public Usuario guardarUsuario(Usuario usuario) {
        if (usuario.getCorreo() == null || usuario.getContraseña() == null)
            throw new NullPointerException("El correo y la contraseña son obligatorios");
        String contraseñaEncriptada = encriptadorGateway.encriptar(usuario.getContraseña());
        usuario.setContraseña(contraseñaEncriptada);
        return usuarioGateway.guardarUsuario(usuario);
    }

    public Usuario buscarUsuarioPorId(String id) {
        try { return usuarioGateway.buscarUsuarioPorId(id); }
        catch (Exception e) { return null; }
    }

    public boolean eliminarUsuarioPorId(String id) {
        try { usuarioGateway.eliminarUsuarioPorId(id); return true; }
        catch (Exception e) { return false; }
    }

    public String iniciarSesion(String correo, String contraseña) {
        if (correo == null || contraseña == null) throw new IllegalArgumentException("Email y contraseña son obligatorios");
        if (!correo.contains("@")) throw new IllegalArgumentException("Correo inválido");
        Usuario usuario = usuarioGateway.buscarPorCorreo(correo);
        boolean existe = usuario != null && usuario.getId() != null;
        boolean coinciden = encriptadorGateway.coinciden(contraseña, existe ? usuario.getContraseña() : HASH_SENUELO);
        if (!existe || !coinciden) throw new IllegalArgumentException("Correo o contraseña incorrectos");
        return tokenGateway.generar(usuario);
    }
}
