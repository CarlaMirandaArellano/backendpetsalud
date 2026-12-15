package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.service.ProductoService;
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

import com.petsalud.backendpetsalud.hateoas.ProductoModelAssembler;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Consulta del catálogo y administración de inventario.")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
        @ApiResponse(responseCode = "401", ref = "#/components/responses/NoAutenticado"),
        @ApiResponse(responseCode = "403", ref = "#/components/responses/SinPermiso")
})
public class ProductoController {

    @Autowired
    private ProductoModelAssembler assembler;

    @Autowired
    private ProductoService productoService;

    @PostMapping
    @PreAuthorize("hasRole('GERENTE')")
    @Operation(summary = "Crear producto", description = "Agrega un producto al catálogo. Disponible únicamente para GERENTE.")
    @ApiResponse(responseCode = "201", description = "Producto creado.")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/SolicitudInvalida")
    public ResponseEntity<EntityModel<Producto>> agregarProducto(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos del producto, incluyendo nombre, precio, stock y categoría.",
                    content = @Content(examples = @ExampleObject(value = "{\"nombre\":\"Alimento premium\",\"descripcion\":\"Alimento para perro adulto\",\"precio\":25990,\"stock\":20,\"categoria\":\"Alimentos\"}"))
            )
            @RequestBody Producto producto) {
        Producto nuevoProducto = productoService.agregarProducto(producto);
        EntityModel<Producto> model = assembler.toModel(nuevoProducto);
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'GERENTE')")
    @Operation(summary = "Obtener producto", description = "Consulta un producto del catálogo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado."),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/NoEncontrado")
    })
    public ResponseEntity<EntityModel<Producto>> obtenerProductoPorId(@Parameter(description = "Identificador del producto.", example = "1") @PathVariable Long id) {
        return productoService.obtenerProductoPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('GERENTE')")
    @Operation(summary = "Actualizar producto", description = "Modifica un producto existente. Disponible únicamente para GERENTE.")
    @ApiResponse(responseCode = "200", description = "Producto actualizado.")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/SolicitudInvalida")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NoEncontrado")
    public ResponseEntity<EntityModel<Producto>> actualizarProducto(
            @Parameter(description = "Identificador del producto.", example = "1") @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Datos actualizados del producto.")
            @RequestBody Producto producto) {
        Producto productoActualizado = productoService.actualizarProducto(id, producto);
        return ResponseEntity.ok(assembler.toModel(productoActualizado));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('GERENTE')")
    @Operation(summary = "Eliminar producto", description = "Elimina un producto. Disponible únicamente para GERENTE.")
    @ApiResponse(responseCode = "204", description = "Producto eliminado.")
    public ResponseEntity<Void> eliminarProducto(@Parameter(description = "Identificador del producto.", example = "1") @PathVariable Long id) {
        productoService.eliminarProducto(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'GERENTE')")
    @Operation(summary = "Listar productos", description = "Devuelve todos los productos disponibles en el catálogo.")
    @ApiResponse(responseCode = "200", description = "Listado de productos.")
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductos() {
        List<Producto> productos = productoService.listarProductos();
        return ResponseEntity.ok(assembler.toCollectionModel(productos)
                .add(linkTo(methodOn(ProductoController.class).listarProductos()).withSelfRel()));
    }

    @GetMapping("/categoria")
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'GERENTE')")
    @Operation(summary = "Listar productos por categoría", description = "Filtra los productos por el nombre exacto de su categoría.")
    @ApiResponse(responseCode = "200", description = "Listado de productos de la categoría.")
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductosPorCategoria(@Parameter(description = "Categoría que se consultará.", example = "Alimentos") @RequestParam String categoria) {
        List<Producto> productos = productoService.listarProductosPorCategoria(categoria);
        return ResponseEntity.ok(assembler.toCollectionModel(productos)
                .add(linkTo(methodOn(ProductoController.class).listarProductosPorCategoria(categoria)).withSelfRel()));
    }

    @GetMapping("/stock-bajo")
    @PreAuthorize("hasAnyRole('EMPLEADO', 'GERENTE')")
    @Operation(summary = "Consultar stock bajo", description = "Lista productos con stock inferior al umbral indicado. Disponible para EMPLEADO y GERENTE.")
    @ApiResponse(responseCode = "200", description = "Listado de productos bajo el umbral.")
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductosConStockBajo(@Parameter(description = "Umbral de unidades para considerar stock bajo.", example = "5") @RequestParam Integer cantidad) {
        List<Producto> productos = productoService.listarProductosConStockBajo(cantidad);
        return ResponseEntity.ok(assembler.toCollectionModel(productos)
                .add(linkTo(methodOn(ProductoController.class).listarProductosConStockBajo(cantidad)).withSelfRel()));
    }
}
