package com.petsalud.backendpetsalud.controller;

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

@RestController
@RequestMapping("/api/ventas")
@Tag(name = "Ventas", description = "Registro de compras y consulta del historial de ventas.")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
        @ApiResponse(responseCode = "400", description = "Productos o datos inválidos para la venta."),
        @ApiResponse(responseCode = "401", description = "Falta un token JWT válido."),
        @ApiResponse(responseCode = "403", description = "El rol o el usuario no tiene acceso a estas ventas.")
})
public class VentaController {

    @Autowired
    private VentaService ventaService;

    @Autowired
    private ResourceAccessGuard accessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('EMPLEADO', 'GERENTE')")
    @Operation(summary = "Registrar venta", description = "Registra una venta para el usuario indicado con los identificadores de productos. Disponible para EMPLEADO y GERENTE.")
    @ApiResponse(responseCode = "200", description = "Venta registrada.")
    public ResponseEntity<Venta> realizarVenta(
            @Parameter(description = "Identificador del cliente asociado a la venta.", example = "1") @RequestParam Long usuarioId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Arreglo de identificadores de productos que se incluirán en la venta.",
                    content = @Content(examples = @ExampleObject(value = "[1, 2]"))
            )
            @RequestBody List<Long> productosIds) {
        Long customerId = accessGuard.isCliente() ? accessGuard.currentUserId() : usuarioId;
        Venta nuevaVenta = ventaService.realizarVenta(customerId, productosIds);
        return ResponseEntity.ok(nuevaVenta);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'GERENTE')")
    @Operation(summary = "Obtener venta", description = "Consulta una venta. CLIENTE solo puede acceder a sus propias ventas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Venta encontrada."),
            @ApiResponse(responseCode = "404", description = "No existe una venta con ese identificador.")
    })
    public ResponseEntity<Venta> obtenerVentaPorId(@Parameter(description = "Identificador de la venta.", example = "1") @PathVariable Long id) {
        accessGuard.requireVentaAccess(id);
        return ventaService.obtenerVentaPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/usuario/{usuarioId}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'GERENTE')")
    @Operation(summary = "Listar ventas de usuario", description = "CLIENTE recibe únicamente su historial; EMPLEADO y GERENTE consultan el usuario indicado.")
    @ApiResponse(responseCode = "200", description = "Listado de ventas.")
    public ResponseEntity<List<Venta>> listarVentasPorUsuario(@Parameter(description = "Identificador del usuario.", example = "1") @PathVariable Long usuarioId) {
        accessGuard.requireUserAccess(usuarioId);
        Long customerId = accessGuard.isCliente() ? accessGuard.currentUserId() : usuarioId;
        List<Venta> ventas = ventaService.listarVentasPorUsuario(customerId);
        return ResponseEntity.ok(ventas);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('EMPLEADO', 'GERENTE')")
    @Operation(summary = "Listar todas las ventas", description = "Devuelve todas las ventas de la clínica. Disponible para EMPLEADO y GERENTE.")
    @ApiResponse(responseCode = "200", description = "Listado de ventas.")
    public ResponseEntity<List<Venta>> listarTodasLasVentas() {
        List<Venta> ventas = ventaService.listarTodasLasVentas();
        return ResponseEntity.ok(ventas);
    }
}
