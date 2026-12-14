package com.petsalud.backendpetsalud.entity;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Semana 7: Mascota, Usuario y Cita se referencian entre sí. Sin @JsonIgnore en las listas,
 * el JSON se repetía hasta el límite de anidamiento de Jackson (respuestas de ~91 KB).
 */
class MascotaJsonTest {

    private final ObjectMapper json = new ObjectMapper().registerModule(new JavaTimeModule());

    @Test
    @DisplayName("Una mascota se serializa con su propietario una sola vez, sin listas")
    void mascotaSinCicloConPropietario() throws Exception {
        // Arrange: relación bidireccional usuario <-> mascota <-> cita
        Usuario ana = Usuario.builder().id(1L).email("ana@petsalud.cl").nombre("Ana")
                .rol(Rol.CLIENTE).mascotas(new ArrayList<>()).build();
        Mascota luna = Mascota.builder().id(10L).nombre("Luna").especie("Perro")
                .propietario(ana).citas(new ArrayList<>()).build();
        ana.getMascotas().add(luna);
        luna.getCitas().add(Cita.builder().id(100L).mascota(luna)
                .fechaHora(LocalDateTime.of(2027, 1, 10, 10, 30)).estado(Cita.AGENDADA).build());

        // Act
        String salida = json.writeValueAsString(luna);

        // Assert
        assertTrue(salida.contains("\"propietario\":{\"id\":1"));
        assertFalse(salida.contains("\"mascotas\""));
        assertFalse(salida.contains("\"citas\""));
        assertTrue(salida.length() < 1000, "JSON demasiado grande: " + salida.length() + " caracteres");
    }

    @Test
    @DisplayName("Una cita se serializa con su mascota y su propietario, sin volver a la cita")
    void citaSinCicloConMascota() throws Exception {
        // Arrange
        Usuario ana = Usuario.builder().id(1L).email("ana@petsalud.cl").rol(Rol.CLIENTE).build();
        Mascota luna = Mascota.builder().id(10L).nombre("Luna").especie("Perro").propietario(ana).build();
        Cita cita = Cita.builder().id(100L).mascota(luna).motivo("Control").estado(Cita.AGENDADA).build();
        luna.setCitas(List.of(cita));

        // Act
        String salida = json.writeValueAsString(cita);

        // Assert
        assertTrue(salida.contains("\"mascota\":{\"id\":10"));
        assertFalse(salida.contains("\"citas\""));
    }
}
