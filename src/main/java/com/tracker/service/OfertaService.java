package com.tracker.service;

import com.tracker.dao.EmpresaDAO;
import com.tracker.dao.EntrevistaDAO;
import com.tracker.dao.OfertaDAO;
import com.tracker.model.Empresa;
import com.tracker.model.EstadoOferta;
import com.tracker.model.FiltroOferta;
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

/**
 * Lógica de negocio de las candidaturas: búsqueda con filtros, CRUD, cambio de
 * estado e importación del CSV inicial.
 */
public class OfertaService {

    private static final DateTimeFormatter FORMATO_CSV = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final int COLUMNAS_CSV = 7;

    private final GestorTransacciones tx;
    private final OfertaDAO ofertaDAO;
    private final EmpresaDAO empresaDAO;
    private final EntrevistaDAO entrevistaDAO;

    public OfertaService(GestorTransacciones tx, OfertaDAO ofertaDAO, EmpresaDAO empresaDAO,
                         EntrevistaDAO entrevistaDAO) {
        this.tx = tx;
        this.ofertaDAO = ofertaDAO;
        this.empresaDAO = empresaDAO;
        this.entrevistaDAO = entrevistaDAO;
    }

    /**
     * @param filtro criterios combinables (todos opcionales)
     * @return ofertas que cumplen todos los criterios
     * @throws ValidacionException si los rangos de salario o fechas son incoherentes
     */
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
        return tx.consultar(con -> ofertaDAO.buscar(con, filtro));
    }

    /**
     * @param id identificador
     * @return la oferta con su empresa, si existe
     */
    public Optional<Oferta> buscarPorId(int id) {
        return tx.consultar(con -> ofertaDAO.buscarPorId(con, id));
    }

    /**
     * Valida y guarda la oferta (alta si no tiene id, modificación si lo tiene).
     *
     * @param oferta oferta a guardar
     * @throws ValidacionException si algún campo no es válido
     */
    public void guardar(Oferta oferta) {
        validar(oferta);
        tx.enTransaccion(con -> {
            if (empresaDAO.buscarPorId(con, oferta.getEmpresa().getId()).isEmpty()) {
                throw new ValidacionException("La empresa seleccionada ya no existe");
            }
            if (oferta.getId() == 0) {
                ofertaDAO.insertar(con, oferta);
            } else if (!ofertaDAO.actualizar(con, oferta)) {
                throw new ValidacionException("La oferta ya no existe");
            }
            return null;
        });
    }

    /**
     * Cambia el estado de una candidatura.
     *
     * @param id     oferta
     * @param estado nuevo estado
     * @throws ValidacionException si la oferta no existe
     */
    public void cambiarEstado(int id, EstadoOferta estado) {
        if (estado == null) {
            throw new ValidacionException("Debes elegir un estado");
        }
        tx.enTransaccion(con -> {
            if (!ofertaDAO.actualizarEstado(con, id, estado)) {
                throw new ValidacionException("La oferta ya no existe");
            }
            return null;
        });
    }

    /**
     * Borra la oferta y sus entrevistas en una única transacción.
     *
     * @param id oferta
     * @return número de entrevistas borradas
     */
    public int borrar(int id) {
        return tx.enTransaccion(con -> {
            int entrevistas = entrevistaDAO.borrarPorOferta(con, id);
            if (!ofertaDAO.borrar(con, id)) {
                throw new ValidacionException("La oferta ya no existe");
            }
            return entrevistas;
        });
    }

    /**
     * Importa candidaturas desde un CSV con el formato de la v1.0
     * ({@code id;titulo;empresa;estado;fechaPostulacion;enlace;notas}).
     * <p>
     * Las empresas que no existen se crean y las ofertas ya importadas (mismo
     * título, empresa y fecha) se omiten. Todo se hace en una transacción: si
     * falla la base de datos no se guarda nada a medias.
     *
     * @param archivo ruta del CSV
     * @return resumen de la importación
     * @throws ValidacionException si el archivo no se puede leer
     */
    public ResultadoImportacion importarCsv(Path archivo) {
        List<String> lineas;
        try {
            lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ValidacionException("No se pudo leer el archivo " + archivo.getFileName() + ": " + e.getMessage());
        }

        return tx.enTransaccion(con -> {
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
                Empresa empresa = empresaDAO.buscarPorNombre(con, nombreEmpresa).orElse(null);
                if (empresa == null) {
                    empresa = new Empresa(0, nombreEmpresa, null, null, LocalDate.now());
                    empresaDAO.insertar(con, empresa);
                }
                oferta.setEmpresa(empresa);

                if (ofertaDAO.existe(con, oferta.getTitulo(), empresa.getId(), oferta.getFechaPostulacion())) {
                    duplicadas++;
                } else {
                    ofertaDAO.insertar(con, oferta);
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
        oferta.setNotas(campos[6].isBlank() ? null : campos[6].trim());
        return oferta;
    }

    /**
     * Comprueba los campos de la oferta.
     *
     * @param oferta oferta a validar
     * @throws ValidacionException con todos los errores encontrados
     */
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
