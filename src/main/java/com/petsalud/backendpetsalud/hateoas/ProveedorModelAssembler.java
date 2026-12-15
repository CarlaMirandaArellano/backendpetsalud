package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.ProveedorController;
import com.petsalud.backendpetsalud.entity.Proveedor;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class ProveedorModelAssembler implements RepresentationModelAssembler<Proveedor, EntityModel<Proveedor>> {

    @Override
    public EntityModel<Proveedor> toModel(Proveedor recurso) {
        EntityModel<Proveedor> model = EntityModel.of(recurso,
                linkTo(methodOn(ProveedorController.class).obtenerProveedor(recurso.getId())).withSelfRel());
        model.add(linkTo(methodOn(ProveedorController.class).listarProveedores()).withRel("proveedores"));
        model.add(linkTo(methodOn(ProveedorController.class).listarProductos(recurso.getId())).withRel("productos"));
        return model;
    }
}
