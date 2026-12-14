package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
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

import com.petsalud.backendpetsalud.hateoas.ExpedienteMedicoModelAssembler;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/expedientes")
@Tag(name = "Expedientes médicos", description = "Registro y consulta del historial clínico de las mascotas.")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
        @ApiResponse(responseCode = "401", ref = "#/components/responses/NoAutenticado"),
        @ApiResponse(responseCode = "403", ref = "#/components/responses/SinPermiso")
})
public class ExpedienteMedicoController {

    @Autowired
    private ExpedienteMedicoModelAssembler assembler;

    @Autowired
    private ExpedienteMedicoService expedienteMedicoService;

    @Autowired
    private ResourceAccessGuard accessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('VETERINARIO', 'GERENTE')")
    @Operation(summary = "Agregar registro médico", description = "Crea un registro clínico. VETERINARIO queda registrado como autor; GERENTE puede indicar el identificador.")
    @ApiResponse(responseCode = "201", description = "Registro médico creado.")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/SolicitudInvalida")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NoEncontrado")
    public ResponseEntity<EntityModel<ExpedienteMedico>> agregarRegistro(
            @Parameter(description = "Identificador de la mascota.", example = "1") @RequestParam Long mascotaId,
            @Parameter(description = "Identificador del veterinario (utilizado por GERENTE).", example = "2") @RequestParam Long veterinarioId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos del registro: fecha, descripción, diagnóstico y tratamiento.",
                    content = @Content(examples = @ExampleObject(value = "{\"fecha\":\"2026-12-10T10:30:00\",\"descripcion\":\"Control anual\",\"diagnostico\":\"Buen estado general\",\"tratamiento\":\"Vacunación anual\"}"))
            )
            @RequestBody ExpedienteMedico registro) {
        Long authorId = accessGuard.isVeterinario() ? accessGuard.currentUserId() : veterinarioId;
        registro.setId(null);
        registro.setMascota(null);
        registro.setVeterinario(null);
        ExpedienteMedico nuevoRegistro = expedienteMedicoService.agregarRegistro(mascotaId, authorId, registro);
        EntityModel<ExpedienteMedico> model = assembler.toModel(nuevoRegistro);
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('EMPLEADO', 'VETERINARIO', 'GERENTE')")
    @Operation(summary = "Listar todos los expedientes", description = "Devuelve todos los registros médicos con sus enlaces. Disponible para EMPLEADO, VETERINARIO y GERENTE.")
    @ApiResponse(responseCode = "200", description = "Listado de expedientes.")
    public ResponseEntity<CollectionModel<EntityModel<ExpedienteMedico>>> listarExpedientes() {
        return ResponseEntity.ok(assembler.toCollectionModel(expedienteMedicoService.listarRegistros())
                .add(linkTo(methodOn(ExpedienteMedicoController.class).listarExpedientes()).withSelfRel()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLEADO', 'VETERINARIO', 'GERENTE')")
    @Operation(summary = "Obtener registro médico", description = "Busca un registro clínico por identificador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registro encontrado."),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/NoEncontrado")
    })
    public ResponseEntity<EntityModel<ExpedienteMedico>> obtenerRegistroPorId(@Parameter(description = "Identificador del expediente.", example = "1") @PathVariable Long id) {
        return expedienteMedicoService.obtenerRegistroPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new RecursoNoEncontradoException("Expediente no encontrado"));
    }

    @GetMapping("/mascota/{mascotaId}")
    @PreAuthorize("hasAnyRole('EMPLEADO', 'VETERINARIO', 'GERENTE')")
    @Operation(summary = "Listar registros médicos de mascota", description = "Devuelve el historial clínico asociado a una mascota.")
    @ApiResponse(responseCode = "200", description = "Listado de registros médicos.")
    public ResponseEntity<CollectionModel<EntityModel<ExpedienteMedico>>> listarRegistrosPorMascota(@Parameter(description = "Identificador de la mascota.", example = "1") @PathVariable Long mascotaId) {
        List<ExpedienteMedico> registros = expedienteMedicoService.listarRegistrosPorMascota(mascotaId);
        return ResponseEntity.ok(assembler.toCollectionModel(registros)
                .add(linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascotaId)).withSelfRel()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('VETERINARIO', 'GERENTE')")
    @Operation(summary = "Eliminar registro médico", description = "Elimina un registro del historial clínico.")
    @ApiResponse(responseCode = "204", description = "Registro médico eliminado.")
    public ResponseEntity<Void> eliminarRegistro(@Parameter(description = "Identificador del expediente.", example = "1") @PathVariable Long id) {
        expedienteMedicoService.eliminarRegistro(id);
        return ResponseEntity.noContent().build();
    }
}
