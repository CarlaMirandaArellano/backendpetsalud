package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.CitaController;
import com.petsalud.backendpetsalud.controller.MascotaController;
import com.petsalud.backendpetsalud.controller.ExpedienteMedicoController;
import com.petsalud.backendpetsalud.entity.Cita;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class CitaModelAssembler implements RepresentationModelAssembler<Cita, EntityModel<Cita>> {

    @Override
    public EntityModel<Cita> toModel(Cita recurso) {
        EntityModel<Cita> model = EntityModel.of(recurso,
                linkTo(methodOn(CitaController.class).obtenerCitaPorId(recurso.getId())).withSelfRel());
        if (recurso.getMascota() != null) {
            model.add(linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(recurso.getMascota().getId())).withRel("mascota"));
            model.add(linkTo(methodOn(CitaController.class).listarCitasPorMascota(recurso.getMascota().getId())).withRel("citas-de-la-mascota"));
        }
        if (Roles.tiene("EMPLEADO", "VETERINARIO", "GERENTE") && recurso.getMascota() != null) {
            model.add(linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(recurso.getMascota().getId())).withRel("expedientes-de-la-mascota"));
        }
        if (Roles.tiene("EMPLEADO", "VETERINARIO", "GERENTE")) {
            model.add(linkTo(methodOn(CitaController.class).listarCitas()).withRel("citas"));
        }
        if (Roles.tiene("EMPLEADO", "VETERINARIO", "GERENTE") && recurso.getVeterinario() != null) {
            model.add(linkTo(methodOn(CitaController.class).listarCitasPorVeterinario(recurso.getVeterinario().getId())).withRel("agenda-veterinario"));
        }
        if (Roles.tiene("EMPLEADO", "VETERINARIO", "GERENTE") && Cita.AGENDADA.equalsIgnoreCase(recurso.getEstado())) {
            model.add(linkTo(methodOn(CitaController.class).actualizarEstadoCita(recurso.getId(), Cita.COMPLETADA)).withRel("completar"));
            model.add(linkTo(methodOn(CitaController.class).actualizarEstadoCita(recurso.getId(), Cita.CANCELADA)).withRel("cancelar"));
        }
        return model;
    }
}
