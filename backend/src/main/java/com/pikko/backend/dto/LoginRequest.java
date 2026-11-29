package com.pikko.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
    @NotBlank(message = "Introduce tu nombre de usuario")
    String nombreUsuario,
    @NotBlank(message = "Introduce tu contraseña")
    String password
) {
}
