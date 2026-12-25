package com.MyStadium.Auth.domain.usecase;

import com.MyStadium.Auth.domain.entity.Usuario;
import com.MyStadium.Auth.domain.exception.DatoInvalidoException;
import com.MyStadium.Auth.domain.gateway.UsuarioGateway;
import com.MyStadium.Auth.domain.gateway.EncriptadorGateway;
import com.MyStadium.Auth.domain.gateway.TokenGateway;
import lombok.RequiredArgsConstructor;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Pattern;

@RequiredArgsConstructor
public class UsuarioUseCase {
    // Se compara contra este hash cuando el correo no existe, así el tiempo de respuesta no lo delata
    private static final String HASH_SENUELO = "$2a$10$yRotOK.lT7UV9fwl/GX8VuP1.IDJBIzQqUD1hq1ak0Wqj5q6eQbca";
    private static final Pattern FORMATO_CORREO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final int LARGO_MAXIMO_CORREO = 254;
    private static final int LARGO_MINIMO_CONTRASENA = 8;
    // BCrypt ignora todo lo que pase de 72 bytes
    private static final int BYTES_MAXIMOS_CONTRASENA = 72;

    private final UsuarioGateway usuarioGateway;
    private final EncriptadorGateway encriptadorGateway;
    private final TokenGateway tokenGateway;

    public Usuario guardarUsuario(Usuario usuario) {
        if (usuario.getCorreo() == null || usuario.getContraseña() == null)
            throw new DatoInvalidoException("El correo y la contraseña son obligatorios");
        String correo = normalizarCorreo(usuario.getCorreo());
        if (correo.length() > LARGO_MAXIMO_CORREO || !FORMATO_CORREO.matcher(correo).matches())
            throw new DatoInvalidoException("Correo inválido");
        String contraseña = usuario.getContraseña();
        if (contraseña.length() < LARGO_MINIMO_CONTRASENA)
            throw new DatoInvalidoException("La contraseña debe tener al menos " + LARGO_MINIMO_CONTRASENA + " caracteres");
        if (contraseña.getBytes(StandardCharsets.UTF_8).length > BYTES_MAXIMOS_CONTRASENA)
            throw new DatoInvalidoException("La contraseña es demasiado larga");

        usuario.setCorreo(correo);
        usuario.setContraseña(encriptadorGateway.encriptar(contraseña));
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
        if (correo == null || contraseña == null) throw new DatoInvalidoException("Email y contraseña son obligatorios");
        String correoNormalizado = normalizarCorreo(correo);
        if (!correoNormalizado.contains("@")) throw new DatoInvalidoException("Correo inválido");
        Usuario usuario = usuarioGateway.buscarPorCorreo(correoNormalizado);
        boolean existe = usuario != null && usuario.getId() != null;
        boolean coinciden = encriptadorGateway.coinciden(contraseña, existe ? usuario.getContraseña() : HASH_SENUELO);
        if (!existe || !coinciden) throw new DatoInvalidoException("Correo o contraseña incorrectos");
        return tokenGateway.generar(usuario);
    }

    private static String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }
}
