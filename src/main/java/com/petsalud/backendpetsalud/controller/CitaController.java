package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.ErrorResponse;
import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.security.ResourceAccessGuard;
import com.petsalud.backendpetsalud.service.CitaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/citas")
@Tag(name = "Citas", description = "Agendamiento, consulta y administración de citas veterinarias.")
@SecurityRequirement(name = "bearerAuth")
// Errores comunes a todas las operaciones: respuestas reutilizables definidas en OpenApiConfig (components.responses).
// El 400 se documenta en cada método donde ocurre: springdoc no garantiza qué gana si clase y método definen el mismo código.
@ApiResponses({
        @ApiResponse(responseCode = "401", ref = "#/components/responses/NoAutenticado"),
        @ApiResponse(responseCode = "403", ref = "#/components/responses/SinPermiso")
})
public class CitaController {

    @Autowired
    private CitaService citaService;

    @Autowired
    private ResourceAccessGuard accessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'VETERINARIO', 'GERENTE')")
    @Operation(summary = "Agendar cita", description = "Agenda una cita para una mascota. CLIENTE solo puede usar una mascota propia.")
    @ApiResponse(responseCode = "200", description = "Cita agendada correctamente.")
    @ApiResponse(responseCode = "400", description = "Datos inválidos: el veterinario no tiene rol VETERINARIO, la mascota no existe o el horario ya está ocupado.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(name = "Horario ocupado", value = "{\"timestamp\":\"2026-12-08T00:24:41.113Z\",\"status\":400,\"error\":\"Bad Request\",\"mensaje\":\"El veterinario ya tiene una cita agendada en ese horario\"}")))
    public ResponseEntity<Cita> agendarCita(
            @Parameter(description = "Identificador de la mascota.", example = "1") @RequestParam Long mascotaId,
            @Parameter(description = "Identificador del veterinario (usuario con rol VETERINARIO).", example = "2") @RequestParam Long veterinarioId,
            @Parameter(description = "Fecha y hora en formato ISO-8601 local.", example = "2026-12-10T10:30:00") @RequestParam String fechaHora,
            @Parameter(description = "Motivo de la consulta.", example = "Control anual") @RequestParam String motivo) {
        accessGuard.requireMascotaAccess(mascotaId);
        LocalDateTime fechaHoraParsed = LocalDateTime.parse(fechaHora);
        Cita nuevaCita = citaService.agendarCita(mascotaId, veterinarioId, fechaHoraParsed, motivo);
        return ResponseEntity.ok(nuevaCita);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'VETERINARIO', 'GERENTE')")
    @Operation(summary = "Obtener cita", description = "Busca una cita por identificador; el cliente solo puede consultar citas de sus mascotas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cita encontrada."),
            @ApiResponse(responseCode = "404", description = "No existe una cita con ese identificador (personal de la clínica; a un CLIENTE se le responde 403). Sin cuerpo.",
                    content = @Content)
    })
    public ResponseEntity<Cita> obtenerCitaPorId(@Parameter(description = "Identificador de la cita.", example = "1") @PathVariable Long id) {
        accessGuard.requireCitaAccess(id);
        return citaService.obtenerCitaPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('EMPLEADO', 'VETERINARIO', 'GERENTE')")
    @Operation(summary = "Actualizar estado de cita", description = "Actualiza el estado de la cita indicada. Disponible para EMPLEADO, VETERINARIO y GERENTE.")
    @ApiResponse(responseCode = "200", description = "Estado actualizado.")
    @ApiResponse(responseCode = "400", description = "No existe una cita con ese identificador.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(name = "Cita inexistente", value = "{\"timestamp\":\"2026-12-08T00:24:41.113Z\",\"status\":400,\"error\":\"Bad Request\",\"mensaje\":\"Cita no encontrada\"}")))
    public ResponseEntity<Cita> actualizarEstadoCita(
            @Parameter(description = "Identificador de la cita.", example = "1") @PathVariable Long id,
            @Parameter(description = "Nuevo estado de la cita.", example = "Completada") @RequestParam String estado) {
        Cita citaActualizada = citaService.actualizarEstadoCita(id, estado);
        return ResponseEntity.ok(citaActualizada);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'VETERINARIO', 'GERENTE')")
    @Operation(summary = "Eliminar cita",
            description = "Elimina definitivamente el registro de la cita, cualquiera sea su estado (no la marca como Cancelada). "
                    + "Para dejar constancia de una cancelación use PUT /api/citas/{id}/estado. "
                    + "CLIENTE solo puede eliminar citas de sus mascotas.")
    @ApiResponse(responseCode = "204", description = "Cita eliminada. También se responde 204 si el identificador no existe y el usuario es personal de la clínica.")
    public ResponseEntity<Void> cancelarCita(@Parameter(description = "Identificador de la cita.", example = "1") @PathVariable Long id) {
        accessGuard.requireCitaAccess(id);
        citaService.cancelarCita(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/mascota/{mascotaId}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'VETERINARIO', 'GERENTE')")
    @Operation(summary = "Listar citas de una mascota", description = "Devuelve las citas asociadas a la mascota; CLIENTE solo puede consultar sus mascotas.")
    @ApiResponse(responseCode = "200", description = "Listado de citas. Lista vacía si la mascota no tiene citas o no existe (personal de la clínica).")
    public ResponseEntity<List<Cita>> listarCitasPorMascota(@Parameter(description = "Identificador de la mascota.", example = "1") @PathVariable Long mascotaId) {
        accessGuard.requireMascotaAccess(mascotaId);
        List<Cita> citas = citaService.listarCitasPorMascota(mascotaId);
        return ResponseEntity.ok(citas);
    }

    @GetMapping("/veterinario/{veterinarioId}")
    @PreAuthorize("hasAnyRole('EMPLEADO', 'VETERINARIO', 'GERENTE')")
    @Operation(summary = "Listar citas de un veterinario", description = "Consulta la agenda del veterinario indicado. Disponible para EMPLEADO, VETERINARIO y GERENTE.")
    @ApiResponse(responseCode = "200", description = "Listado de citas.")
    public ResponseEntity<List<Cita>> listarCitasPorVeterinario(@Parameter(description = "Identificador del veterinario.", example = "2") @PathVariable Long veterinarioId) {
        List<Cita> citas = citaService.listarCitasPorVeterinario(veterinarioId);
        return ResponseEntity.ok(citas);
    }

    @GetMapping("/entre-fechas")
    @PreAuthorize("hasAnyRole('EMPLEADO', 'VETERINARIO', 'GERENTE')")
    @Operation(summary = "Buscar citas por rango de fechas", description = "Devuelve las citas cuya fecha se encuentra entre inicio y fin.")
    @ApiResponse(responseCode = "200", description = "Listado de citas del rango.")
    public ResponseEntity<List<Cita>> listarCitasEntreFechas(
            @Parameter(description = "Inicio del rango en formato ISO-8601 local.", example = "2026-12-01T00:00:00") @RequestParam String inicio,
            @Parameter(description = "Fin del rango en formato ISO-8601 local.", example = "2026-12-31T23:59:59") @RequestParam String fin) {
        LocalDateTime inicioParsed = LocalDateTime.parse(inicio);
        LocalDateTime finParsed = LocalDateTime.parse(fin);
        List<Cita> citas = citaService.listarCitasEntreFechas(inicioParsed, finParsed);
        return ResponseEntity.ok(citas);
    }
}
