package com.petsalud.backendpetsalud.hateoas;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Arrays;

/** Permite publicar solo los enlaces que el rol autenticado puede seguir (mismas reglas que @PreAuthorize). */
final class Roles {

    private Roles() {
    }

    static boolean tiene(String... roles) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream().anyMatch(autoridad ->
                Arrays.stream(roles).anyMatch(rol -> ("ROLE_" + rol).equals(autoridad.getAuthority())));
    }
}
