package com.petsalud.backendpetsalud.entity;

/**
 * Roles del sistema.
 * CLIENTE: dueños de mascotas, solo acceden a sus propios recursos.
 * EMPLEADO: personal de atención y ventas.
 * VETERINARIO: profesionales clínicos que atienden citas y gestionan expedientes médicos.
 * GERENTE: administración de la clínica, acceso completo.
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
