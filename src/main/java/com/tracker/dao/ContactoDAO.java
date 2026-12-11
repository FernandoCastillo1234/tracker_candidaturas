package com.tracker.dao;

import com.tracker.model.Contacto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

public class ContactoDAO {

    public List<Contacto> buscar(EntityManager em, String texto, Integer idEmpresa) {
        StringBuilder hql = new StringBuilder("select c from Contacto c join fetch c.empresa e where 1 = 1");
        boolean conTexto = texto != null && !texto.isBlank();
        if (conTexto) {
            hql.append(" and (lower(c.nombre) like :texto or lower(coalesce(c.cargo, '')) like :texto")
                    .append(" or lower(coalesce(c.email, '')) like :texto)");
        }
        if (idEmpresa != null) {
            hql.append(" and e.id = :idEmpresa");
        }
        hql.append(" order by e.nombre, c.nombre");
        TypedQuery<Contacto> consulta = em.createQuery(hql.toString(), Contacto.class);
        if (conTexto) {
            consulta.setParameter("texto", "%" + texto.trim().toLowerCase() + "%");
        }
        if (idEmpresa != null) {
            consulta.setParameter("idEmpresa", idEmpresa);
        }
        return consulta.getResultList();
    }

    public Optional<Contacto> buscarPorId(EntityManager em, int id) {
        return Optional.ofNullable(em.find(Contacto.class, id));
    }

    public void insertar(EntityManager em, Contacto contacto) {
        em.persist(contacto);
    }

    public void borrar(EntityManager em, Contacto contacto) {
        em.remove(contacto);
    }
}
