package com.tracker.service;

import com.tracker.dao.NotaDAO;
import com.tracker.dao.OfertaDAO;
import com.tracker.db.GestorJpa;
import com.tracker.model.Nota;
import com.tracker.model.Oferta;

import java.time.LocalDateTime;
import java.util.List;

public class NotaService {

    public static final int LONGITUD_MAXIMA = 1000;

    private final GestorJpa jpa;
    private final NotaDAO notaDAO;
    private final OfertaDAO ofertaDAO;

    public NotaService(GestorJpa jpa, NotaDAO notaDAO, OfertaDAO ofertaDAO) {
        this.jpa = jpa;
        this.notaDAO = notaDAO;
        this.ofertaDAO = ofertaDAO;
    }

    public List<Nota> listarPorOferta(int idOferta) {
        return jpa.consultar(em -> notaDAO.listarPorOferta(em, idOferta));
    }

    public Nota crear(int idOferta, String texto) {
        String limpio = validar(texto);
        return jpa.enTransaccion(em -> {
            Oferta oferta = ofertaDAO.buscarPorId(em, idOferta)
                    .orElseThrow(() -> new ValidacionException("La oferta ya no existe"));
            Nota nota = new Nota(limpio, LocalDateTime.now().withNano(0));
            oferta.addNota(nota);
            notaDAO.insertar(em, nota);
            return nota;
        });
    }

    public void editar(int id, String texto) {
        String limpio = validar(texto);
        jpa.enTransaccion(em -> {
            notaDAO.buscarPorId(em, id)
                    .orElseThrow(() -> new ValidacionException("La nota ya no existe"))
                    .setTexto(limpio);
            return null;
        });
    }

    public void borrar(int id) {
        jpa.enTransaccion(em -> {
            Nota nota = notaDAO.buscarPorId(em, id)
                    .orElseThrow(() -> new ValidacionException("La nota ya no existe"));
            nota.getOferta().getNotas().remove(nota);
            notaDAO.borrar(em, nota);
            return null;
        });
    }

    static String validar(String texto) {
        if (Validaciones.estaVacio(texto)) {
            throw new ValidacionException("La nota no puede estar vacía");
        }
        String limpio = texto.trim();
        if (limpio.length() > LONGITUD_MAXIMA) {
            throw new ValidacionException("La nota no puede superar los " + LONGITUD_MAXIMA + " caracteres");
        }
        return limpio;
    }
}
