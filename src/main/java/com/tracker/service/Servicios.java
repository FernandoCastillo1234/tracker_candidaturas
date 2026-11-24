package com.tracker.service;

import com.tracker.dao.EmpresaDAO;
import com.tracker.dao.EntrevistaDAO;
import com.tracker.dao.OfertaDAO;
import com.tracker.db.ProveedorConexion;

/**
 * Punto único de acceso a los servicios desde los controladores. Se inicializa
 * una vez al arrancar la aplicación con el proveedor de conexiones configurado.
 */
public final class Servicios {

    private static EmpresaService empresas;
    private static OfertaService ofertas;
    private static EntrevistaService entrevistas;

    private Servicios() {
    }

    /**
     * Crea los servicios compartiendo DAOs y gestor de transacciones.
     *
     * @param proveedor origen de las conexiones
     */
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
