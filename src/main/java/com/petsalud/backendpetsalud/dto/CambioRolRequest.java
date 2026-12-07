package com.petsalud.backendpetsalud.dto;

import com.petsalud.backendpetsalud.entity.Rol;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Rol que se asignará a la cuenta.")
public record CambioRolRequest(Rol rol) {
}
