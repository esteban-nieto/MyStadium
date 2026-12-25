package com.MyStadium.Auth.infrastructure.adapter.input.web;

import com.MyStadium.Auth.domain.entity.Usuario;
import com.MyStadium.Auth.domain.exception.DatoInvalidoException;
import com.MyStadium.Auth.domain.usecase.UsuarioUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UsuarioController.class)
class UsuarioControllerTest {
    @Autowired private MockMvc mockMvc;
    @MockitoBean private UsuarioUseCase usuarioUseCase;

    @Test
    void registrar_Exito() throws Exception {
        Usuario usuario = Usuario.builder().id("1").correo("test@test.com").contraseña("$2a$10$hash").rol("USER").build();
        when(usuarioUseCase.guardarUsuario(any(Usuario.class))).thenReturn(usuario);
        mockMvc.perform(post("/api/auth/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"test@test.com\",\"contraseña\":\"1234\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value("test@test.com"))
                .andExpect(jsonPath("$.contraseña").doesNotExist());
    }

    @Test
    void registrar_Falla() throws Exception {
        when(usuarioUseCase.guardarUsuario(any(Usuario.class)))
                .thenThrow(new DatoInvalidoException("El correo y la contraseña son obligatorios"));
        mockMvc.perform(post("/api/auth/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"test@test.com\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("obligatorios")));
    }

    @Test
    void registrar_FallaDataIntegrityViolation() throws Exception {
        when(usuarioUseCase.guardarUsuario(any(Usuario.class)))
                .thenThrow(new DataIntegrityViolationException(""));
        mockMvc.perform(post("/api/auth/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"test@test.com\",\"contraseña\":\"1234\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("El usuario ya existe"));
    }

    @Test
    void iniciarSesion_Exito() throws Exception {
        when(usuarioUseCase.iniciarSesion("test@test.com", "1234")).thenReturn("token-firmado");
        mockMvc.perform(post("/api/auth/iniciar-sesion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"test@test.com\",\"contraseña\":\"1234\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token-firmado"))
                .andExpect(jsonPath("$.tipo").value("Bearer"));
    }

    @Test
    void iniciarSesion_Falla() throws Exception {
        when(usuarioUseCase.iniciarSesion("test@test.com", "wrong"))
                .thenThrow(new DatoInvalidoException("Correo o contraseña incorrectos"));
        mockMvc.perform(post("/api/auth/iniciar-sesion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"test@test.com\",\"contraseña\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registrar_IgnoraElRolEnviado() throws Exception {
        when(usuarioUseCase.guardarUsuario(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));
        mockMvc.perform(post("/api/auth/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"test@test.com\",\"contraseña\":\"1234\",\"rol\":\"ADMIN\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("USER"));
    }

    @Test
    void registrar_ErrorInternoNoExponeDetalles() throws Exception {
        when(usuarioUseCase.guardarUsuario(any(Usuario.class)))
                .thenThrow(new IllegalStateException("Connection refused: auth-db:5432"));
        mockMvc.perform(post("/api/auth/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"test@test.com\",\"contraseña\":\"clave-segura\"}"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("No se pudo registrar el usuario"));
    }

    @Test
    void iniciarSesion_ErrorInternoNoEsCredencialInvalida() throws Exception {
        when(usuarioUseCase.iniciarSesion("test@test.com", "1234"))
                .thenThrow(new IllegalArgumentException("Encoded password does not look like BCrypt"));
        mockMvc.perform(post("/api/auth/iniciar-sesion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"test@test.com\",\"contraseña\":\"1234\"}"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("Error interno del servidor"));
    }

    @Test
    void iniciarSesion_SinCuerpo() throws Exception {
        mockMvc.perform(post("/api/auth/iniciar-sesion").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }
}
