package com.petsalud.backendpetsalud.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos para registrar una cuenta con rol CLIENTE.")
public record UsuarioRegistroRequest(
        @Schema(description = "Correo electrónico único.", example = "ana@petsalud.cl")
        String email,
        @Schema(description = "Contraseña de al menos 8 caracteres.", format = "password", example = "Clave1234")
        String password,
        @Schema(description = "Nombre del cliente.", example = "Ana")
        String nombre,
        @Schema(description = "Apellido del cliente.", example = "Pérez")
        String apellido,
        @Schema(description = "Teléfono de contacto.", example = "912345678")
        String telefono,
        @Schema(description = "Dirección del cliente.", example = "Calle 123")
        String direccion
) {
}
