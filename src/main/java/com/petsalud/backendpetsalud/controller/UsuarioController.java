package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
import com.petsalud.backendpetsalud.dto.CambioRolRequest;
import com.petsalud.backendpetsalud.dto.UsuarioResponse;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.security.ResourceAccessGuard;
import com.petsalud.backendpetsalud.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import com.petsalud.backendpetsalud.hateoas.UsuarioModelAssembler;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "Consulta y administración de cuentas de usuario.")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
        @ApiResponse(responseCode = "401", ref = "#/components/responses/NoAutenticado"),
        @ApiResponse(responseCode = "403", ref = "#/components/responses/SinPermiso")
})
public class UsuarioController {

    @Autowired
    private UsuarioModelAssembler assembler;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ResourceAccessGuard accessGuard;

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'GERENTE')")
    @Operation(summary = "Obtener usuario", description = "CLIENTE puede consultar su propio perfil; GERENTE puede consultar cualquier usuario.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Perfil encontrado."),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/NoEncontrado")
    })
    public ResponseEntity<EntityModel<UsuarioResponse>> obtenerUsuarioPorId(@Parameter(description = "Identificador del usuario.", example = "1") @PathVariable Long id) {
        accessGuard.requireUserAccess(id);
        return usuarioService.obtenerUsuarioPorId(id)
                .map(UsuarioResponse::from)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'GERENTE')")
    @Operation(summary = "Actualizar usuario", description = "Actualiza el perfil propio de CLIENTE o un perfil administrado por GERENTE.")
    @ApiResponse(responseCode = "200", description = "Perfil actualizado.")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/SolicitudInvalida")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NoEncontrado")
    public ResponseEntity<EntityModel<UsuarioResponse>> actualizarUsuario(
            @Parameter(description = "Identificador del usuario.", example = "1") @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos del usuario. La contraseña no se devuelve en las respuestas.",
                    content = @Content(examples = @ExampleObject(value = "{\"email\":\"ana@petsalud.cl\",\"nombre\":\"Ana\",\"apellido\":\"Pérez\",\"telefono\":\"912345678\",\"direccion\":\"Calle 123\"}"))
            )
            @RequestBody Usuario usuario) {
        accessGuard.requireUserAccess(id);
        Usuario usuarioActualizado = usuarioService.actualizarUsuario(id, usuario);
        return ResponseEntity.ok(assembler.toModel(UsuarioResponse.from(usuarioActualizado)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('GERENTE')")
    @Operation(summary = "Eliminar usuario", description = "Elimina una cuenta. Disponible únicamente para GERENTE.")
    @ApiResponse(responseCode = "204", description = "Usuario eliminado.")
    public ResponseEntity<Void> eliminarUsuario(@Parameter(description = "Identificador del usuario.", example = "1") @PathVariable Long id) {
        usuarioService.eliminarUsuario(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @PreAuthorize("hasRole('GERENTE')")
    @Operation(summary = "Listar usuarios", description = "Devuelve los perfiles registrados. Disponible únicamente para GERENTE.")
    @ApiResponse(responseCode = "200", description = "Listado de usuarios.")
    public ResponseEntity<CollectionModel<EntityModel<UsuarioResponse>>> listarUsuarios() {
        List<Usuario> usuarios = usuarioService.listarUsuarios();
        return ResponseEntity.ok(assembler.toCollectionModel(usuarios.stream().map(UsuarioResponse::from).toList())
                .add(linkTo(methodOn(UsuarioController.class).listarUsuarios()).withSelfRel()));
    }

    /** Solo GERENTE puede asignar roles (por ejemplo, dar de alta a un EMPLEADO). */
    @PutMapping("/{id}/rol")
    @PreAuthorize("hasRole('GERENTE')")
    @Operation(summary = "Cambiar rol", description = "Asigna un rol a una cuenta. Disponible únicamente para GERENTE.")
    @ApiResponse(responseCode = "200", description = "Rol actualizado.")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/SolicitudInvalida")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NoEncontrado")
    public ResponseEntity<EntityModel<UsuarioResponse>> cambiarRol(
            @Parameter(description = "Identificador del usuario.", example = "1") @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Rol nuevo: CLIENTE, EMPLEADO, VETERINARIO o GERENTE.",
                    content = @Content(examples = @ExampleObject(value = "{\"rol\":\"VETERINARIO\"}"))
            )
            @RequestBody CambioRolRequest request) {
        Usuario actualizado = usuarioService.cambiarRol(id, request.rol());
        return ResponseEntity.ok(assembler.toModel(UsuarioResponse.from(actualizado)));
    }
}
