package com.petsalud.backendpetsalud.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Credenciales para iniciar sesión.")
public record LoginRequest(
        @Schema(description = "Correo electrónico de la cuenta.", example = "ana@petsalud.cl")
        String email,
        @Schema(description = "Contraseña de la cuenta.", format = "password", example = "Clave1234")
        String password
) {
}
