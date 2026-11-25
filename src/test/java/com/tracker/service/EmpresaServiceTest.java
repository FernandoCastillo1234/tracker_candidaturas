package com.tracker.service;

import com.tracker.model.Empresa;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de {@link EmpresaService} con H2 en memoria.
 */
class EmpresaServiceTest extends BaseDatosPrueba {

    @Test
    void guardaYActualizaUnaEmpresa() {
        Empresa empresa = new Empresa(0, "Indra", "Consultoría", "https://indra.es", LocalDate.of(2026, 1, 1));
        empresas.guardar(empresa);
        assertTrue(empresa.getId() > 0);

        empresa.setSector("Tecnología");
        empresas.guardar(empresa);

        assertEquals("Tecnología", empresas.buscarPorId(empresa.getId()).orElseThrow().getSector());
    }

    @Test
    void noPermiteNombresRepetidosSinDistinguirMayusculas() {
        empresas.guardar(new Empresa(0, "Indra", null, null, LocalDate.of(2026, 1, 1)));

        Empresa repetida = new Empresa(0, "INDRA", null, null, LocalDate.of(2026, 1, 1));

        assertThrows(ValidacionException.class, () -> empresas.guardar(repetida));
    }

    @Test
    void validaNombreWebYFecha() {
        Empresa empresa = new Empresa(0, " ", null, "indra.es", LocalDate.now().plusDays(1));

        ValidacionException error = assertThrows(ValidacionException.class, () -> empresas.guardar(empresa));

        assertEquals(3, error.getErrores().size());
    }

    @Test
    void buscaPorNombreOSector() {
        empresas.guardar(new Empresa(0, "Indra", "Consultoría", null, LocalDate.of(2026, 1, 1)));
        empresas.guardar(new Empresa(0, "BBVA", "Banca", null, LocalDate.of(2026, 1, 1)));

        assertEquals(1, empresas.buscar("banca").size());
        assertEquals(1, empresas.buscar("ind").size());
        assertEquals(2, empresas.buscar("").size());
    }
}
