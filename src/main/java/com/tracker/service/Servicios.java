package com.tracker.service;

import com.tracker.dao.EmpresaDAO;
import com.tracker.dao.EntrevistaDAO;
import com.tracker.dao.OfertaDAO;
import com.tracker.db.ProveedorConexion;

public final class Servicios {

    private static EmpresaService empresas;
    private static OfertaService ofertas;
    private static EntrevistaService entrevistas;

    private Servicios() {
    }

    public static void inicializar(ProveedorConexion proveedor) {
        GestorTransacciones tx = new GestorTransacciones(proveedor);
        EmpresaDAO empresaDAO = new EmpresaDAO();
        OfertaDAO ofertaDAO = new OfertaDAO();
        EntrevistaDAO entrevistaDAO = new EntrevistaDAO();
        empresas = new EmpresaService(tx, empresaDAO, ofertaDAO, entrevistaDAO);
        ofertas = new OfertaService(tx, ofertaDAO, empresaDAO, entrevistaDAO);
        entrevistas = new EntrevistaService(tx, entrevistaDAO, ofertaDAO);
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
