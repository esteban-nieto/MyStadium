package com.MyStadium.Auth.domain.entity;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Usuario {
    private String id;
    private String correo;
    @ToString.Exclude
    private String contraseña;
    private String rol;
}
