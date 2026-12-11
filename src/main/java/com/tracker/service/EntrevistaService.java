package com.tracker.service;

import com.tracker.dao.EntrevistaDAO;
import com.tracker.dao.OfertaDAO;
import com.tracker.db.GestorJpa;
import com.tracker.model.Entrevista;
import com.tracker.model.EstadoOferta;
import com.tracker.model.Oferta;

import java.util.ArrayList;
import java.util.List;

public class EntrevistaService {

    private final GestorJpa jpa;
    private final EntrevistaDAO entrevistaDAO;
    private final OfertaDAO ofertaDAO;

    public EntrevistaService(GestorJpa jpa, EntrevistaDAO entrevistaDAO, OfertaDAO ofertaDAO) {
        this.jpa = jpa;
        this.entrevistaDAO = entrevistaDAO;
        this.ofertaDAO = ofertaDAO;
    }

    public List<Entrevista> listarPorOferta(int idOferta) {
        return jpa.consultar(em -> entrevistaDAO.listarPorOferta(em, idOferta));
    }

    public void guardar(int idOferta, Entrevista entrevista) {
        validar(idOferta, entrevista);
        jpa.enTransaccion(em -> {
            Oferta oferta = ofertaDAO.buscarPorId(em, idOferta)
                    .orElseThrow(() -> new ValidacionException("La oferta ya no existe"));
            if (entrevista.getId() == 0) {
                oferta.addEntrevista(entrevista);
                entrevistaDAO.insertar(em, entrevista);
                if (oferta.getEstado() == EstadoOferta.PENDIENTE) {
                    oferta.setEstado(EstadoOferta.ENTREVISTA);
                }
            } else {
                Entrevista actual = entrevistaDAO.buscarPorId(em, entrevista.getId())
                        .orElseThrow(() -> new ValidacionException("La entrevista ya no existe"));
                actual.setFecha(entrevista.getFecha());
                actual.setTipo(entrevista.getTipo());
                actual.setResultado(entrevista.getResultado());
                actual.setNotas(entrevista.getNotas());
            }
            return null;
        });
    }

    public void borrar(int id) {
        jpa.enTransaccion(em -> {
            Entrevista entrevista = entrevistaDAO.buscarPorId(em, id)
                    .orElseThrow(() -> new ValidacionException("La entrevista ya no existe"));
            entrevista.getOferta().getEntrevistas().remove(entrevista);
            entrevistaDAO.borrar(em, entrevista);
            return null;
        });
    }

    static void validar(int idOferta, Entrevista entrevista) {
        List<String> errores = new ArrayList<>();
        if (idOferta == 0) {
            errores.add("La entrevista debe pertenecer a una oferta");
        }
        if (entrevista.getFecha() == null) {
            errores.add("La fecha es obligatoria");
        }
        if (entrevista.getTipo() == null || !Entrevista.TIPOS.contains(entrevista.getTipo())) {
            errores.add("Debes elegir un tipo: " + String.join(", ", Entrevista.TIPOS));
        }
        if (entrevista.getResultado() == null || !Entrevista.RESULTADOS.contains(entrevista.getResultado())) {
            errores.add("Debes elegir un resultado: " + String.join(", ", Entrevista.RESULTADOS));
        }
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
    }
}
