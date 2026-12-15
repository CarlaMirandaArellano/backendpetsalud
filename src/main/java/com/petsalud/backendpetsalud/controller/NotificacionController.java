package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
import com.petsalud.backendpetsalud.entity.Notificacion;
import com.petsalud.backendpetsalud.security.ResourceAccessGuard;
import com.petsalud.backendpetsalud.service.NotificacionService;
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

import com.petsalud.backendpetsalud.hateoas.NotificacionModelAssembler;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/notificaciones")
@Tag(name = "Notificaciones", description = "Envío, consulta y administración de notificaciones de usuarios.")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
        @ApiResponse(responseCode = "401", ref = "#/components/responses/NoAutenticado"),
        @ApiResponse(responseCode = "403", ref = "#/components/responses/SinPermiso")
})
public class NotificacionController {

    @Autowired
    private NotificacionModelAssembler assembler;

    @Autowired
    private NotificacionService notificacionService;

    @Autowired
    private ResourceAccessGuard accessGuard;

    @PostMapping("/usuario/{usuarioId}")
    @PreAuthorize("hasRole('GERENTE')")
    @Operation(summary = "Enviar notificación", description = "Crea una notificación para el usuario indicado. Disponible únicamente para GERENTE.")
    @ApiResponse(responseCode = "201", description = "Notificación creada.")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/SolicitudInvalida")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NoEncontrado")
    public ResponseEntity<EntityModel<Notificacion>> enviarNotificacion(
            @Parameter(description = "Identificador del usuario destinatario.", example = "1") @PathVariable Long usuarioId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Mensaje, tipo, fecha y estado de lectura.",
                    content = @Content(examples = @ExampleObject(value = "{\"mensaje\":\"Control anual próximo\",\"tipo\":\"Recordatorio\",\"fecha\":\"2026-12-10T10:30:00\",\"leida\":false}"))
            )
            @RequestBody Notificacion notificacion) {
        Notificacion nuevaNotificacion = notificacionService.enviarNotificacion(usuarioId, notificacion);
        EntityModel<Notificacion> model = assembler.toModel(nuevaNotificacion);
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'GERENTE')")
    @Operation(summary = "Obtener notificación", description = "Consulta una notificación; CLIENTE solo puede consultar las propias.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Notificación encontrada."),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/NoEncontrado")
    })
    public ResponseEntity<EntityModel<Notificacion>> obtenerNotificacionPorId(@Parameter(description = "Identificador de la notificación.", example = "1") @PathVariable Long id) {
        accessGuard.requireNotificacionAccess(id);
        return notificacionService.obtenerNotificacionPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new RecursoNoEncontradoException("Notificación no encontrada"));
    }

    @GetMapping("/usuario/{usuarioId}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'GERENTE')")
    @Operation(summary = "Listar notificaciones de usuario", description = "CLIENTE solo puede consultar su propia bandeja.")
    @ApiResponse(responseCode = "200", description = "Listado de notificaciones.")
    public ResponseEntity<CollectionModel<EntityModel<Notificacion>>> listarNotificacionesPorUsuario(@Parameter(description = "Identificador del usuario.", example = "1") @PathVariable Long usuarioId) {
        accessGuard.requireUserAccess(usuarioId);
        Long targetUserId = accessGuard.isCliente() ? accessGuard.currentUserId() : usuarioId;
        List<Notificacion> notificaciones = notificacionService.listarNotificacionesPorUsuario(targetUserId);
        return ResponseEntity.ok(assembler.toCollectionModel(notificaciones)
                .add(linkTo(methodOn(NotificacionController.class).listarNotificacionesPorUsuario(usuarioId)).withSelfRel()));
    }

    @GetMapping("/usuario/{usuarioId}/no-leidas")
    @PreAuthorize("hasAnyRole('CLIENTE', 'GERENTE')")
    @Operation(summary = "Listar notificaciones no leídas", description = "Devuelve las notificaciones pendientes de lectura del usuario.")
    @ApiResponse(responseCode = "200", description = "Listado de notificaciones no leídas.")
    public ResponseEntity<CollectionModel<EntityModel<Notificacion>>> listarNotificacionesNoLeidas(@Parameter(description = "Identificador del usuario.", example = "1") @PathVariable Long usuarioId) {
        accessGuard.requireUserAccess(usuarioId);
        Long targetUserId = accessGuard.isCliente() ? accessGuard.currentUserId() : usuarioId;
        List<Notificacion> notificaciones = notificacionService.listarNotificacionesNoLeidas(targetUserId);
        return ResponseEntity.ok(assembler.toCollectionModel(notificaciones)
                .add(linkTo(methodOn(NotificacionController.class).listarNotificacionesNoLeidas(usuarioId)).withSelfRel()));
    }

    @PutMapping("/{id}/leida")
    @PreAuthorize("hasAnyRole('CLIENTE', 'GERENTE')")
    @Operation(summary = "Marcar notificación como leída", description = "Actualiza el estado de lectura de una notificación.")
    @ApiResponse(responseCode = "204", description = "Notificación marcada como leída.")
    public ResponseEntity<Void> marcarComoLeida(@Parameter(description = "Identificador de la notificación.", example = "1") @PathVariable Long id) {
        accessGuard.requireNotificacionAccess(id);
        notificacionService.marcarComoLeida(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'GERENTE')")
    @Operation(summary = "Eliminar notificación", description = "Elimina una notificación que el usuario autenticado puede gestionar.")
    @ApiResponse(responseCode = "204", description = "Notificación eliminada.")
    public ResponseEntity<Void> eliminarNotificacion(@Parameter(description = "Identificador de la notificación.", example = "1") @PathVariable Long id) {
        accessGuard.requireNotificacionAccess(id);
        notificacionService.eliminarNotificacion(id);
        return ResponseEntity.noContent().build();
    }
}
