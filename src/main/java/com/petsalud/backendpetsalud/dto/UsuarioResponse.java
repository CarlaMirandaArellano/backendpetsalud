package com.petsalud.backendpetsalud.dto;

import org.springframework.hateoas.server.core.Relation;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Perfil público de usuario; no incluye la contraseña.")
@Relation(collectionRelation = "usuarios", itemRelation = "usuario")
public record UsuarioResponse(
        Long id,
        String email,
        String nombre,
        String apellido,
        String telefono,
        String direccion,
        Rol rol
) {
    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getEmail(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getTelefono(),
                usuario.getDireccion(),
                usuario.getRol()
        );
    }
}
