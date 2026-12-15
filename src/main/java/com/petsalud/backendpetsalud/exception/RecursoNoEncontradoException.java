package com.petsalud.backendpetsalud.exception;

/** Recurso inexistente: se responde 404 con ErrorResponse. */
public class RecursoNoEncontradoException extends IllegalArgumentException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
