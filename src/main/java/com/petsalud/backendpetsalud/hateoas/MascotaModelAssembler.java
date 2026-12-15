package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.MascotaController;
import com.petsalud.backendpetsalud.controller.CitaController;
import com.petsalud.backendpetsalud.controller.ExpedienteMedicoController;
import com.petsalud.backendpetsalud.entity.Mascota;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class MascotaModelAssembler implements RepresentationModelAssembler<Mascota, EntityModel<Mascota>> {

    @Override
    public EntityModel<Mascota> toModel(Mascota recurso) {
        EntityModel<Mascota> model = EntityModel.of(recurso,
                linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(recurso.getId())).withSelfRel());
        model.add(linkTo(methodOn(CitaController.class).listarCitasPorMascota(recurso.getId())).withRel("citas"));
        if (Roles.tiene("EMPLEADO", "VETERINARIO", "GERENTE")) {
            model.add(linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(recurso.getId())).withRel("expedientes"));
        }
        if (recurso.getPropietario() != null) {
            model.add(linkTo(methodOn(MascotaController.class).listarMascotasPorPropietario(recurso.getPropietario().getId())).withRel("mascotas-del-propietario"));
        }
        return model;
    }
}
