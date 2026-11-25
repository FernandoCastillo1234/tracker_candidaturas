package com.tracker.service;

import com.tracker.model.Empresa;
import com.tracker.model.Entrevista;
import com.tracker.model.EstadoOferta;
import com.tracker.model.FiltroOferta;
import com.tracker.model.Oferta;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de integración de {@link OfertaService} con H2 en memoria.
 */
class OfertaServiceTest extends BaseDatosPrueba {

    private static final Path CSV_INICIAL = Path.of("candidaturas.csv");

    @Test
    void importaElCsvInicialYCreaLasEmpresas() {
        ResultadoImportacion resultado = ofertas.importarCsv(CSV_INICIAL);

        assertEquals(15, resultado.importadas());
        assertEquals(0, resultado.duplicadas());
        assertTrue(resultado.errores().isEmpty());
        assertEquals(15, ofertas.buscar(new FiltroOferta()).size());
        assertEquals(6, empresas.listar().size());
    }

    @Test
    void reimportarElCsvNoDuplicaOfertas() {
        ofertas.importarCsv(CSV_INICIAL);
        ResultadoImportacion segunda = ofertas.importarCsv(CSV_INICIAL);

        assertEquals(0, segunda.importadas());
        assertEquals(15, segunda.duplicadas());
        assertEquals(15, ofertas.buscar(new FiltroOferta()).size());
    }

    @Test
    void importacionInformaDeLineasIncorrectas(@TempDir Path carpeta) throws IOException {
        Path csv = carpeta.resolve("errores.csv");
        Files.writeString(csv, """
                id;titulo;empresa;estado;fechaPostulacion;enlace;notas
                1;Dev Java;Indra;pendiente;10/08/2026;;
                2;Dev Python;Indra;desconocido;10/08/2026;;
                3;Dev Go;Indra;pendiente;2026-08-10;;
                4;Sin columnas
                """, StandardCharsets.UTF_8);

        ResultadoImportacion resultado = ofertas.importarCsv(csv);

        assertEquals(1, resultado.importadas());
        assertEquals(3, resultado.errores().size());
    }

    @Test
    void filtraPorEmpresaEstadoYSalarioCombinados() {
        Empresa indra = crearEmpresa("Indra");
        Empresa bbva = crearEmpresa("BBVA");
        crearOferta("Dev Java", indra, EstadoOferta.PENDIENTE, 30000.0, LocalDate.of(2026, 9, 1));
        crearOferta("Dev Junior", indra, EstadoOferta.PENDIENTE, 18000.0, LocalDate.of(2026, 9, 5));
        crearOferta("QA", indra, EstadoOferta.RECHAZADO, 32000.0, LocalDate.of(2026, 9, 10));
        crearOferta("Analista", bbva, EstadoOferta.PENDIENTE, 35000.0, LocalDate.of(2026, 9, 12));

        List<Oferta> resultado = ofertas.buscar(new FiltroOferta()
                .setIdEmpresa(indra.getId())
                .setEstado(EstadoOferta.PENDIENTE)
                .setSalarioMin(25000.0));

        assertEquals(1, resultado.size());
        assertEquals("Dev Java", resultado.get(0).getTitulo());
        assertEquals("Indra", resultado.get(0).getNombreEmpresa());
    }

    @Test
    void filtraPorRangoDeFechasYEmpresa() {
        Empresa indra = crearEmpresa("Indra");
        Empresa bbva = crearEmpresa("BBVA");
        crearOferta("Agosto", indra, EstadoOferta.PENDIENTE, null, LocalDate.of(2026, 8, 20));
        crearOferta("Septiembre", indra, EstadoOferta.ACEPTADO, null, LocalDate.of(2026, 9, 15));
        crearOferta("Septiembre BBVA", bbva, EstadoOferta.PENDIENTE, null, LocalDate.of(2026, 9, 16));

        List<Oferta> resultado = ofertas.buscar(new FiltroOferta()
                .setIdEmpresa(indra.getId())
                .setFechaDesde(LocalDate.of(2026, 9, 1))
                .setFechaHasta(LocalDate.of(2026, 9, 30)));

        assertEquals(List.of("Septiembre"), resultado.stream().map(Oferta::getTitulo).toList());
    }

    @Test
    void rechazaRangosDeFiltroIncoherentes() {
        FiltroOferta filtro = new FiltroOferta().setSalarioMin(40000.0).setSalarioMax(20000.0);

        assertThrows(ValidacionException.class, () -> ofertas.buscar(filtro));
    }

    @Test
    void cambiaElEstadoDeUnaCandidatura() {
        Oferta oferta = crearOferta("Dev", crearEmpresa("Indra"), EstadoOferta.PENDIENTE, null, LocalDate.now());

        ofertas.cambiarEstado(oferta.getId(), EstadoOferta.ACEPTADO);

        assertEquals(EstadoOferta.ACEPTADO, ofertas.buscarPorId(oferta.getId()).orElseThrow().getEstado());
    }

    @Test
    void primeraEntrevistaPasaLaOfertaAEstadoEntrevista() {
        Oferta oferta = crearOferta("Dev", crearEmpresa("Indra"), EstadoOferta.PENDIENTE, null, LocalDate.now());
        Entrevista entrevista = new Entrevista();
        entrevista.setIdOferta(oferta.getId());
        entrevista.setFecha(LocalDate.now());
        entrevista.setTipo("técnica");

        entrevistas.guardar(entrevista);

        Oferta actualizada = ofertas.buscarPorId(oferta.getId()).orElseThrow();
        assertEquals(EstadoOferta.ENTREVISTA, actualizada.getEstado());
        assertEquals(1, actualizada.getNumEntrevistas());
    }

    @Test
    void borrarEmpresaEliminaSusOfertasYEntrevistas() {
        Empresa indra = crearEmpresa("Indra");
        Empresa bbva = crearEmpresa("BBVA");
        Oferta oferta = crearOferta("Dev", indra, EstadoOferta.PENDIENTE, null, LocalDate.now());
        crearOferta("Otra", bbva, EstadoOferta.PENDIENTE, null, LocalDate.now());
        Entrevista entrevista = new Entrevista();
        entrevista.setIdOferta(oferta.getId());
        entrevista.setFecha(LocalDate.now());
        entrevista.setTipo("online");
        entrevistas.guardar(entrevista);

        int borradas = empresas.borrar(indra.getId());

        assertEquals(1, borradas);
        assertEquals(1, ofertas.buscar(new FiltroOferta()).size());
        assertTrue(entrevistas.listarPorOferta(oferta.getId()).isEmpty());
    }

    @Test
    void validaLosCamposObligatoriosDeLaOferta() {
        Oferta oferta = new Oferta();
        oferta.setEnlace("www.sin-protocolo.com");
        oferta.setSalario(-5.0);

        ValidacionException error = assertThrows(ValidacionException.class, () -> ofertas.guardar(oferta));

        assertTrue(error.getErrores().size() >= 4);
    }

    private Empresa crearEmpresa(String nombre) {
        Empresa empresa = new Empresa(0, nombre, "Tecnología", null, LocalDate.of(2026, 1, 1));
        empresas.guardar(empresa);
        return empresa;
    }

    private Oferta crearOferta(String titulo, Empresa empresa, EstadoOferta estado, Double salario, LocalDate fecha) {
        Oferta oferta = new Oferta();
        oferta.setTitulo(titulo);
        oferta.setEmpresa(empresa);
        oferta.setEstado(estado);
        oferta.setSalario(salario);
        oferta.setFechaPostulacion(fecha);
        ofertas.guardar(oferta);
        return oferta;
    }
}
