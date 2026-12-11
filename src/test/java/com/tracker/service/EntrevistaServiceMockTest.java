package com.tracker.service;

import com.tracker.dao.EntrevistaDAO;
import com.tracker.dao.OfertaDAO;
import com.tracker.db.GestorJpa;
import com.tracker.model.Entrevista;
import com.tracker.model.EstadoOferta;
import com.tracker.model.Oferta;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntrevistaServiceMockTest {

    @Mock
    private GestorJpa jpa;
    @Mock
    private EntityManager em;
    @Mock
    private EntrevistaDAO entrevistaDAO;
    @Mock
    private OfertaDAO ofertaDAO;

    private EntrevistaService servicio;

    @BeforeEach
    void preparar() {
        servicio = new EntrevistaService(jpa, entrevistaDAO, ofertaDAO);
    }

    private void ejecutarTransaccionesReales() {
        when(jpa.enTransaccion(any())).thenAnswer(inv -> {
            Function<EntityManager, Object> operacion = inv.getArgument(0);
            return operacion.apply(em);
        });
    }

    @Test
    void nuevaEntrevistaCambiaOfertaPendienteAEntrevista() {
        ejecutarTransaccionesReales();
        Oferta oferta = oferta(EstadoOferta.PENDIENTE);
        when(ofertaDAO.buscarPorId(em, 7)).thenReturn(Optional.of(oferta));

        Entrevista entrevista = entrevista();
        servicio.guardar(7, entrevista);

        verify(entrevistaDAO).insertar(em, entrevista);
        assertEquals(EstadoOferta.ENTREVISTA, oferta.getEstado());
        assertTrue(oferta.getEntrevistas().contains(entrevista));
        assertEquals(oferta, entrevista.getOferta());
    }

    @Test
    void noCambiaElEstadoSiLaOfertaYaEstabaAceptada() {
        ejecutarTransaccionesReales();
        Oferta oferta = oferta(EstadoOferta.ACEPTADO);
        when(ofertaDAO.buscarPorId(em, 7)).thenReturn(Optional.of(oferta));

        servicio.guardar(7, entrevista());

        assertEquals(EstadoOferta.ACEPTADO, oferta.getEstado());
    }

    @Test
    void unErrorAlInsertarSePropagaAlLlamante() {
        ejecutarTransaccionesReales();
        when(ofertaDAO.buscarPorId(em, 7)).thenReturn(Optional.of(oferta(EstadoOferta.PENDIENTE)));
        doThrow(new PersistenceException("fallo simulado")).when(entrevistaDAO).insertar(any(), any());

        assertThrows(PersistenceException.class, () -> servicio.guardar(7, entrevista()));
    }

    @Test
    void unaEntrevistaInvalidaNoLlegaALaBaseDeDatos() {
        assertThrows(ValidacionException.class, () -> servicio.guardar(7, new Entrevista()));
        verifyNoInteractions(jpa, entrevistaDAO, ofertaDAO);
    }

    private static Entrevista entrevista() {
        Entrevista entrevista = new Entrevista();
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
