package com.tracker.service;

import com.tracker.dao.EmpresaDAO;
import com.tracker.dao.EntrevistaDAO;
import com.tracker.dao.OfertaDAO;
import com.tracker.db.GestorJpa;

public final class Servicios {

    private static GestorJpa jpa;
    private static EmpresaService empresas;
    private static OfertaService ofertas;
    private static EntrevistaService entrevistas;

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
}
