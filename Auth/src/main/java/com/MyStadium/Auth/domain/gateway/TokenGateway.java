package com.MyStadium.Auth.domain.gateway;

import com.MyStadium.Auth.domain.entity.Usuario;

public interface TokenGateway {
    String generar(Usuario usuario);
}
