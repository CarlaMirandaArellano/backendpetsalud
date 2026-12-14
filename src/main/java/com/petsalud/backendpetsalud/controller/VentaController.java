package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.security.ResourceAccessGuard;
import com.petsalud.backendpetsalud.service.VentaService;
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

import com.petsalud.backendpetsalud.hateoas.VentaModelAssembler;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/ventas")
@Tag(name = "Ventas", description = "Registro de compras y consulta del historial de ventas.")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
        @ApiResponse(responseCode = "401", ref = "#/components/responses/NoAutenticado"),
        @ApiResponse(responseCode = "403", ref = "#/components/responses/SinPermiso")
})
public class VentaController {

    @Autowired
    private VentaModelAssembler assembler;

    @Autowired
    private VentaService ventaService;

    @Autowired
    private ResourceAccessGuard accessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('EMPLEADO', 'GERENTE')")
    @Operation(summary = "Registrar venta", description = "Registra una venta para el usuario indicado con los identificadores de productos. Disponible para EMPLEADO y GERENTE.")
    @ApiResponse(responseCode = "201", description = "Venta registrada.")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/SolicitudInvalida")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NoEncontrado")
    public ResponseEntity<EntityModel<Venta>> realizarVenta(
            @Parameter(description = "Identificador del cliente asociado a la venta.", example = "1") @RequestParam Long usuarioId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Arreglo de identificadores de productos que se incluirán en la venta.",
                    content = @Content(examples = @ExampleObject(value = "[1, 2]"))
            )
            @RequestBody List<Long> productosIds) {
        Long customerId = accessGuard.isCliente() ? accessGuard.currentUserId() : usuarioId;
        Venta nuevaVenta = ventaService.realizarVenta(customerId, productosIds);
        EntityModel<Venta> model = assembler.toModel(nuevaVenta);
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'GERENTE')")
    @Operation(summary = "Obtener venta", description = "Consulta una venta. CLIENTE solo puede acceder a sus propias ventas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Venta encontrada."),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/NoEncontrado")
    })
    public ResponseEntity<EntityModel<Venta>> obtenerVentaPorId(@Parameter(description = "Identificador de la venta.", example = "1") @PathVariable Long id) {
        accessGuard.requireVentaAccess(id);
        return ventaService.obtenerVentaPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new RecursoNoEncontradoException("Venta no encontrada"));
    }

    @GetMapping("/usuario/{usuarioId}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'GERENTE')")
    @Operation(summary = "Listar ventas de usuario", description = "CLIENTE recibe únicamente su historial; EMPLEADO y GERENTE consultan el usuario indicado.")
    @ApiResponse(responseCode = "200", description = "Listado de ventas.")
    public ResponseEntity<CollectionModel<EntityModel<Venta>>> listarVentasPorUsuario(@Parameter(description = "Identificador del usuario.", example = "1") @PathVariable Long usuarioId) {
        accessGuard.requireUserAccess(usuarioId);
        Long customerId = accessGuard.isCliente() ? accessGuard.currentUserId() : usuarioId;
        List<Venta> ventas = ventaService.listarVentasPorUsuario(customerId);
        return ResponseEntity.ok(assembler.toCollectionModel(ventas)
                .add(linkTo(methodOn(VentaController.class).listarVentasPorUsuario(usuarioId)).withSelfRel()));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('EMPLEADO', 'GERENTE')")
    @Operation(summary = "Listar todas las ventas", description = "Devuelve todas las ventas de la clínica. Disponible para EMPLEADO y GERENTE.")
    @ApiResponse(responseCode = "200", description = "Listado de ventas.")
    public ResponseEntity<CollectionModel<EntityModel<Venta>>> listarTodasLasVentas() {
        List<Venta> ventas = ventaService.listarTodasLasVentas();
        return ResponseEntity.ok(assembler.toCollectionModel(ventas)
                .add(linkTo(methodOn(VentaController.class).listarTodasLasVentas()).withSelfRel()));
    }
}
