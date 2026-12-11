package com.tracker.dao;

import com.tracker.model.EstadoOferta;
import jakarta.persistence.EntityManager;

import java.util.List;

public class EstadisticasDAO {

    public List<Object[]> ofertasPorEmpresa(EntityManager em) {
        return em.createQuery("""
                        select e.nombre, count(o)
                        from Empresa e left join e.ofertas o
                        group by e.id, e.nombre
                        order by count(o) desc, e.nombre""", Object[].class)
                .getResultList();
    }

    public List<Object[]> ofertasPorEstado(EntityManager em) {
        return em.createQuery("""
                        select o.estado, count(o)
                        from Oferta o
                        group by o.estado""", Object[].class)
                .getResultList();
    }

    public long totalOfertas(EntityManager em) {
        return em.createQuery("select count(o) from Oferta o", Long.class).getSingleResult();
    }

    public long ofertasConEstado(EntityManager em, EstadoOferta estado) {
        return em.createQuery("select count(o) from Oferta o where o.estado = :estado", Long.class)
                .setParameter("estado", estado)
                .getSingleResult();
    }

    public List<Object[]> ofertasPorMes(EntityManager em) {
        return em.createQuery("""
                        select year(o.fechaPostulacion), month(o.fechaPostulacion), count(o)
                        from Oferta o
                        group by year(o.fechaPostulacion), month(o.fechaPostulacion)
                        order by year(o.fechaPostulacion), month(o.fechaPostulacion)""", Object[].class)
                .getResultList();
    }
}
