package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.entity.Proveedor;
import com.petsalud.backendpetsalud.service.ProveedorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import com.petsalud.backendpetsalud.hateoas.ProveedorModelAssembler;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import com.petsalud.backendpetsalud.hateoas.ProductoModelAssembler;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/** Gestión de proveedores: solo el GERENTE modifica; EMPLEADO puede consultar. */
@RestController
@RequestMapping("/api/proveedores")
@Tag(name = "Proveedores", description = "Consulta de proveedores y administración de sus productos.")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
        @ApiResponse(responseCode = "401", ref = "#/components/responses/NoAutenticado"),
        @ApiResponse(responseCode = "403", ref = "#/components/responses/SinPermiso")
})
public class ProveedorController {

    @Autowired
    private ProveedorModelAssembler assembler;

    @Autowired
    private ProductoModelAssembler productoAssembler;

    @Autowired
    private ProveedorService proveedorService;

    @PostMapping
    @PreAuthorize("hasRole('GERENTE')")
    @Operation(summary = "Registrar proveedor", description = "Crea un proveedor. Disponible únicamente para GERENTE.")
    @ApiResponse(responseCode = "201", description = "Proveedor creado.")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/SolicitudInvalida")
    public ResponseEntity<EntityModel<Proveedor>> registrarProveedor(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos del proveedor: nombre, RUT, correo electrónico y teléfono opcional.",
                    content = @Content(examples = @ExampleObject(value = "{\"nombre\":\"Distribuidora Animal\",\"rut\":\"76.123.456-7\",\"email\":\"contacto@animal.cl\",\"telefono\":\"223456789\"}"))
            )
            @RequestBody Proveedor proveedor) {
        EntityModel<Proveedor> model = assembler.toModel(proveedorService.registrarProveedor(proveedor));
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('EMPLEADO', 'GERENTE')")
    @Operation(summary = "Listar proveedores", description = "Lista proveedores. Disponible para EMPLEADO y GERENTE.")
    @ApiResponse(responseCode = "200", description = "Listado de proveedores.")
    public ResponseEntity<CollectionModel<EntityModel<Proveedor>>> listarProveedores() {
        return ResponseEntity.ok(assembler.toCollectionModel(proveedorService.listarProveedores())
                .add(linkTo(methodOn(ProveedorController.class).listarProveedores()).withSelfRel()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLEADO', 'GERENTE')")
    @Operation(summary = "Obtener proveedor", description = "Busca un proveedor por identificador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Proveedor encontrado."),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/NoEncontrado")
    })
    public ResponseEntity<EntityModel<Proveedor>> obtenerProveedor(@Parameter(description = "Identificador del proveedor.", example = "1") @PathVariable Long id) {
        return proveedorService.obtenerProveedorPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new RecursoNoEncontradoException("Proveedor no encontrado"));
    }

    @PutMapping("/{id}/productos/{productoId}")
    @PreAuthorize("hasRole('GERENTE')")
    @Operation(summary = "Asignar producto a proveedor", description = "Asocia un producto existente al proveedor indicado. Disponible únicamente para GERENTE.")
    @ApiResponse(responseCode = "200", description = "Producto asociado al proveedor.")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NoEncontrado")
    public ResponseEntity<EntityModel<Producto>> asignarProducto(
            @Parameter(description = "Identificador del proveedor.", example = "1") @PathVariable Long id,
            @Parameter(description = "Identificador del producto.", example = "5") @PathVariable Long productoId) {
        return ResponseEntity.ok(productoAssembler.toModel(proveedorService.asignarProducto(id, productoId)));
    }

    @GetMapping("/{id}/productos")
    @PreAuthorize("hasAnyRole('EMPLEADO', 'GERENTE')")
    @Operation(summary = "Listar productos de proveedor", description = "Lista productos asociados a un proveedor.")
    @ApiResponse(responseCode = "200", description = "Listado de productos.")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NoEncontrado")
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductos(@Parameter(description = "Identificador del proveedor.", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(productoAssembler
                .toCollectionModel(proveedorService.listarProductosDeProveedor(id))
                .add(linkTo(methodOn(ProveedorController.class).listarProductos(id)).withSelfRel(),
                        linkTo(methodOn(ProveedorController.class).obtenerProveedor(id)).withRel("proveedor")));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('GERENTE')")
    @Operation(summary = "Eliminar proveedor", description = "Elimina un proveedor según las reglas de negocio. Disponible únicamente para GERENTE.")
    @ApiResponse(responseCode = "204", description = "Proveedor eliminado.")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/SolicitudInvalida")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NoEncontrado")
    public ResponseEntity<Void> eliminarProveedor(@Parameter(description = "Identificador del proveedor.", example = "1") @PathVariable Long id) {
        proveedorService.eliminarProveedor(id);
        return ResponseEntity.noContent().build();
    }
}
