package com.tracker.service;

import com.tracker.dao.EntrevistaDAO;
import com.tracker.dao.OfertaDAO;
import com.tracker.model.Entrevista;
import com.tracker.model.EstadoOferta;
import com.tracker.model.Oferta;

import java.util.ArrayList;
import java.util.List;

public class EntrevistaService {

    private final GestorTransacciones tx;
    private final EntrevistaDAO entrevistaDAO;
    private final OfertaDAO ofertaDAO;

    public EntrevistaService(GestorTransacciones tx, EntrevistaDAO entrevistaDAO, OfertaDAO ofertaDAO) {
        this.tx = tx;
        this.entrevistaDAO = entrevistaDAO;
        this.ofertaDAO = ofertaDAO;
    }

    public List<Entrevista> listarPorOferta(int idOferta) {
        return tx.consultar(con -> entrevistaDAO.listarPorOferta(con, idOferta));
    }

    public void guardar(Entrevista entrevista) {
        validar(entrevista);
        tx.enTransaccion(con -> {
            Oferta oferta = ofertaDAO.buscarPorId(con, entrevista.getIdOferta())
                    .orElseThrow(() -> new ValidacionException("La oferta ya no existe"));
            if (entrevista.getId() == 0) {
                entrevistaDAO.insertar(con, entrevista);
                if (oferta.getEstado() == EstadoOferta.PENDIENTE) {
                    ofertaDAO.actualizarEstado(con, oferta.getId(), EstadoOferta.ENTREVISTA);
                }
            } else if (!entrevistaDAO.actualizar(con, entrevista)) {
                throw new ValidacionException("La entrevista ya no existe");
            }
            return null;
        });
    }

    public void borrar(int id) {
        tx.enTransaccion(con -> {
            if (!entrevistaDAO.borrar(con, id)) {
                throw new ValidacionException("La entrevista ya no existe");
            }
            return null;
        });
    }

    static void validar(Entrevista entrevista) {
        List<String> errores = new ArrayList<>();
        if (entrevista.getIdOferta() == 0) {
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
