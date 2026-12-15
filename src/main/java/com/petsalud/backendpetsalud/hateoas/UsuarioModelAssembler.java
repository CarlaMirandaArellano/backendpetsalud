package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.UsuarioController;
import com.petsalud.backendpetsalud.controller.MascotaController;
import com.petsalud.backendpetsalud.controller.VentaController;
import com.petsalud.backendpetsalud.controller.RecompensaController;
import com.petsalud.backendpetsalud.controller.NotificacionController;
import com.petsalud.backendpetsalud.dto.UsuarioResponse;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class UsuarioModelAssembler implements RepresentationModelAssembler<UsuarioResponse, EntityModel<UsuarioResponse>> {

    @Override
    public EntityModel<UsuarioResponse> toModel(UsuarioResponse recurso) {
        EntityModel<UsuarioResponse> model = EntityModel.of(recurso,
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(recurso.id())).withSelfRel());
        model.add(linkTo(methodOn(MascotaController.class).listarMascotasPorPropietario(recurso.id())).withRel("mascotas"));
        model.add(linkTo(methodOn(VentaController.class).listarVentasPorUsuario(recurso.id())).withRel("ventas"));
        model.add(linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(recurso.id())).withRel("recompensas"));
        model.add(linkTo(methodOn(NotificacionController.class).listarNotificacionesPorUsuario(recurso.id())).withRel("notificaciones"));
        if (Roles.tiene("GERENTE")) {
            model.add(linkTo(methodOn(UsuarioController.class).listarUsuarios()).withRel("usuarios"));
        }
        return model;
    }
}
