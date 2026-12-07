package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.security.ResourceAccessGuard;
import com.petsalud.backendpetsalud.service.MascotaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/mascotas")
@Tag(name = "Mascotas", description = "Gestión de mascotas y consulta de sus perfiles.")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
        @ApiResponse(responseCode = "400", description = "Datos inválidos o regla de negocio incumplida."),
        @ApiResponse(responseCode = "401", description = "Falta un token JWT válido."),
        @ApiResponse(responseCode = "403", description = "El usuario no tiene acceso a esta mascota.")
})
public class MascotaController {

    @Autowired
    private MascotaService mascotaService;

    @Autowired
    private ResourceAccessGuard accessGuard;

    @PostMapping("/propietario/{propietarioId}")
<<<<<<< Updated upstream
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'GERENTE')")
    @Operation(summary = "Registrar mascota", description = "Crea una mascota asociada al propietario indicado. Para CLIENTE, se usa automáticamente su propio identificador.")
    @ApiResponse(responseCode = "200", description = "Mascota creada.")
    @ApiResponse (responseCode = "400", description = "Datos inválidos o regla de negocio incumplida.")
=======
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'VETERINARIO', 'GERENTE')")
    @Operation(summary = "Registrar mascota", description = "Crea una mascota asociada al propietario indicado. Para CLIENTE, se usa automáticamente su propio identificador.")
    @ApiResponse(responseCode = "200", description = "Mascota creada.")
>>>>>>> Stashed changes
    public ResponseEntity<Mascota> registrarMascota(
            @Parameter(description = "Identificador del propietario.", example = "1") @PathVariable Long propietarioId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos de la mascota que se registrará.",
                    content = @Content(examples = @ExampleObject(value = "{\"nombre\":\"Luna\",\"especie\":\"Perro\",\"raza\":\"Mestiza\",\"fechaNacimiento\":\"2021-06-15\",\"sexo\":\"Hembra\"}"))
            )
            @RequestBody Mascota mascota) {
        Long ownerId = accessGuard.isCliente() ? accessGuard.currentUserId() : propietarioId;
        mascota.setId(null);
        mascota.setCitas(null);
        mascota.setExpedientesMedicos(null);
        Mascota nuevaMascota = mascotaService.registrarMascota(mascota, ownerId);
        return ResponseEntity.ok(nuevaMascota);
    }

    @GetMapping("/{id}")
<<<<<<< Updated upstream
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'GERENTE')")
=======
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'VETERINARIO', 'GERENTE')")
>>>>>>> Stashed changes
    @Operation(summary = "Obtener mascota", description = "Busca una mascota por identificador, respetando el acceso de su propietario.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mascota encontrada."),
            @ApiResponse(responseCode = "404", description = "No existe una mascota con ese identificador.")
    })
    public ResponseEntity<Mascota> obtenerMascotaPorId(@Parameter(description = "Identificador de la mascota.", example = "1") @PathVariable Long id) {
        accessGuard.requireMascotaAccess(id);
        return mascotaService.obtenerMascotaPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
<<<<<<< Updated upstream
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'GERENTE')")
    @Operation(summary = "Actualizar mascota", description = "Actualiza los datos de una mascota accesible para el usuario autenticado.")
    @ApiResponse(responseCode = "200", description = "Mascota actualizada.")
    @ApiResponse (responseCode = "400", description = "Datos inválidos o regla de negocio incumplida.")
    @ApiResponse (responseCode = "404", description = "No existe una mascota con ese identificador.")
=======
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'VETERINARIO', 'GERENTE')")
    @Operation(summary = "Actualizar mascota", description = "Actualiza los datos de una mascota accesible para el usuario autenticado.")
    @ApiResponse(responseCode = "200", description = "Mascota actualizada.")
>>>>>>> Stashed changes
    public ResponseEntity<Mascota> actualizarMascota(
            @Parameter(description = "Identificador de la mascota.", example = "1") @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Datos actualizados de la mascota.")
            @RequestBody Mascota mascota) {
        accessGuard.requireMascotaAccess(id);
        Mascota mascotaActualizada = mascotaService.actualizarMascota(id, mascota);
        return ResponseEntity.ok(mascotaActualizada);
    }

    @DeleteMapping("/{id}")
<<<<<<< Updated upstream
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'GERENTE')")
    @Operation(summary = "Eliminar mascota", description = "Elimina una mascota accesible para el usuario autenticado.")
    @ApiResponse(responseCode = "204", description = "Mascota eliminada.")
    @ApiResponse (responseCode = "404", description = "No existe una mascota con ese identificador.")
=======
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'VETERINARIO', 'GERENTE')")
    @Operation(summary = "Eliminar mascota", description = "Elimina una mascota accesible para el usuario autenticado.")
    @ApiResponse(responseCode = "204", description = "Mascota eliminada.")
>>>>>>> Stashed changes
    public ResponseEntity<Void> eliminarMascota(@Parameter(description = "Identificador de la mascota.", example = "1") @PathVariable Long id) {
        accessGuard.requireMascotaAccess(id);
        mascotaService.eliminarMascota(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/propietario/{propietarioId}")
<<<<<<< Updated upstream
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'GERENTE')")
    @Operation(summary = "Listar mascotas por propietario", description = "CLIENTE recibe únicamente sus propias mascotas; EMPLEADO y GERENTE pueden consultar el identificador indicado.")
    @ApiResponse(responseCode = "200", description = "Listado de mascotas.")
    @ApiResponse (responseCode = "404", description = "No existe un propietario con ese identificador.")
=======
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'VETERINARIO', 'GERENTE')")
    @Operation(summary = "Listar mascotas por propietario", description = "CLIENTE recibe únicamente sus propias mascotas; personal veterinario, EMPLEADO y GERENTE pueden consultar el identificador indicado.")
    @ApiResponse(responseCode = "200", description = "Listado de mascotas.")
>>>>>>> Stashed changes
    public ResponseEntity<List<Mascota>> listarMascotasPorPropietario(@Parameter(description = "Identificador del propietario.", example = "1") @PathVariable Long propietarioId) {
        Long ownerId = accessGuard.isCliente() ? accessGuard.currentUserId() : propietarioId;
        List<Mascota> mascotas = mascotaService.listarMascotasPorPropietario(ownerId);
        return ResponseEntity.ok(mascotas);
    }
}
