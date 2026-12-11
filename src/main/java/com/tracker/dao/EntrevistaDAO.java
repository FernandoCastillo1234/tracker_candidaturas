package com.tracker.dao;

import com.tracker.model.Entrevista;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class EntrevistaDAO {

    public List<Entrevista> listarPorOferta(EntityManager em, int idOferta) {
        return em.createQuery("from Entrevista e where e.oferta.id = :id order by e.fecha desc, e.id desc", Entrevista.class)
                .setParameter("id", idOferta)
                .getResultList();
    }

    public Optional<Entrevista> buscarPorId(EntityManager em, int id) {
        return Optional.ofNullable(em.find(Entrevista.class, id));
    }

    public void insertar(EntityManager em, Entrevista entrevista) {
        em.persist(entrevista);
    }

    public void borrar(EntityManager em, Entrevista entrevista) {
        em.remove(entrevista);
    }
}
