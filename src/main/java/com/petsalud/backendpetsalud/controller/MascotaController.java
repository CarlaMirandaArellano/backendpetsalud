package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
import com.petsalud.backendpetsalud.dto.MascotaRequest;
import jakarta.validation.Valid;
import com.petsalud.backendpetsalud.dto.ErrorResponse;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.security.ResourceAccessGuard;
import com.petsalud.backendpetsalud.service.MascotaService;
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
import java.util.List;

import com.petsalud.backendpetsalud.hateoas.MascotaModelAssembler;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/mascotas")
@Tag(name = "Mascotas", description = "Gestión de mascotas y consulta de sus perfiles.")
@SecurityRequirement(name = "bearerAuth")
// Errores comunes a todas las operaciones: respuestas reutilizables definidas en OpenApiConfig (components.responses).
// El 400 se documenta en cada método donde ocurre
@ApiResponses({
        @ApiResponse(responseCode = "401", ref = "#/components/responses/NoAutenticado"),
        @ApiResponse(responseCode = "403", ref = "#/components/responses/SinPermiso")
})
public class MascotaController {

    @Autowired
    private MascotaModelAssembler assembler;

    @Autowired
    private MascotaService mascotaService;

    @Autowired
    private ResourceAccessGuard accessGuard;

    @PostMapping("/propietario/{propietarioId}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'VETERINARIO', 'GERENTE')")
    @Operation(summary = "Registrar mascota", description = "Crea una mascota asociada al propietario indicado. Para CLIENTE, se usa automáticamente su propio identificador.")
    @ApiResponse(responseCode = "201", description = "Mascota creada.")
    @ApiResponse(responseCode = "400", description = "Falta el nombre o la especie, o el propietario no tiene rol CLIENTE.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(name = "Sin nombre o especie", value = "{\"timestamp\":\"2026-12-08T00:24:41.113Z\",\"status\":400,\"error\":\"Bad Request\",\"mensaje\":\"La mascota debe tener nombre y especie\"}")))
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NoEncontrado")
    public ResponseEntity<EntityModel<Mascota>> registrarMascota(
            @Parameter(description = "Identificador del propietario.", example = "1") @PathVariable Long propietarioId,
            @Valid @RequestBody MascotaRequest datos) {
        Long ownerId = accessGuard.isCliente() ? accessGuard.currentUserId() : propietarioId;
        Mascota mascota = aMascota(datos);
        Mascota nuevaMascota = mascotaService.registrarMascota(mascota, ownerId);
        EntityModel<Mascota> model = assembler.toModel(nuevaMascota);
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'VETERINARIO', 'GERENTE')")
    @Operation(summary = "Obtener mascota", description = "Busca una mascota por identificador, respetando el acceso de su propietario.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mascota encontrada."),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/NoEncontrado")
    })
    public ResponseEntity<EntityModel<Mascota>> obtenerMascotaPorId(@Parameter(description = "Identificador de la mascota.", example = "1") @PathVariable Long id) {
        accessGuard.requireMascotaAccess(id);
        return mascotaService.obtenerMascotaPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new RecursoNoEncontradoException("Mascota no encontrada"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'VETERINARIO', 'GERENTE')")
    @Operation(summary = "Actualizar mascota", description = "Actualiza los datos de una mascota accesible para el usuario autenticado.")
    @ApiResponse(responseCode = "200", description = "Mascota actualizada.")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NoEncontrado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o regla de negocio incumplida.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<EntityModel<Mascota>> actualizarMascota(
            @Parameter(description = "Identificador de la mascota.", example = "1") @PathVariable Long id,
            @Valid @RequestBody MascotaRequest datos) {
        accessGuard.requireMascotaAccess(id);
        Mascota mascotaActualizada = mascotaService.actualizarMascota(id, aMascota(datos));
        return ResponseEntity.ok(assembler.toModel(mascotaActualizada));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'VETERINARIO', 'GERENTE')")
    @Operation(summary = "Eliminar mascota", description = "Elimina una mascota accesible para el usuario autenticado.")
    @ApiResponse(responseCode = "204", description = "Mascota eliminada. También se responde 204 si el identificador no existe y el usuario es personal de la clínica.")
    public ResponseEntity<Void> eliminarMascota(@Parameter(description = "Identificador de la mascota.", example = "1") @PathVariable Long id) {
        accessGuard.requireMascotaAccess(id);
        mascotaService.eliminarMascota(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/propietario/{propietarioId}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'VETERINARIO', 'GERENTE')")
    @Operation(summary = "Listar mascotas por propietario", description = "CLIENTE recibe únicamente sus propias mascotas; personal veterinario, EMPLEADO y GERENTE pueden consultar el identificador indicado.")
    @ApiResponse(responseCode = "200", description = "Listado de mascotas.")
    public ResponseEntity<CollectionModel<EntityModel<Mascota>>> listarMascotasPorPropietario(@Parameter(description = "Identificador del propietario.", example = "1") @PathVariable Long propietarioId) {
        Long ownerId = accessGuard.isCliente() ? accessGuard.currentUserId() : propietarioId;
        List<Mascota> mascotas = mascotaService.listarMascotasPorPropietario(ownerId);
        return ResponseEntity.ok(assembler.toCollectionModel(mascotas)
                .add(linkTo(methodOn(MascotaController.class).listarMascotasPorPropietario(propietarioId)).withSelfRel()));
    }

    /** Solo se copian los campos permitidos: id, propietario y listas no se pueden enviar. */
    private static Mascota aMascota(MascotaRequest datos) {
        return Mascota.builder()
                .nombre(datos.nombre())
                .especie(datos.especie())
                .raza(datos.raza())
                .fechaNacimiento(datos.fechaNacimiento())
                .sexo(datos.sexo())
                .build();
    }
}
