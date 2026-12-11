package com.tracker.db;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import jakarta.persistence.PersistenceException;

import java.util.Map;
import java.util.function.Function;

public class GestorJpa implements AutoCloseable {

    public static final String UNIDAD = "tracker";

    private final EntityManagerFactory emf;

    public GestorJpa(Map<String, Object> propiedades) {
        try {
            this.emf = Persistence.createEntityManagerFactory(UNIDAD, propiedades);
        } catch (PersistenceException e) {
            throw new DatosException("No se pudo conectar con la base de datos: " + causa(e), e);
        }
    }

    public <T> T consultar(Function<EntityManager, T> operacion) {
        try (EntityManager em = emf.createEntityManager()) {
            return operacion.apply(em);
        } catch (PersistenceException e) {
            throw new DatosException("Error al consultar la base de datos: " + causa(e), e);
        }
    }

    public <T> T enTransaccion(Function<EntityManager, T> operacion) {
        try (EntityManager em = emf.createEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            try {
                T resultado = operacion.apply(em);
                tx.commit();
                return resultado;
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        } catch (PersistenceException e) {
            throw new DatosException("Error al guardar en la base de datos: " + causa(e), e);
        }
    }

    @Override
    public void close() {
        if (emf.isOpen()) {
            emf.close();
        }
    }

    private static String causa(Throwable e) {
        Throwable raiz = e;
        while (raiz.getCause() != null && raiz.getCause() != raiz) {
            raiz = raiz.getCause();
        }
        return raiz.getMessage();
    }
}
