package com.petsalud.backendpetsalud.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Modelo de los errores JSON que devuelve el backend. Lo usa la documentación OpenAPI
 * (sección components) para describir las respuestas 400, 401 y 403.
 * Los 400 los genera GlobalExceptionHandler; los 401 y 403, SecurityErrorWriter (que agrega "ruta").
 */
@Schema(name = "ErrorResponse", description = "Cuerpo de las respuestas de error 400, 401, 403 y 404.")
public record ErrorResponse(
        @Schema(description = "Instante del error en UTC (ISO-8601).", example = "2026-12-08T00:24:41.113Z")
        String timestamp,

        @Schema(description = "Código de estado HTTP.", example = "400")
        int status,

        @Schema(description = "Nombre del estado HTTP.", example = "Bad Request")
        String error,

        @Schema(description = "Explicación del error para quien consume la API.",
                example = "El veterinario ya tiene una cita agendada en ese horario")
        String mensaje,

        @Schema(description = "Ruta solicitada. Solo aparece en los errores 401 y 403.",
                example = "/api/citas/1/estado", nullable = true)
        String ruta
) {
}
