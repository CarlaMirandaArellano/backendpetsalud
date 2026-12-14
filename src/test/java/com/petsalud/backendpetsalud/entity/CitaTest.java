package com.petsalud.backendpetsalud.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de la entidad Cita.
 * - "Transiciones de estado": pruebas de comportamiento (reglas de negocio de la entidad).
 * - Las pruebas de construcción y relaciones son complementarias: verifican estructura,
 *   no lógica; la lógica de agendamiento se prueba en CitaServiceImplTest.
 */
@DisplayName("Entidad Cita")
class CitaTest {

    private Usuario propietario;
    private Usuario veterinario;
    private Mascota mascota;

    @BeforeEach
    void setUp() {
        propietario = Usuario.builder().id(1L).email("ana@petsalud.cl")
                .nombre("Ana").rol(Rol.CLIENTE).build();
        veterinario = Usuario.builder().id(2L).email("dr.soto@petsalud.cl")
                .nombre("Pedro").rol(Rol.VETERINARIO).build();
        mascota = Mascota.builder().id(10L).nombre("Firulais").especie("Perro")
                .propietario(propietario).build();
    }

    @Test
    @DisplayName("Se construye una cita con sus datos y relaciones")
    void construyeCitaConRelaciones() {
        // Arrange
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 1, 10, 30);

        // Act
        Cita cita = Cita.builder()
                .id(100L).fechaHora(fecha).estado("Agendada").motivo("Control")
                .mascota(mascota).veterinario(veterinario)
                .build();

        // Assert
        assertEquals(fecha, cita.getFechaHora());
        assertEquals("Agendada", cita.getEstado());
        assertEquals("Control", cita.getMotivo());
        assertSame(mascota, cita.getMascota());
        assertSame(veterinario, cita.getVeterinario());
    }

    @Test
    @DisplayName("El veterinario de la cita tiene rol VETERINARIO y es distinto del propietario")
    void veterinarioTieneRolVeterinarioYEsDistintoDelPropietario() {
        // Act
        Cita cita = Cita.builder().mascota(mascota).veterinario(veterinario).build();

        // Assert
        assertEquals(Rol.VETERINARIO, cita.getVeterinario().getRol());
        assertNotEquals(cita.getMascota().getPropietario(), cita.getVeterinario());
    }

    @Test
    @DisplayName("La mascota de la cita tiene un propietario CLIENTE")
    void mascotaDeLaCitaTienePropietarioCliente() {
        // Act
        Cita cita = Cita.builder().mascota(mascota).veterinario(veterinario).build();

        // Assert
        assertNotNull(cita.getMascota().getPropietario());
        assertEquals(Rol.CLIENTE, cita.getMascota().getPropietario().getRol());
    }

    @Nested
    @DisplayName("Transiciones de estado")
    class TransicionesDeEstado {

        private Cita citaAgendada() {
            return Cita.builder().id(100L).estado(Cita.AGENDADA)
                    .mascota(mascota).veterinario(veterinario).build();
        }

        @Test
        @DisplayName("Una cita Agendada se puede cancelar")
        void citaAgendadaSePuedeCancelar() {
            // Arrange
            Cita cita = citaAgendada();

            // Act
            cita.cancelar();

            // Assert
            assertEquals(Cita.CANCELADA, cita.getEstado());
        }

        @Test
        @DisplayName("Una cita Agendada se puede completar")
        void citaAgendadaSePuedeCompletar() {
            // Arrange
            Cita cita = citaAgendada();

            // Act
            cita.completar();

            // Assert
            assertEquals(Cita.COMPLETADA, cita.getEstado());
        }

        @ParameterizedTest(name = "estado actual = {0}")
        @ValueSource(strings = {"Cancelada", "Completada"})
        @DisplayName("No se puede cancelar una cita que ya no está Agendada")
        void noCancelaCitaQueNoEstaAgendada(String estadoActual) {
            // Arrange
            Cita cita = Cita.builder().estado(estadoActual).build();

            // Act + Assert
            IllegalStateException ex = assertThrows(IllegalStateException.class, cita::cancelar);
            assertTrue(ex.getMessage().contains("cancelar"));
            assertEquals(estadoActual, cita.getEstado());
        }

        @ParameterizedTest(name = "estado actual = {0}")
        @ValueSource(strings = {"Cancelada", "Completada"})
        @DisplayName("No se puede completar una cita que ya no está Agendada")
        void noCompletaCitaQueNoEstaAgendada(String estadoActual) {
            // Arrange
            Cita cita = Cita.builder().estado(estadoActual).build();

            // Act + Assert
            IllegalStateException ex = assertThrows(IllegalStateException.class, cita::completar);
            assertTrue(ex.getMessage().contains("completar"));
            assertEquals(estadoActual, cita.getEstado());
        }

        @Test
        @DisplayName("Una cita sin estado no puede cambiar de estado")
        void citaSinEstadoNoCambia() {
            // Arrange
            Cita cita = Cita.builder().build();

            // Act + Assert
            assertThrows(IllegalStateException.class, cita::cancelar);
            assertThrows(IllegalStateException.class, cita::completar);
        }
    }
}
