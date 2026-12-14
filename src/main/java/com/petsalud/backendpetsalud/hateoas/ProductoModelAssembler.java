package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.ProductoController;
import com.petsalud.backendpetsalud.controller.ProveedorController;
import com.petsalud.backendpetsalud.entity.Producto;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class ProductoModelAssembler implements RepresentationModelAssembler<Producto, EntityModel<Producto>> {

    @Override
    public EntityModel<Producto> toModel(Producto recurso) {
        EntityModel<Producto> model = EntityModel.of(recurso,
                linkTo(methodOn(ProductoController.class).obtenerProductoPorId(recurso.getId())).withSelfRel());
        if (Roles.tiene("CLIENTE", "EMPLEADO", "GERENTE")) {
            model.add(linkTo(methodOn(ProductoController.class).listarProductos()).withRel("productos"));
        }
        if (Roles.tiene("CLIENTE", "EMPLEADO", "GERENTE") && recurso.getCategoria() != null) {
            model.add(linkTo(methodOn(ProductoController.class).listarProductosPorCategoria(recurso.getCategoria())).withRel("misma-categoria"));
        }
        if (Roles.tiene("EMPLEADO", "GERENTE") && recurso.getProveedor() != null) {
            model.add(linkTo(methodOn(ProveedorController.class).obtenerProveedor(recurso.getProveedor().getId())).withRel("proveedor"));
        }
        return model;
    }
}
