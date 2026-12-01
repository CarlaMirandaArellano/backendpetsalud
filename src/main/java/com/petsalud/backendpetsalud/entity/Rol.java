package com.petsalud.backendpetsalud.entity;

/**
 * Roles del sistema.
 * CLIENTE: dueños de mascotas, solo acceden a sus propios recursos.
 * EMPLEADO: personal de atención (recepción, ventas); consulta información clínica pero no la registra.
 * VETERINARIO: atiende las citas y registra los expedientes médicos.
 * GERENTE: administración de la clínica (equivale al perfil "administrador" del caso), acceso completo.
 */
public enum Rol {
    CLIENTE,
    EMPLEADO,
    VETERINARIO,
    GERENTE;

    /** Nombre de la autoridad que usa Spring Security (prefijo ROLE_ requerido por hasRole). */
    public String authority() {
        return "ROLE_" + name();
    }
}
