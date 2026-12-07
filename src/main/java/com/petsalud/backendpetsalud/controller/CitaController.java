package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.security.ResourceAccessGuard;
import com.petsalud.backendpetsalud.service.CitaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
@ApiResponses({
        @ApiResponse(responseCode = "400", description = "Parámetros inválidos o reglas de negocio incumplidas."),
        @ApiResponse(responseCode = "401", description = "Falta un token JWT válido."),
        @ApiResponse(responseCode = "403", description = "El rol o el usuario no tiene acceso a este recurso.")
})
public class CitaController {

    @Autowired
    private CitaService citaService;

    @Autowired
    private ResourceAccessGuard accessGuard;

    @PostMapping
<<<<<<< Updated upstream
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'GERENTE')")
    @Operation(summary = "Agendar cita", description = "Agenda una cita para una mascota. CLIENTE solo puede usar una mascota propia.")
    @ApiResponse(responseCode = "200", description = "Cita agendada correctamente.")
    @ApiResponse (responseCode = "400", description = "Datos inválidos o conflicto de horarios.")
    public ResponseEntity<Cita> agendarCita(
            @Parameter(description = "Identificador de la mascota.", example = "1") @RequestParam Long mascotaId,
            @Parameter(description = "Identificador del veterinario (usuario con rol EMPLEADO).", example = "2") @RequestParam Long veterinarioId,
            @Parameter(description = "Fecha y hora en formato local.", example = "2026-12-10T10:30:00") @RequestParam String fechaHora,
=======
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'VETERINARIO', 'GERENTE')")
    @Operation(summary = "Agendar cita", description = "Agenda una cita para una mascota. CLIENTE solo puede usar una mascota propia.")
    @ApiResponse(responseCode = "200", description = "Cita agendada correctamente.")
    public ResponseEntity<Cita> agendarCita(
            @Parameter(description = "Identificador de la mascota.", example = "1") @RequestParam Long mascotaId,
            @Parameter(description = "Identificador del veterinario (usuario con rol VETERINARIO).", example = "2") @RequestParam Long veterinarioId,
            @Parameter(description = "Fecha y hora en formato ISO-8601 local.", example = "2026-12-10T10:30:00") @RequestParam String fechaHora,
>>>>>>> Stashed changes
            @Parameter(description = "Motivo de la consulta.", example = "Control anual") @RequestParam String motivo) {
        accessGuard.requireMascotaAccess(mascotaId);
        LocalDateTime fechaHoraParsed = LocalDateTime.parse(fechaHora);
        Cita nuevaCita = citaService.agendarCita(mascotaId, veterinarioId, fechaHoraParsed, motivo);
        return ResponseEntity.ok(nuevaCita);
    }

    @GetMapping("/{id}")
<<<<<<< Updated upstream
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'GERENTE')")
=======
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'VETERINARIO', 'GERENTE')")
>>>>>>> Stashed changes
    @Operation(summary = "Obtener cita", description = "Busca una cita por identificador; el cliente solo puede consultar citas de sus mascotas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cita encontrada."),
            @ApiResponse(responseCode = "404", description = "No existe una cita con ese identificador.")
    })
    public ResponseEntity<Cita> obtenerCitaPorId(@Parameter(description = "Identificador de la cita.", example = "1") @PathVariable Long id) {
        accessGuard.requireCitaAccess(id);
        return citaService.obtenerCitaPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/estado")
<<<<<<< Updated upstream
    @PreAuthorize("hasAnyRole('EMPLEADO', 'GERENTE')")
    @Operation(summary = "Actualizar estado de cita", description = "Permite a EMPLEADO o GERENTE cambiar el estado de una cita.")
    @ApiResponse(responseCode = "200", description = "Estado actualizado.")
    @ApiResponse (responseCode = "403", description = "El usuario no tiene permiso para actualizar esta cita.")
=======
    @PreAuthorize("hasAnyRole('EMPLEADO', 'VETERINARIO', 'GERENTE')")
    @Operation(summary = "Actualizar estado de cita", description = "Actualiza el estado de la cita indicada. Disponible para EMPLEADO, VETERINARIO y GERENTE.")
    @ApiResponse(responseCode = "200", description = "Estado actualizado.")
>>>>>>> Stashed changes
    public ResponseEntity<Cita> actualizarEstadoCita(
            @Parameter(description = "Identificador de la cita.", example = "1") @PathVariable Long id,
            @Parameter(description = "Nuevo estado de la cita.", example = "Completada") @RequestParam String estado) {
        Cita citaActualizada = citaService.actualizarEstadoCita(id, estado);
        return ResponseEntity.ok(citaActualizada);
    }

    @DeleteMapping("/{id}")
<<<<<<< Updated upstream
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'GERENTE')")
    @Operation(summary = "Cancelar cita", description = "Cancela una cita; CLIENTE solo puede cancelar citas de sus mascotas.")
    @ApiResponse(responseCode = "204", description = "Cita cancelada.")
    @ApiResponse (responseCode = "404", description = "No existe una cita con ese identificador.")
=======
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'VETERINARIO', 'GERENTE')")
    @Operation(summary = "Cancelar cita", description = "Cancela una cita; CLIENTE solo puede cancelar citas de sus mascotas.")
    @ApiResponse(responseCode = "204", description = "Cita cancelada.")
>>>>>>> Stashed changes
    public ResponseEntity<Void> cancelarCita(@Parameter(description = "Identificador de la cita.", example = "1") @PathVariable Long id) {
        accessGuard.requireCitaAccess(id);
        citaService.cancelarCita(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/mascota/{mascotaId}")
<<<<<<< Updated upstream
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'GERENTE')")
    @Operation(summary = "Listar citas de una mascota", description = "Devuelve las citas asociadas a la mascota.")
    @ApiResponse(responseCode = "200", description = "Listado de citas.")
    @ApiResponse (responseCode = "404", description = "No existe una mascota con ese identificador.")
=======
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'VETERINARIO', 'GERENTE')")
    @Operation(summary = "Listar citas de una mascota", description = "Devuelve las citas asociadas a la mascota.")
    @ApiResponse(responseCode = "200", description = "Listado de citas.")
>>>>>>> Stashed changes
    public ResponseEntity<List<Cita>> listarCitasPorMascota(@Parameter(description = "Identificador de la mascota.", example = "1") @PathVariable Long mascotaId) {
        accessGuard.requireMascotaAccess(mascotaId);
        List<Cita> citas = citaService.listarCitasPorMascota(mascotaId);
        return ResponseEntity.ok(citas);
    }

    @GetMapping("/veterinario/{veterinarioId}")
<<<<<<< Updated upstream
    @PreAuthorize("hasAnyRole('EMPLEADO', 'GERENTE')")
    @Operation(summary = "Listar citas de un veterinario", description = "Solo EMPLEADO y GERENTE pueden consultar esta agenda.")
    @ApiResponse(responseCode = "200", description = "Listado de citas.")
    @ApiResponse (responseCode = "404", description = "No existe un veterinario con ese identificador.")
    @ApiResponse (responseCode = "403", description = "El usuario no tiene permiso para consultar la agenda de este veterinario.")
=======
    @PreAuthorize("hasAnyRole('EMPLEADO', 'VETERINARIO', 'GERENTE')")
    @Operation(summary = "Listar citas de un veterinario", description = "Consulta la agenda del veterinario indicado. Disponible para EMPLEADO, VETERINARIO y GERENTE.")
    @ApiResponse(responseCode = "200", description = "Listado de citas.")
>>>>>>> Stashed changes
    public ResponseEntity<List<Cita>> listarCitasPorVeterinario(@Parameter(description = "Identificador del veterinario.", example = "2") @PathVariable Long veterinarioId) {
        List<Cita> citas = citaService.listarCitasPorVeterinario(veterinarioId);
        return ResponseEntity.ok(citas);
    }

    @GetMapping("/entre-fechas")
<<<<<<< Updated upstream
    @PreAuthorize("hasAnyRole('EMPLEADO', 'GERENTE')")
    @Operation(summary = "Buscar citas por rango de fechas", description = "Devuelve las citas cuya fecha se encuentra entre inicio y fin.")
    @ApiResponse(responseCode = "200", description = "Listado de citas del rango.")
    @ApiResponse (responseCode = "400", description = "Formato de fecha inválido.")
    @ApiResponse (responseCode = "403", description = "El usuario no tiene permiso para consultar citas.")
    public ResponseEntity<List<Cita>> listarCitasEntreFechas(
            @Parameter(description = "Inicio del rango en formato local.", example = "2026-12-01T00:00:00") @RequestParam String inicio,
            @Parameter(description = "Fin del rango en formato local.", example = "2026-12-31T23:59:59") @RequestParam String fin) {
=======
    @PreAuthorize("hasAnyRole('EMPLEADO', 'VETERINARIO', 'GERENTE')")
    @Operation(summary = "Buscar citas por rango de fechas", description = "Devuelve las citas cuya fecha se encuentra entre inicio y fin.")
    @ApiResponse(responseCode = "200", description = "Listado de citas del rango.")
    public ResponseEntity<List<Cita>> listarCitasEntreFechas(
            @Parameter(description = "Inicio del rango en formato ISO-8601 local.", example = "2026-12-01T00:00:00") @RequestParam String inicio,
            @Parameter(description = "Fin del rango en formato ISO-8601 local.", example = "2026-12-31T23:59:59") @RequestParam String fin) {
>>>>>>> Stashed changes
        LocalDateTime inicioParsed = LocalDateTime.parse(inicio);
        LocalDateTime finParsed = LocalDateTime.parse(fin);
        List<Cita> citas = citaService.listarCitasEntreFechas(inicioParsed, finParsed);
        return ResponseEntity.ok(citas);
    }
}
