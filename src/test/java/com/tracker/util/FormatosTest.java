package com.tracker.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FormatosTest {

    @Test
    void leeImportesEnDistintosFormatos() {
        assertEquals(24000.0, Formatos.numero("24000"));
        assertEquals(24000.0, Formatos.numero("24.000"));
        assertEquals(24000.5, Formatos.numero("24000,50"));
        assertEquals(24000.5, Formatos.numero("24.000,50 €"));
        assertEquals(1500.75, Formatos.numero("1500.75"));
        assertNull(Formatos.numero("  "));
    }

    @Test
    void rechazaImportesNoNumericos() {
        assertThrows(NumberFormatException.class, () -> Formatos.numero("veinte mil"));
    }

    @Test
    void muestraLosDecimalesDelSalarioSoloSiLosTiene() {
        assertEquals("24.000 €", Formatos.salario(24000.0).replace(' ', ' '));
        assertEquals("1.500,75 €", Formatos.salario(1500.75).replace(' ', ' '));
        assertEquals("—", Formatos.salario(null));
    }

    @Test
    void formateaFechasComoEnElCsv() {
        assertEquals("05/09/2026", Formatos.fecha(LocalDate.of(2026, 9, 5)));
        assertEquals("", Formatos.fecha(null));
    }

    @Test
    void formateaLaFechaYHoraDeLasNotas() {
        assertEquals("05/11/2026 09:07", Formatos.fechaHora(LocalDateTime.of(2026, 11, 5, 9, 7, 30)));
        assertEquals("", Formatos.fechaHora(null));
    }
}
