package com.tracker.service;

import com.tracker.db.InicializadorEsquema;
import com.tracker.db.ProveedorConexion;
import org.junit.jupiter.api.BeforeEach;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.UUID;

abstract class BaseDatosPrueba {

    protected ProveedorConexion proveedor;
    protected EmpresaService empresas;
    protected OfertaService ofertas;
    protected EntrevistaService entrevistas;

    @BeforeEach
    void crearBaseDatos() throws SQLException {
        String url = "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1";
        proveedor = () -> DriverManager.getConnection(url, "sa", "");
        InicializadorEsquema.ejecutar(proveedor);
        Servicios.inicializar(proveedor);
        empresas = Servicios.empresas();
        ofertas = Servicios.ofertas();
        entrevistas = Servicios.entrevistas();
    }
}
