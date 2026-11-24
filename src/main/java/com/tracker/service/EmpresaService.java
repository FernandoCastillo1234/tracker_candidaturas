package com.tracker.service;

import com.tracker.dao.EmpresaDAO;
import com.tracker.dao.EntrevistaDAO;
import com.tracker.dao.OfertaDAO;
import com.tracker.model.Empresa;
import com.tracker.model.FiltroOferta;
import com.tracker.model.Oferta;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Lógica de negocio de las empresas: validación, CRUD y borrado en cascada.
 */
public class EmpresaService {

    private final GestorTransacciones tx;
    private final EmpresaDAO empresaDAO;
    private final OfertaDAO ofertaDAO;
    private final EntrevistaDAO entrevistaDAO;

    public EmpresaService(GestorTransacciones tx, EmpresaDAO empresaDAO, OfertaDAO ofertaDAO,
                          EntrevistaDAO entrevistaDAO) {
        this.tx = tx;
        this.empresaDAO = empresaDAO;
        this.ofertaDAO = ofertaDAO;
        this.entrevistaDAO = entrevistaDAO;
    }

    /**
     * @return todas las empresas con su número de ofertas
     */
    public List<Empresa> listar() {
        return tx.consultar(empresaDAO::listar);
    }

    /**
     * @param texto texto a buscar en nombre o sector (vacío para listar todas)
     * @return empresas coincidentes
     */
    public List<Empresa> buscar(String texto) {
        if (texto == null || texto.isBlank()) {
            return listar();
        }
        return tx.consultar(con -> empresaDAO.buscar(con, texto.trim()));
    }

    /**
     * @param id identificador
     * @return la empresa si existe
     */
    public Optional<Empresa> buscarPorId(int id) {
        return tx.consultar(con -> empresaDAO.buscarPorId(con, id));
    }

    /**
     * @param idEmpresa empresa
     * @return ofertas de la empresa (consulta con JOIN)
     */
    public List<Oferta> ofertasDe(int idEmpresa) {
        return tx.consultar(con -> ofertaDAO.buscar(con, new FiltroOferta().setIdEmpresa(idEmpresa)));
    }

    /**
     * Valida y guarda la empresa: la inserta si no tiene id o la actualiza si ya existe.
     *
     * @param empresa empresa a guardar
     * @throws ValidacionException si los datos no son válidos o el nombre está repetido
     */
    public void guardar(Empresa empresa) {
        validar(empresa);
        tx.enTransaccion(con -> {
            Optional<Empresa> mismoNombre = empresaDAO.buscarPorNombre(con, empresa.getNombre());
            if (mismoNombre.isPresent() && mismoNombre.get().getId() != empresa.getId()) {
                throw new ValidacionException("Ya existe una empresa llamada " + empresa.getNombre().trim());
            }
            if (empresa.getId() == 0) {
                empresaDAO.insertar(con, empresa);
            } else if (!empresaDAO.actualizar(con, empresa)) {
                throw new ValidacionException("La empresa ya no existe");
            }
            return null;
        });
    }

    /**
     * Borra la empresa junto con sus ofertas y las entrevistas de esas ofertas
     * en una única transacción.
     *
     * @param id identificador de la empresa
     * @return número de ofertas borradas junto con la empresa
     */
    public int borrar(int id) {
        return tx.enTransaccion(con -> {
            entrevistaDAO.borrarPorEmpresa(con, id);
            int ofertas = ofertaDAO.borrarPorEmpresa(con, id);
            if (!empresaDAO.borrar(con, id)) {
                throw new ValidacionException("La empresa ya no existe");
            }
            return ofertas;
        });
    }

    /**
     * Comprueba los campos de la empresa.
     *
     * @param empresa empresa a validar
     * @throws ValidacionException con todos los errores encontrados
     */
    static void validar(Empresa empresa) {
        List<String> errores = new ArrayList<>();
        if (empresa.getNombre() == null || empresa.getNombre().isBlank()) {
            errores.add("El nombre es obligatorio");
        } else if (empresa.getNombre().trim().length() > 100) {
            errores.add("El nombre no puede superar los 100 caracteres");
        }
        if (empresa.getWeb() != null && !empresa.getWeb().isBlank() && !Validaciones.esUrl(empresa.getWeb())) {
            errores.add("La web debe empezar por http:// o https://");
        }
        if (empresa.getFechaRegistro() == null) {
            errores.add("La fecha de registro es obligatoria");
        } else if (empresa.getFechaRegistro().isAfter(LocalDate.now())) {
            errores.add("La fecha de registro no puede ser futura");
        }
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
    }
}
