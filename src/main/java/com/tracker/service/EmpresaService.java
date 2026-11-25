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

    public List<Empresa> listar() {
        return tx.consultar(empresaDAO::listar);
    }

    public List<Empresa> buscar(String texto) {
        if (texto == null || texto.isBlank()) {
            return listar();
        }
        return tx.consultar(con -> empresaDAO.buscar(con, texto.trim()));
    }

    public Optional<Empresa> buscarPorId(int id) {
        return tx.consultar(con -> empresaDAO.buscarPorId(con, id));
    }

    public List<Oferta> ofertasDe(int idEmpresa) {
        return tx.consultar(con -> ofertaDAO.buscar(con, new FiltroOferta().setIdEmpresa(idEmpresa)));
    }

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
