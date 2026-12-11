package com.tracker.service;

import com.tracker.db.GestorJpa;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.util.Map;
import java.util.UUID;

abstract class BaseDatosPrueba {

    protected GestorJpa jpa;
    protected EmpresaService empresas;
    protected OfertaService ofertas;
    protected EntrevistaService entrevistas;
    protected ContactoService contactos;
    protected NotaService notas;
    protected EstadisticasService estadisticas;

    @BeforeEach
    void crearBaseDatos() {
        jpa = new GestorJpa(Map.of(
                "jakarta.persistence.jdbc.driver", "org.h2.Driver",
                "jakarta.persistence.jdbc.url", "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1",
                "jakarta.persistence.jdbc.user", "sa",
                "jakarta.persistence.jdbc.password", "",
                "hibernate.hbm2ddl.auto", "create-drop"));
        Servicios.inicializar(jpa);
        empresas = Servicios.empresas();
        ofertas = Servicios.ofertas();
        entrevistas = Servicios.entrevistas();
        contactos = Servicios.contactos();
        notas = Servicios.notas();
        estadisticas = Servicios.estadisticas();
    }

    @AfterEach
    void cerrarBaseDatos() {
        jpa.close();
    }
}
