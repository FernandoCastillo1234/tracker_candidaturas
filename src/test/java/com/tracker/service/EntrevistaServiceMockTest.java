package com.tracker.service;

import com.tracker.dao.EntrevistaDAO;
import com.tracker.dao.OfertaDAO;
import com.tracker.db.DatosException;
import com.tracker.db.ProveedorConexion;
import com.tracker.model.Entrevista;
import com.tracker.model.EstadoOferta;
import com.tracker.model.Oferta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias de {@link EntrevistaService} simulando los DAOs y la conexión con Mockito.
 */
@ExtendWith(MockitoExtension.class)
class EntrevistaServiceMockTest {

    @Mock
    private ProveedorConexion proveedor;
    @Mock
    private Connection conexion;
    @Mock
    private EntrevistaDAO entrevistaDAO;
    @Mock
    private OfertaDAO ofertaDAO;

    private EntrevistaService servicio;

    @BeforeEach
    void preparar() {
        servicio = new EntrevistaService(new GestorTransacciones(proveedor), entrevistaDAO, ofertaDAO);
    }

    @Test
    void nuevaEntrevistaCambiaOfertaPendienteAEntrevistaYConfirma() throws SQLException {
        when(proveedor.getConexion()).thenReturn(conexion);
        when(ofertaDAO.buscarPorId(conexion, 7)).thenReturn(Optional.of(oferta(EstadoOferta.PENDIENTE)));

        servicio.guardar(entrevista());

        verify(entrevistaDAO).insertar(any(Connection.class), any(Entrevista.class));
        verify(ofertaDAO).actualizarEstado(conexion, 7, EstadoOferta.ENTREVISTA);
        verify(conexion).commit();
        verify(conexion, never()).rollback();
    }

    @Test
    void noCambiaElEstadoSiLaOfertaYaEstabaAceptada() throws SQLException {
        when(proveedor.getConexion()).thenReturn(conexion);
        when(ofertaDAO.buscarPorId(conexion, 7)).thenReturn(Optional.of(oferta(EstadoOferta.ACEPTADO)));

        servicio.guardar(entrevista());

        verify(ofertaDAO, never()).actualizarEstado(any(), any(Integer.class), any());
    }

    @Test
    void siFallaLaInsercionSeDeshaceLaTransaccion() throws SQLException {
        when(proveedor.getConexion()).thenReturn(conexion);
        when(ofertaDAO.buscarPorId(conexion, 7)).thenReturn(Optional.of(oferta(EstadoOferta.PENDIENTE)));
        doThrow(new SQLException("fallo simulado")).when(entrevistaDAO).insertar(any(), any());

        assertThrows(DatosException.class, () -> servicio.guardar(entrevista()));

        verify(conexion).rollback();
        verify(conexion, never()).commit();
    }

    @Test
    void unaEntrevistaInvalidaNoLlegaALaBaseDeDatos() {
        Entrevista invalida = new Entrevista();

        assertThrows(ValidacionException.class, () -> servicio.guardar(invalida));

        verifyNoInteractions(proveedor, entrevistaDAO, ofertaDAO);
    }

    private static Entrevista entrevista() {
        Entrevista entrevista = new Entrevista();
        entrevista.setIdOferta(7);
        entrevista.setFecha(LocalDate.of(2026, 10, 1));
        entrevista.setTipo("telefónica");
        return entrevista;
    }

    private static Oferta oferta(EstadoOferta estado) {
        Oferta oferta = new Oferta();
        oferta.setId(7);
        oferta.setEstado(estado);
        return oferta;
    }
}
