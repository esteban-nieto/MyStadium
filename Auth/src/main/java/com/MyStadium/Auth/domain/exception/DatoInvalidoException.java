package com.MyStadium.Auth.domain.exception;

public class DatoInvalidoException extends IllegalArgumentException {
    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
