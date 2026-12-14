package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.entity.Mascota;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CitaModelAssemblerTest {

    private final CitaModelAssembler assembler = new CitaModelAssembler();
    private final Cita cita = Cita.builder().id(1L).estado(Cita.AGENDADA)
            .mascota(Mascota.builder().id(2L).build()).build();

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    private void autenticar(String rol) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                "usuario", null, List.of(new SimpleGrantedAuthority("ROLE_" + rol))));
    }

    @Test
    void personalVeEnlacesDeGestion() {
        autenticar("VETERINARIO");

        var model = assembler.toModel(cita);

        assertTrue(model.getLink("self").isPresent());
        assertTrue(model.getLink("mascota").isPresent());
        assertTrue(model.getLink("completar").isPresent());
        assertTrue(model.getLink("expedientes-de-la-mascota").isPresent());
    }

    @Test
    void clienteNoVeEnlacesQueResponderian403() {
        autenticar("CLIENTE");

        var model = assembler.toModel(cita);

        assertTrue(model.getLink("mascota").isPresent());
        assertTrue(model.getLink("completar").isEmpty());
        assertTrue(model.getLink("expedientes-de-la-mascota").isEmpty());
    }
}
