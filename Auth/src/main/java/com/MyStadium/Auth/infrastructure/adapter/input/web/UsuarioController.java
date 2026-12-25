package com.MyStadium.Auth.infrastructure.adapter.input.web;

import com.MyStadium.Auth.domain.entity.Usuario;
import com.MyStadium.Auth.domain.exception.DatoInvalidoException;
import com.MyStadium.Auth.domain.usecase.UsuarioUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UsuarioController {
    private final UsuarioUseCase usuarioUseCase;

    @PostMapping("/registrar")
    public ResponseEntity<?> registrar(@RequestBody java.util.Map<String, String> body) {
        try {
            Usuario usuario = Usuario.builder()
                    .correo(body.get("correo"))
                    .contraseña(body.get("contraseña"))
                    .rol("USER")
                    .build();
            return ResponseEntity.ok(UsuarioRespuesta.desde(usuarioUseCase.guardarUsuario(usuario)));
        }
        catch (DatoInvalidoException e) { return ResponseEntity.badRequest().body(e.getMessage()); }
        catch (DataIntegrityViolationException e) { return ResponseEntity.badRequest().body("El usuario ya existe"); }
        catch (Exception e) {
            log.error("Fallo inesperado al registrar un usuario", e);
            return ResponseEntity.internalServerError().body("No se pudo registrar el usuario");
        }
    }

    @PostMapping("/iniciar-sesion")
    public ResponseEntity<?> iniciarSesion(@RequestBody java.util.Map<String, String> body) {
        try {
            String correo = body.get("correo");
            String contraseña = body.get("contraseña");
            String token = usuarioUseCase.iniciarSesion(correo, contraseña);
            return ResponseEntity.ok(java.util.Map.of("token", token, "tipo", "Bearer"));
        } catch (DatoInvalidoException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        } catch (Exception e) {
            log.error("Fallo inesperado al iniciar sesión", e);
            return ResponseEntity.internalServerError().body("Error interno del servidor");
        }
    }
}
