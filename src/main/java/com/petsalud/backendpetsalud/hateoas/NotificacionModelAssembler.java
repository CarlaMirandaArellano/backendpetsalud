package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.NotificacionController;
import com.petsalud.backendpetsalud.entity.Notificacion;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class NotificacionModelAssembler implements RepresentationModelAssembler<Notificacion, EntityModel<Notificacion>> {

    @Override
    public EntityModel<Notificacion> toModel(Notificacion recurso) {
        EntityModel<Notificacion> model = EntityModel.of(recurso,
                linkTo(methodOn(NotificacionController.class).obtenerNotificacionPorId(recurso.getId())).withSelfRel());
        if (recurso.getUsuario() != null) {
            model.add(linkTo(methodOn(NotificacionController.class).listarNotificacionesPorUsuario(recurso.getUsuario().getId())).withRel("notificaciones-del-usuario"));
            model.add(linkTo(methodOn(NotificacionController.class).listarNotificacionesNoLeidas(recurso.getUsuario().getId())).withRel("no-leidas"));
        }
        if (!Boolean.TRUE.equals(recurso.getLeida())) {
            model.add(linkTo(methodOn(NotificacionController.class).marcarComoLeida(recurso.getId())).withRel("marcar-como-leida"));
        }
        return model;
    }
}
