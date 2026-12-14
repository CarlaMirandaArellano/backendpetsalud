package com.petsalud.backendpetsalud.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

@Schema(description = "Datos para registrar o actualizar una mascota.")
public record MascotaRequest(
        @NotBlank @Schema(example = "Luna") String nombre,
        @NotBlank @Schema(example = "Perro") String especie,
        @Schema(example = "Mestiza", nullable = true) String raza,
        @PastOrPresent @Schema(example = "2021-06-15") LocalDate fechaNacimiento,
        @Schema(example = "Hembra") String sexo
) {
}
