package com.tracker.service;

import com.tracker.dao.ContactoDAO;
import com.tracker.dao.EmpresaDAO;
import com.tracker.dao.EntrevistaDAO;
import com.tracker.dao.EstadisticasDAO;
import com.tracker.dao.NotaDAO;
import com.tracker.dao.OfertaDAO;
import com.tracker.db.GestorJpa;

public final class Servicios {

    private static GestorJpa jpa;
    private static EmpresaService empresas;
    private static OfertaService ofertas;
    private static EntrevistaService entrevistas;
    private static ContactoService contactos;
    private static NotaService notas;
    private static EstadisticasService estadisticas;

    private Servicios() {
    }

    public static void inicializar(GestorJpa gestor) {
        jpa = gestor;
        EmpresaDAO empresaDAO = new EmpresaDAO();
        OfertaDAO ofertaDAO = new OfertaDAO();
        EntrevistaDAO entrevistaDAO = new EntrevistaDAO();
        empresas = new EmpresaService(gestor, empresaDAO, ofertaDAO);
        ofertas = new OfertaService(gestor, ofertaDAO, empresaDAO);
        entrevistas = new EntrevistaService(gestor, entrevistaDAO, ofertaDAO);
        contactos = new ContactoService(gestor, new ContactoDAO(), empresaDAO);
        notas = new NotaService(gestor, new NotaDAO(), ofertaDAO);
        estadisticas = new EstadisticasService(gestor, new EstadisticasDAO());
    }

    public static void cerrar() {
        if (jpa != null) {
            jpa.close();
        }
    }

    public static EmpresaService empresas() {
        return empresas;
    }

    public static OfertaService ofertas() {
        return ofertas;
    }

    public static EntrevistaService entrevistas() {
        return entrevistas;
    }

    public static ContactoService contactos() {
        return contactos;
    }

    public static NotaService notas() {
        return notas;
    }

    public static EstadisticasService estadisticas() {
        return estadisticas;
    }
}
