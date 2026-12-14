package com.petsalud.backendpetsalud.dto;

import com.petsalud.backendpetsalud.entity.Rol;
import io.swagger.v3.oas.annotations.media.Schema;

/** Respuesta del login: el token y los datos mínimos para que el cliente lo use. */
@Schema(description = "Token JWT y datos básicos de la cuenta autenticada.")
public record AuthResponse(String token, String tipo, long expiraEnMs, String email, Rol rol) {
}
