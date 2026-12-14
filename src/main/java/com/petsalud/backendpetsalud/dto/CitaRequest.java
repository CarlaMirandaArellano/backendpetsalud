package com.petsalud.backendpetsalud.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Schema(description = "Datos para agendar una cita.")
public record CitaRequest(
        @NotNull @Schema(example = "1") Long mascotaId,
        @NotNull @Schema(example = "2") Long veterinarioId,
        @NotNull @Schema(example = "2026-12-15T10:30:00") LocalDateTime fechaHora,
        @NotBlank @Schema(example = "Control anual") String motivo
) {
}
