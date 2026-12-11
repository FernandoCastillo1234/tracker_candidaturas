package com.tracker.service;

import com.tracker.model.Contacto;
import com.tracker.model.Empresa;
import com.tracker.model.EstadoOferta;
import com.tracker.model.Nota;
import com.tracker.model.Oferta;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContactoNotaServiceTest extends BaseDatosPrueba {

    @Test
    void creaEditaYBorraUnContacto() {
        Empresa indra = crearEmpresa("Indra");
        Contacto contacto = contacto(indra, "Laura Gómez", "laura@indra.es");
        contactos.guardar(contacto);

        contacto.setCargo("Técnica de selección");
        contactos.guardar(contacto);

        List<Contacto> lista = contactos.listarPorEmpresa(indra.getId());
        assertEquals(1, lista.size());
        assertEquals("Técnica de selección", lista.get(0).getCargo());
        assertEquals(1, empresas.buscarPorId(indra.getId()).orElseThrow().getNumContactos());

        contactos.borrar(contacto.getId());
        assertTrue(contactos.listarPorEmpresa(indra.getId()).isEmpty());
    }

    @Test
    void buscaContactosPorTextoYEmpresa() {
        Empresa indra = crearEmpresa("Indra");
        Empresa bbva = crearEmpresa("BBVA");
        contactos.guardar(contacto(indra, "Laura Gómez", "laura@indra.es"));
        contactos.guardar(contacto(bbva, "Mario Ruiz", "mario@bbva.com"));

        assertEquals(2, contactos.buscar(null, null).size());
        assertEquals(1, contactos.buscar("mario", null).size());
        assertEquals(0, contactos.buscar("mario", indra.getId()).size());
    }

    @Test
    void validaLosDatosDelContacto() {
        Contacto invalido = new Contacto();
        invalido.setEmail("sin-arroba");
        invalido.setLinkedin("linkedin.com/in/x");

        ValidacionException error = assertThrows(ValidacionException.class, () -> contactos.guardar(invalido));

        assertTrue(error.getErrores().size() >= 4);
    }

    @Test
    void borrarEmpresaEliminaSusContactos() {
        Empresa indra = crearEmpresa("Indra");
        contactos.guardar(contacto(indra, "Laura Gómez", "laura@indra.es"));

        empresas.borrar(indra.getId());

        assertTrue(contactos.buscar(null, null).isEmpty());
    }

    @Test
    void anadeEditaYBorraNotasDeUnaOferta() {
        Oferta oferta = crearOferta("Dev Java", crearEmpresa("Indra"), EstadoOferta.PENDIENTE, LocalDate.now());

        Nota primera = notas.crear(oferta.getId(), "  Llamar el lunes  ");
        notas.crear(oferta.getId(), "Enviar portfolio");
        notas.editar(primera.getId(), "Llamar el martes");

        List<Nota> lista = notas.listarPorOferta(oferta.getId());
        assertEquals(2, lista.size());
        assertTrue(lista.stream().anyMatch(n -> n.getTexto().equals("Llamar el martes")));
        assertEquals(2, ofertas.buscarPorId(oferta.getId()).orElseThrow().getNumNotas());

        notas.borrar(primera.getId());
        assertEquals(1, notas.listarPorOferta(oferta.getId()).size());
    }

    @Test
    void noPermiteNotasVacias() {
        Oferta oferta = crearOferta("Dev Java", crearEmpresa("Indra"), EstadoOferta.PENDIENTE, LocalDate.now());

        assertThrows(ValidacionException.class, () -> notas.crear(oferta.getId(), "   "));
    }

    @Test
    void borrarOfertaEliminaSusNotas() {
        Oferta oferta = crearOferta("Dev Java", crearEmpresa("Indra"), EstadoOferta.PENDIENTE, LocalDate.now());
        notas.crear(oferta.getId(), "Pendiente de respuesta");

        ofertas.borrar(oferta.getId());

        assertTrue(notas.listarPorOferta(oferta.getId()).isEmpty());
    }

    @Test
    void calculaLasEstadisticas() {
        Empresa indra = crearEmpresa("Indra");
        Empresa bbva = crearEmpresa("BBVA");
        crearEmpresa("Sin ofertas");
        crearOferta("A", indra, EstadoOferta.ACEPTADO, LocalDate.of(2026, 9, 3));
        crearOferta("B", indra, EstadoOferta.RECHAZADO, LocalDate.of(2026, 9, 20));
        crearOferta("C", indra, EstadoOferta.PENDIENTE, LocalDate.of(2026, 10, 1));
        crearOferta("D", bbva, EstadoOferta.ENTREVISTA, LocalDate.of(2026, 10, 5));

        EstadisticasService.Resumen resumen = estadisticas.resumen();

        assertEquals(4, resumen.total());
        assertEquals(1, resumen.aceptadas());
        assertEquals(25.0, resumen.porcentajeExito());
        assertEquals("Indra", resumen.porEmpresa().get(0).empresa());
        assertEquals(3, resumen.porEmpresa().get(0).ofertas());
        assertEquals(3, resumen.porEmpresa().size());
        assertEquals(4, resumen.porEstado().size());
        assertEquals(2, resumen.porMes().size());
        assertEquals(2, resumen.porMes().get(0).ofertas());
    }

    @Test
    void estadisticasSinOfertasNoDividenEntreCero() {
        EstadisticasService.Resumen resumen = estadisticas.resumen();

        assertEquals(0, resumen.total());
        assertEquals(0.0, resumen.porcentajeExito());
    }

    private Contacto contacto(Empresa empresa, String nombre, String email) {
        Contacto contacto = new Contacto();
        contacto.setEmpresa(empresa);
        contacto.setNombre(nombre);
        contacto.setEmail(email);
        return contacto;
    }

    private Empresa crearEmpresa(String nombre) {
        Empresa empresa = new Empresa(0, nombre, "Tecnología", null, LocalDate.of(2026, 1, 1));
        empresas.guardar(empresa);
        return empresa;
    }

    private Oferta crearOferta(String titulo, Empresa empresa, EstadoOferta estado, LocalDate fecha) {
        Oferta oferta = new Oferta();
        oferta.setTitulo(titulo);
        oferta.setEmpresa(empresa);
        oferta.setEstado(estado);
        oferta.setFechaPostulacion(fecha);
        ofertas.guardar(oferta);
        return oferta;
    }
}
