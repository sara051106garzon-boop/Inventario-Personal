package com.inventariopersonal.model;

/**
 * Estado en el que se puede encontrar una persona dentro de la empresa.
 */
public enum EstadoPersona {

    ACTIVA("Activa", "success"),
    INACTIVA("Inactiva", "danger");

    private final String etiqueta;
    private final String severidad;

    EstadoPersona(String etiqueta, String severidad) {
        this.etiqueta = etiqueta;
        this.severidad = severidad;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getSeveridad() {
        return severidad;
    }
}
