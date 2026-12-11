package com.tracker.dao;

import com.tracker.model.Empresa;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class EmpresaDAO {

    public List<Empresa> listar(EntityManager em) {
        return em.createQuery("from Empresa e order by e.nombre", Empresa.class).getResultList();
    }

    public List<Empresa> buscar(EntityManager em, String texto) {
        return em.createQuery("""
                        from Empresa e
                        where lower(e.nombre) like :texto or lower(coalesce(e.sector, '')) like :texto
                        order by e.nombre""", Empresa.class)
                .setParameter("texto", "%" + texto.toLowerCase() + "%")
                .getResultList();
    }

    public Optional<Empresa> buscarPorId(EntityManager em, int id) {
        return Optional.ofNullable(em.find(Empresa.class, id));
    }

    public Optional<Empresa> buscarPorNombre(EntityManager em, String nombre) {
        return em.createQuery("from Empresa e where lower(e.nombre) = :nombre", Empresa.class)
                .setParameter("nombre", nombre.trim().toLowerCase())
                .getResultStream()
                .findFirst();
    }

    public void insertar(EntityManager em, Empresa empresa) {
        em.persist(empresa);
    }

    public Empresa actualizar(EntityManager em, Empresa empresa) {
        return em.merge(empresa);
    }

    public void borrar(EntityManager em, Empresa empresa) {
        em.remove(empresa);
    }
}
