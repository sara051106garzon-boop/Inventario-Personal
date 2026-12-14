package com.inventariopersonal.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Crea una sola EntityManagerFactory para toda la aplicación.
 * La configuración de la conexión está en META-INF/persistence.xml.
 */
public final class JpaUtil {

    private static final EntityManagerFactory FABRICA =
            Persistence.createEntityManagerFactory("inventarioPersonalPU");

    private JpaUtil() {
    }

    public static EntityManager crearEntityManager() {
        return FABRICA.createEntityManager();
    }

    public static void cerrar() {
        if (FABRICA.isOpen()) {
            FABRICA.close();
        }
    }
}
