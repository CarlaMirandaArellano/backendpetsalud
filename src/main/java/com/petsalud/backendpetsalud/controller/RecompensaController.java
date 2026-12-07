package com.petsalud.backendpetsalud.controller;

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

@RestController
@RequestMapping("/api/recompensas")
@Tag(name = "Recompensas", description = "Asignación y consulta de recompensas de clientes.")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
        @ApiResponse(responseCode = "400", description = "Datos inválidos o regla de negocio incumplida."),
        @ApiResponse(responseCode = "401", description = "Falta un token JWT válido."),
        @ApiResponse(responseCode = "403", description = "El rol o el usuario no tiene acceso a esta recompensa.")
})
public class RecompensaController {

    @Autowired
    private RecompensaService recompensaService;

    @Autowired
    private ResourceAccessGuard accessGuard;

    @PostMapping("/usuario/{usuarioId}")
    @PreAuthorize("hasRole('GERENTE')")
    @Operation(summary = "Asignar recompensa", description = "Crea una recompensa para un usuario. Disponible únicamente para GERENTE.")
    @ApiResponse(responseCode = "200", description = "Recompensa creada.")
    public ResponseEntity<Recompensa> agregarRecompensa(
            @Parameter(description = "Identificador del usuario que recibirá la recompensa.", example = "1") @PathVariable Long usuarioId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Puntos, descripción y fecha de la recompensa.",
                    content = @Content(examples = @ExampleObject(value = "{\"puntos\":100,\"descripcion\":\"Compra de alimento\",\"fecha\":\"2026-12-10T10:30:00\"}"))
            )
            @RequestBody Recompensa recompensa) {
        Recompensa nuevaRecompensa = recompensaService.agregarRecompensa(usuarioId, recompensa);
        return ResponseEntity.ok(nuevaRecompensa);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'GERENTE')")
    @Operation(summary = "Obtener recompensa", description = "Consulta una recompensa; CLIENTE solo puede consultar las propias.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recompensa encontrada."),
            @ApiResponse(responseCode = "404", description = "No existe una recompensa con ese identificador.")
    })
    public ResponseEntity<Recompensa> obtenerRecompensaPorId(@Parameter(description = "Identificador de la recompensa.", example = "1") @PathVariable Long id) {
        accessGuard.requireRecompensaAccess(id);
        return recompensaService.obtenerRecompensaPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/usuario/{usuarioId}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'GERENTE')")
    @Operation(summary = "Listar recompensas de usuario", description = "CLIENTE solo puede consultar su propio historial de recompensas.")
    @ApiResponse(responseCode = "200", description = "Listado de recompensas.")
    public ResponseEntity<List<Recompensa>> listarRecompensasPorUsuario(@Parameter(description = "Identificador del usuario.", example = "1") @PathVariable Long usuarioId) {
        accessGuard.requireUserAccess(usuarioId);
        Long targetUserId = accessGuard.isCliente() ? accessGuard.currentUserId() : usuarioId;
        List<Recompensa> recompensas = recompensaService.listarRecompensasPorUsuario(targetUserId);
        return ResponseEntity.ok(recompensas);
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
