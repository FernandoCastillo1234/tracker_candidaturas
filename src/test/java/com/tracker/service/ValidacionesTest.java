package com.tracker.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidacionesTest {

    @Test
    void reconoceEmailsValidosEInvalidos() {
        assertTrue(Validaciones.esEmail("laura@indra.es"));
        assertTrue(Validaciones.esEmail("  rrhh.selección@bbva.com "));
        assertFalse(Validaciones.esEmail("sin-arroba.com"));
        assertFalse(Validaciones.esEmail("dos@@arrobas.com"));
        assertFalse(Validaciones.esEmail("nombre@dominio"));
        assertFalse(Validaciones.esEmail(null));
    }

    @Test
    void reconoceTelefonosValidosEInvalidos() {
        assertTrue(Validaciones.esTelefono("+34 600 123 456"));
        assertTrue(Validaciones.esTelefono("(91) 555-12-12"));
        assertFalse(Validaciones.esTelefono("600abc123"));
        assertFalse(Validaciones.esTelefono("123"));
        assertFalse(Validaciones.esTelefono(null));
    }

    @Test
    void reconoceUrlsConProtocolo() {
        assertTrue(Validaciones.esUrl("https://www.linkedin.com/in/laura"));
        assertFalse(Validaciones.esUrl("www.linkedin.com/in/laura"));
        assertFalse(Validaciones.esUrl("https://"));
    }
}
