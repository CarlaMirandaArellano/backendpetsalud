package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.ExpedienteMedicoController;
import com.petsalud.backendpetsalud.controller.MascotaController;
import com.petsalud.backendpetsalud.controller.CitaController;
import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class ExpedienteMedicoModelAssembler implements RepresentationModelAssembler<ExpedienteMedico, EntityModel<ExpedienteMedico>> {

    @Override
    public EntityModel<ExpedienteMedico> toModel(ExpedienteMedico recurso) {
        EntityModel<ExpedienteMedico> model = EntityModel.of(recurso,
                linkTo(methodOn(ExpedienteMedicoController.class).obtenerRegistroPorId(recurso.getId())).withSelfRel());
        model.add(linkTo(methodOn(ExpedienteMedicoController.class).listarExpedientes()).withRel("expedientes"));
        if (recurso.getMascota() != null) {
            model.add(linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(recurso.getMascota().getId())).withRel("mascota"));
            model.add(linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(recurso.getMascota().getId())).withRel("historial-de-la-mascota"));
            model.add(linkTo(methodOn(CitaController.class).listarCitasPorMascota(recurso.getMascota().getId())).withRel("citas-de-la-mascota"));
        }
        return model;
    }
}
