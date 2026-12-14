package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.VentaController;
import com.petsalud.backendpetsalud.controller.ProductoController;
import com.petsalud.backendpetsalud.entity.Venta;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class VentaModelAssembler implements RepresentationModelAssembler<Venta, EntityModel<Venta>> {

    @Override
    public EntityModel<Venta> toModel(Venta recurso) {
        EntityModel<Venta> model = EntityModel.of(recurso,
                linkTo(methodOn(VentaController.class).obtenerVentaPorId(recurso.getId())).withSelfRel());
        if (recurso.getUsuario() != null) {
            model.add(linkTo(methodOn(VentaController.class).listarVentasPorUsuario(recurso.getUsuario().getId())).withRel("ventas-del-usuario"));
        }
        if (Roles.tiene("EMPLEADO", "GERENTE")) {
            model.add(linkTo(methodOn(VentaController.class).listarTodasLasVentas()).withRel("ventas"));
        }
        if (recurso.getProductos() != null) {
            recurso.getProductos().forEach(producto ->
                    model.add(linkTo(methodOn(ProductoController.class).obtenerProductoPorId(producto.getId())).withRel("productos")));
        }
        return model;
    }
}
