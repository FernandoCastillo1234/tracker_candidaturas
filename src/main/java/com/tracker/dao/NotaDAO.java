package com.tracker.dao;

import com.tracker.model.Nota;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class NotaDAO {

    public List<Nota> listarPorOferta(EntityManager em, int idOferta) {
        return em.createQuery("from Nota n where n.oferta.id = :id order by n.fecha desc, n.id desc", Nota.class)
                .setParameter("id", idOferta)
                .getResultList();
    }

    public Optional<Nota> buscarPorId(EntityManager em, int id) {
        return Optional.ofNullable(em.find(Nota.class, id));
    }

    public void insertar(EntityManager em, Nota nota) {
        em.persist(nota);
    }

    public void borrar(EntityManager em, Nota nota) {
        em.remove(nota);
    }
}
