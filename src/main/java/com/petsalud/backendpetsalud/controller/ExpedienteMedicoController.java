package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.security.ResourceAccessGuard;
import com.petsalud.backendpetsalud.service.ExpedienteMedicoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/expedientes")
@Tag(name = "Expedientes médicos", description = "Registro y consulta del historial clínico de las mascotas.")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
        @ApiResponse(responseCode = "400", description = "Datos inválidos o regla de negocio incumplida."),
        @ApiResponse(responseCode = "401", description = "Falta un token JWT válido."),
<<<<<<< Updated upstream
        @ApiResponse(responseCode = "403", description = "Solo EMPLEADO y GERENTE pueden acceder a expedientes.")
=======
        @ApiResponse(responseCode = "403", description = "El rol autenticado no tiene permiso para esta operación.")
>>>>>>> Stashed changes
})
public class ExpedienteMedicoController {

    @Autowired
    private ExpedienteMedicoService expedienteMedicoService;

    @Autowired
    private ResourceAccessGuard accessGuard;

    @PostMapping
<<<<<<< Updated upstream
    @PreAuthorize("hasAnyRole('EMPLEADO', 'GERENTE')")
    @Operation(summary = "Agregar registro médico", description = "Crea un registro clínico. EMPLEADO queda registrado como veterinario; GERENTE puede indicar el identificador.")
=======
    @PreAuthorize("hasAnyRole('VETERINARIO', 'GERENTE')")
    @Operation(summary = "Agregar registro médico", description = "Crea un registro clínico. VETERINARIO queda registrado como autor; GERENTE puede indicar el identificador.")
>>>>>>> Stashed changes
    @ApiResponse(responseCode = "200", description = "Registro médico creado.")
    public ResponseEntity<ExpedienteMedico> agregarRegistro(
            @Parameter(description = "Identificador de la mascota.", example = "1") @RequestParam Long mascotaId,
            @Parameter(description = "Identificador del veterinario (utilizado por GERENTE).", example = "2") @RequestParam Long veterinarioId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos del registro: fecha, descripción, diagnóstico y tratamiento.",
                    content = @Content(examples = @ExampleObject(value = "{\"fecha\":\"2026-12-10T10:30:00\",\"descripcion\":\"Control anual\",\"diagnostico\":\"Buen estado general\",\"tratamiento\":\"Vacunación anual\"}"))
            )
            @RequestBody ExpedienteMedico registro) {
        Long authorId = accessGuard.isEmpleado() ? accessGuard.currentUserId() : veterinarioId;
        registro.setId(null);
        registro.setMascota(null);
        registro.setVeterinario(null);
        ExpedienteMedico nuevoRegistro = expedienteMedicoService.agregarRegistro(mascotaId, authorId, registro);
        return ResponseEntity.ok(nuevoRegistro);
    }

    @GetMapping("/{id}")
<<<<<<< Updated upstream
    @PreAuthorize("hasAnyRole('EMPLEADO', 'GERENTE')")
=======
    @PreAuthorize("hasAnyRole('EMPLEADO', 'VETERINARIO', 'GERENTE')")
>>>>>>> Stashed changes
    @Operation(summary = "Obtener registro médico", description = "Busca un registro clínico por identificador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registro encontrado."),
            @ApiResponse(responseCode = "404", description = "No existe un registro con ese identificador.")
    })
    public ResponseEntity<ExpedienteMedico> obtenerRegistroPorId(@Parameter(description = "Identificador del expediente.", example = "1") @PathVariable Long id) {
        return expedienteMedicoService.obtenerRegistroPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/mascota/{mascotaId}")
<<<<<<< Updated upstream
    @PreAuthorize("hasAnyRole('EMPLEADO', 'GERENTE')")
=======
    @PreAuthorize("hasAnyRole('EMPLEADO', 'VETERINARIO', 'GERENTE')")
>>>>>>> Stashed changes
    @Operation(summary = "Listar registros médicos de mascota", description = "Devuelve el historial clínico asociado a una mascota.")
    @ApiResponse(responseCode = "200", description = "Listado de registros médicos.")
    public ResponseEntity<List<ExpedienteMedico>> listarRegistrosPorMascota(@Parameter(description = "Identificador de la mascota.", example = "1") @PathVariable Long mascotaId) {
        List<ExpedienteMedico> registros = expedienteMedicoService.listarRegistrosPorMascota(mascotaId);
        return ResponseEntity.ok(registros);
    }

    @DeleteMapping("/{id}")
<<<<<<< Updated upstream
    @PreAuthorize("hasAnyRole('EMPLEADO', 'GERENTE')")
=======
    @PreAuthorize("hasAnyRole('VETERINARIO', 'GERENTE')")
>>>>>>> Stashed changes
    @Operation(summary = "Eliminar registro médico", description = "Elimina un registro del historial clínico.")
    @ApiResponse(responseCode = "204", description = "Registro médico eliminado.")
    public ResponseEntity<Void> eliminarRegistro(@Parameter(description = "Identificador del expediente.", example = "1") @PathVariable Long id) {
        expedienteMedicoService.eliminarRegistro(id);
        return ResponseEntity.noContent().build();
    }
}
