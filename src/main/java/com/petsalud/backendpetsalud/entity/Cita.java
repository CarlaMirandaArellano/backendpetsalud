package com.petsalud.backendpetsalud.entity;


import org.springframework.hateoas.server.core.Relation;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "citas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Relation(collectionRelation = "citas", itemRelation = "cita")
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime fechaHora;

    private String estado; // Ejemplos: "Agendada", "Cancelada", "Completada"

    private String motivo;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "mascota_id")
    private Mascota mascota;

    @ManyToOne
    @JoinColumn(name = "veterinario_id")
    private Usuario veterinario;

    public static final String AGENDADA = "Agendada";
    public static final String CANCELADA = "Cancelada";
    public static final String COMPLETADA = "Completada";

    /** Cancela la cita. Solo una cita Agendada puede cancelarse. */
    public void cancelar() {
        validarQueEstaAgendada("cancelar");
        this.estado = CANCELADA;
    }

    /** Marca la cita como atendida. Solo una cita Agendada puede completarse. */
    public void completar() {
        validarQueEstaAgendada("completar");
        this.estado = COMPLETADA;
    }

    private void validarQueEstaAgendada(String accion) {
        if (!AGENDADA.equalsIgnoreCase(this.estado)) {
            throw new IllegalStateException(
                    "No se puede " + accion + " una cita en estado " + this.estado + "; debe estar Agendada");
        }
    }
}
