package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.security.ResourceAccessGuard;
import com.petsalud.backendpetsalud.service.RecompensaService;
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

import com.petsalud.backendpetsalud.hateoas.RecompensaModelAssembler;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/recompensas")
@Tag(name = "Recompensas", description = "Asignación y consulta de recompensas de clientes.")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
        @ApiResponse(responseCode = "401", ref = "#/components/responses/NoAutenticado"),
        @ApiResponse(responseCode = "403", ref = "#/components/responses/SinPermiso")
})
public class RecompensaController {

    @Autowired
    private RecompensaModelAssembler assembler;

    @Autowired
    private RecompensaService recompensaService;

    @Autowired
    private ResourceAccessGuard accessGuard;

    @PostMapping("/usuario/{usuarioId}")
    @PreAuthorize("hasRole('GERENTE')")
    @Operation(summary = "Asignar recompensa", description = "Crea una recompensa para un usuario. Disponible únicamente para GERENTE.")
    @ApiResponse(responseCode = "201", description = "Recompensa creada.")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/SolicitudInvalida")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NoEncontrado")
    public ResponseEntity<EntityModel<Recompensa>> agregarRecompensa(
            @Parameter(description = "Identificador del usuario que recibirá la recompensa.", example = "1") @PathVariable Long usuarioId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Puntos, descripción y fecha de la recompensa.",
                    content = @Content(examples = @ExampleObject(value = "{\"puntos\":100,\"descripcion\":\"Compra de alimento\",\"fecha\":\"2026-12-10T10:30:00\"}"))
            )
            @RequestBody Recompensa recompensa) {
        Recompensa nuevaRecompensa = recompensaService.agregarRecompensa(usuarioId, recompensa);
        EntityModel<Recompensa> model = assembler.toModel(nuevaRecompensa);
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'GERENTE')")
    @Operation(summary = "Obtener recompensa", description = "Consulta una recompensa; CLIENTE solo puede consultar las propias.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recompensa encontrada."),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/NoEncontrado")
    })
    public ResponseEntity<EntityModel<Recompensa>> obtenerRecompensaPorId(@Parameter(description = "Identificador de la recompensa.", example = "1") @PathVariable Long id) {
        accessGuard.requireRecompensaAccess(id);
        return recompensaService.obtenerRecompensaPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new RecursoNoEncontradoException("Recompensa no encontrada"));
    }

    @GetMapping("/usuario/{usuarioId}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'GERENTE')")
    @Operation(summary = "Listar recompensas de usuario", description = "CLIENTE solo puede consultar su propio historial de recompensas.")
    @ApiResponse(responseCode = "200", description = "Listado de recompensas.")
    public ResponseEntity<CollectionModel<EntityModel<Recompensa>>> listarRecompensasPorUsuario(@Parameter(description = "Identificador del usuario.", example = "1") @PathVariable Long usuarioId) {
        accessGuard.requireUserAccess(usuarioId);
        Long targetUserId = accessGuard.isCliente() ? accessGuard.currentUserId() : usuarioId;
        List<Recompensa> recompensas = recompensaService.listarRecompensasPorUsuario(targetUserId);
        return ResponseEntity.ok(assembler.toCollectionModel(recompensas)
                .add(linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(usuarioId)).withSelfRel()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('GERENTE')")
    @Operation(summary = "Eliminar recompensa", description = "Elimina una recompensa. Disponible únicamente para GERENTE.")
    @ApiResponse(responseCode = "204", description = "Recompensa eliminada.")
    public ResponseEntity<Void> eliminarRecompensa(@Parameter(description = "Identificador de la recompensa.", example = "1") @PathVariable Long id) {
        recompensaService.eliminarRecompensa(id);
        return ResponseEntity.noContent().build();
    }
}
