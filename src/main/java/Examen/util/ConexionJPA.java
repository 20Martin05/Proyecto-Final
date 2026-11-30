package Examen.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public final class ConexionJPA {
    private static final String UNIDAD_PERSISTENCIA = "Proyecto Gestion de Contactos";
    private static EntityManagerFactory factory;

    private ConexionJPA() {
    }

    public static synchronized EntityManager crearEntityManager() {
        if (factory == null || !factory.isOpen()) {
            factory = Persistence.createEntityManagerFactory(UNIDAD_PERSISTENCIA);
        }
        return factory.createEntityManager();
    }

    public static synchronized void cerrar() {
        if (factory != null && factory.isOpen()) {
            factory.close();
        }
    }
}
