package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.RecompensaController;
import com.petsalud.backendpetsalud.controller.UsuarioController;
import com.petsalud.backendpetsalud.entity.Recompensa;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class RecompensaModelAssembler implements RepresentationModelAssembler<Recompensa, EntityModel<Recompensa>> {

    @Override
    public EntityModel<Recompensa> toModel(Recompensa recurso) {
        EntityModel<Recompensa> model = EntityModel.of(recurso,
                linkTo(methodOn(RecompensaController.class).obtenerRecompensaPorId(recurso.getId())).withSelfRel());
        if (recurso.getUsuario() != null) {
            model.add(linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(recurso.getUsuario().getId())).withRel("recompensas-del-usuario"));
            model.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(recurso.getUsuario().getId())).withRel("usuario"));
        }
        return model;
    }
}
