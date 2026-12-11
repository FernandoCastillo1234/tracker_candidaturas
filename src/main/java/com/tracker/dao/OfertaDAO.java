package com.tracker.dao;

import com.tracker.model.FiltroOferta;
import com.tracker.model.Oferta;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Optional;

public class OfertaDAO {

    public List<Oferta> buscar(EntityManager em, FiltroOferta filtro) {
        StringBuilder hql = new StringBuilder("select o from Oferta o join fetch o.empresa e where 1 = 1");
        Map<String, Object> parametros = new HashMap<>();
        if (filtro.getTexto() != null && !filtro.getTexto().isBlank()) {
            hql.append(" and lower(o.titulo) like :texto");
            parametros.put("texto", "%" + filtro.getTexto().trim().toLowerCase() + "%");
        }
        if (filtro.getIdEmpresa() != null) {
            hql.append(" and e.id = :idEmpresa");
            parametros.put("idEmpresa", filtro.getIdEmpresa());
        }
        if (filtro.getEstado() != null) {
            hql.append(" and o.estado = :estado");
            parametros.put("estado", filtro.getEstado());
        }
        if (filtro.getSalarioMin() != null) {
            hql.append(" and o.salario >= :salarioMin");
            parametros.put("salarioMin", filtro.getSalarioMin());
        }
        if (filtro.getSalarioMax() != null) {
            hql.append(" and o.salario <= :salarioMax");
            parametros.put("salarioMax", filtro.getSalarioMax());
        }
        if (filtro.getFechaDesde() != null) {
            hql.append(" and o.fechaPostulacion >= :desde");
            parametros.put("desde", filtro.getFechaDesde());
        }
        if (filtro.getFechaHasta() != null) {
            hql.append(" and o.fechaPostulacion <= :hasta");
            parametros.put("hasta", filtro.getFechaHasta());
        }
        hql.append(" order by o.fechaPostulacion desc, o.id desc");
        TypedQuery<Oferta> consulta = em.createQuery(hql.toString(), Oferta.class);
        parametros.forEach(consulta::setParameter);
        return consulta.getResultList();
    }

    public Optional<Oferta> buscarPorId(EntityManager em, int id) {
        return em.createQuery("select o from Oferta o join fetch o.empresa where o.id = :id", Oferta.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst();
    }

    public boolean existe(EntityManager em, String titulo, int idEmpresa, LocalDate fecha) {
        return em.createQuery("""
                        select count(o) from Oferta o
                        where lower(o.titulo) = :titulo and o.empresa.id = :idEmpresa and o.fechaPostulacion = :fecha""",
                        Long.class)
                .setParameter("titulo", titulo.trim().toLowerCase())
                .setParameter("idEmpresa", idEmpresa)
                .setParameter("fecha", fecha)
                .getSingleResult() > 0;
    }

    public void insertar(EntityManager em, Oferta oferta) {
        em.persist(oferta);
    }

    public void borrar(EntityManager em, Oferta oferta) {
        em.remove(oferta);
    }
}
