package com.petsalud.backendpetsalud.repository;

import com.petsalud.backendpetsalud.entity.Cita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Long> {
    List<Cita> findByMascotaId(Long mascotaId);
    List<Cita> findByVeterinarioId(Long veterinarioId);
    List<Cita> findByFechaHoraBetween(LocalDateTime inicio, LocalDateTime fin);

    /**
     * Indica si el veterinario ya tiene una cita en esa fecha y hora cuyo estado sea distinto
     * del indicado (se usa con "Cancelada" para que las citas canceladas liberen el horario).
     * La búsqueda la resuelve la base de datos y devuelve solo un booleano.
     */
    boolean existsByVeterinarioIdAndFechaHoraAndEstadoNotIgnoreCase(Long veterinarioId, LocalDateTime fechaHora, String estado);
}
