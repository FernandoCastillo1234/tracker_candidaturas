package com.tracker.service;

import com.tracker.dao.EmpresaDAO;
import com.tracker.dao.OfertaDAO;
import com.tracker.db.GestorJpa;
import com.tracker.model.Empresa;
import com.tracker.model.EstadoOferta;
import com.tracker.model.FiltroOferta;
import com.tracker.model.Nota;
import com.tracker.model.Oferta;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OfertaService {

    private static final DateTimeFormatter FORMATO_CSV = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final int COLUMNAS_CSV = 7;

    private final GestorJpa jpa;
    private final OfertaDAO ofertaDAO;
    private final EmpresaDAO empresaDAO;

    public OfertaService(GestorJpa jpa, OfertaDAO ofertaDAO, EmpresaDAO empresaDAO) {
        this.jpa = jpa;
        this.ofertaDAO = ofertaDAO;
        this.empresaDAO = empresaDAO;
    }

    public List<Oferta> buscar(FiltroOferta filtro) {
        List<String> errores = new ArrayList<>();
        if (filtro.getSalarioMin() != null && filtro.getSalarioMax() != null
                && filtro.getSalarioMin() > filtro.getSalarioMax()) {
            errores.add("El salario mínimo no puede ser mayor que el máximo");
        }
        if (filtro.getFechaDesde() != null && filtro.getFechaHasta() != null
                && filtro.getFechaDesde().isAfter(filtro.getFechaHasta())) {
            errores.add("La fecha \"desde\" no puede ser posterior a la fecha \"hasta\"");
        }
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
        return jpa.consultar(em -> ofertaDAO.buscar(em, filtro));
    }

    public Optional<Oferta> buscarPorId(int id) {
        return jpa.consultar(em -> ofertaDAO.buscarPorId(em, id));
    }

    public void guardar(Oferta oferta) {
        validar(oferta);
        jpa.enTransaccion(em -> {
            Empresa empresa = empresaDAO.buscarPorId(em, oferta.getEmpresa().getId())
                    .orElseThrow(() -> new ValidacionException("La empresa seleccionada ya no existe"));
            if (oferta.getId() == 0) {
                oferta.setTitulo(oferta.getTitulo().trim());
                oferta.setEmpresa(empresa);
                ofertaDAO.insertar(em, oferta);
            } else {
                Oferta actual = ofertaDAO.buscarPorId(em, oferta.getId())
                        .orElseThrow(() -> new ValidacionException("La oferta ya no existe"));
                actual.setEmpresa(empresa);
                actual.setTitulo(oferta.getTitulo().trim());
                actual.setDescripcion(oferta.getDescripcion());
                actual.setEstado(oferta.getEstado());
                actual.setFechaPostulacion(oferta.getFechaPostulacion());
                actual.setEnlace(oferta.getEnlace());
                actual.setSalario(oferta.getSalario());
            }
            return null;
        });
    }

    public void cambiarEstado(int id, EstadoOferta estado) {
        if (estado == null) {
            throw new ValidacionException("Debes elegir un estado");
        }
        jpa.enTransaccion(em -> {
            ofertaDAO.buscarPorId(em, id)
                    .orElseThrow(() -> new ValidacionException("La oferta ya no existe"))
                    .setEstado(estado);
            return null;
        });
    }

    public int borrar(int id) {
        return jpa.enTransaccion(em -> {
            Oferta oferta = ofertaDAO.buscarPorId(em, id)
                    .orElseThrow(() -> new ValidacionException("La oferta ya no existe"));
            int entrevistas = oferta.getEntrevistas().size();
            ofertaDAO.borrar(em, oferta);
            return entrevistas;
        });
    }

    public ResultadoImportacion importarCsv(Path archivo) {
        List<String> lineas;
        try {
            lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ValidacionException("No se pudo leer el archivo " + archivo.getFileName() + ": " + e.getMessage());
        }

        return jpa.enTransaccion(em -> {
            int importadas = 0;
            int duplicadas = 0;
            List<String> errores = new ArrayList<>();

            for (int i = 0; i < lineas.size(); i++) {
                String linea = lineas.get(i).strip();
                if (linea.isEmpty() || (i == 0 && linea.toLowerCase().startsWith("id;"))) {
                    continue;
                }
                String[] campos = linea.split(";", -1);
                if (campos.length < COLUMNAS_CSV) {
                    errores.add("Línea " + (i + 1) + ": faltan columnas");
                    continue;
                }
                Oferta oferta;
                try {
                    oferta = ofertaDesdeCsv(campos);
                } catch (IllegalArgumentException | DateTimeParseException e) {
                    errores.add("Línea " + (i + 1) + ": " + e.getMessage());
                    continue;
                }

                String nombreEmpresa = campos[2].trim();
                Empresa empresa = empresaDAO.buscarPorNombre(em, nombreEmpresa).orElse(null);
                if (empresa == null) {
                    empresa = new Empresa(0, nombreEmpresa, null, null, LocalDate.now());
                    empresaDAO.insertar(em, empresa);
                }
                oferta.setEmpresa(empresa);

                if (ofertaDAO.existe(em, oferta.getTitulo(), empresa.getId(), oferta.getFechaPostulacion())) {
                    duplicadas++;
                } else {
                    ofertaDAO.insertar(em, oferta);
                    importadas++;
                }
            }
            return new ResultadoImportacion(importadas, duplicadas, errores);
        });
    }

    private static Oferta ofertaDesdeCsv(String[] campos) {
        String titulo = campos[1].trim();
        if (titulo.isEmpty() || campos[2].isBlank()) {
            throw new IllegalArgumentException("el título y la empresa son obligatorios");
        }
        Oferta oferta = new Oferta();
        oferta.setTitulo(titulo);
        oferta.setEstado(EstadoOferta.desdeTexto(campos[3]));
        oferta.setFechaPostulacion(LocalDate.parse(campos[4].trim(), FORMATO_CSV));
        oferta.setEnlace(campos[5].isBlank() ? null : campos[5].trim());
        if (!campos[6].isBlank()) {
            oferta.addNota(new Nota(campos[6].trim(), oferta.getFechaPostulacion().atStartOfDay()));
        }
        return oferta;
    }

    static void validar(Oferta oferta) {
        List<String> errores = new ArrayList<>();
        if (Validaciones.estaVacio(oferta.getTitulo())) {
            errores.add("El título es obligatorio");
        } else if (oferta.getTitulo().trim().length() > 150) {
            errores.add("El título no puede superar los 150 caracteres");
        }
        if (oferta.getEmpresa() == null || oferta.getEmpresa().getId() == 0) {
            errores.add("Debes elegir una empresa");
        }
        if (oferta.getEstado() == null) {
            errores.add("Debes elegir un estado");
        }
        if (oferta.getFechaPostulacion() == null) {
            errores.add("La fecha de postulación es obligatoria");
        } else if (oferta.getFechaPostulacion().isAfter(LocalDate.now())) {
            errores.add("La fecha de postulación no puede ser futura");
        }
        if (!Validaciones.estaVacio(oferta.getEnlace()) && !Validaciones.esUrl(oferta.getEnlace())) {
            errores.add("El enlace debe empezar por http:// o https://");
        }
        if (oferta.getSalario() != null && oferta.getSalario() < 0) {
            errores.add("El salario no puede ser negativo");
        }
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
    }
}
