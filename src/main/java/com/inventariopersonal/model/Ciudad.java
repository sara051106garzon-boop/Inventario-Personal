package com.inventariopersonal.model;

/**
 * Ciudades de ejemplo disponibles en el formulario.
 * Se guardan en la base de datos por su nombre (BOGOTA, MEDELLIN, ...).
 */
public enum Ciudad {

    BOGOTA("Bogotá"),
    MEDELLIN("Medellín"),
    CALI("Cali"),
    BARRANQUILLA("Barranquilla"),
    CARTAGENA("Cartagena"),
    BUCARAMANGA("Bucaramanga"),
    PEREIRA("Pereira"),
    MANIZALES("Manizales"),
    CUCUTA("Cúcuta"),
    SANTA_MARTA("Santa Marta");

    private final String nombre;

    Ciudad(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }
}
