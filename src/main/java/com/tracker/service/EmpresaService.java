package com.tracker.service;

import com.tracker.dao.EmpresaDAO;
import com.tracker.dao.OfertaDAO;
import com.tracker.db.GestorJpa;
import com.tracker.model.Empresa;
import com.tracker.model.FiltroOferta;
import com.tracker.model.Oferta;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EmpresaService {

    private final GestorJpa jpa;
    private final EmpresaDAO empresaDAO;
    private final OfertaDAO ofertaDAO;

    public EmpresaService(GestorJpa jpa, EmpresaDAO empresaDAO, OfertaDAO ofertaDAO) {
        this.jpa = jpa;
        this.empresaDAO = empresaDAO;
        this.ofertaDAO = ofertaDAO;
    }

    public List<Empresa> listar() {
        return jpa.consultar(empresaDAO::listar);
    }

    public List<Empresa> buscar(String texto) {
        if (texto == null || texto.isBlank()) {
            return listar();
        }
        return jpa.consultar(em -> empresaDAO.buscar(em, texto.trim()));
    }

    public Optional<Empresa> buscarPorId(int id) {
        return jpa.consultar(em -> empresaDAO.buscarPorId(em, id));
    }

    public List<Oferta> ofertasDe(int idEmpresa) {
        return jpa.consultar(em -> ofertaDAO.buscar(em, new FiltroOferta().setIdEmpresa(idEmpresa)));
    }

    public void guardar(Empresa empresa) {
        validar(empresa);
        jpa.enTransaccion(em -> {
            Optional<Empresa> mismoNombre = empresaDAO.buscarPorNombre(em, empresa.getNombre());
            if (mismoNombre.isPresent() && mismoNombre.get().getId() != empresa.getId()) {
                throw new ValidacionException("Ya existe una empresa llamada " + empresa.getNombre().trim());
            }
            empresa.setNombre(empresa.getNombre().trim());
            if (empresa.getId() == 0) {
                empresaDAO.insertar(em, empresa);
            } else {
                Empresa actual = empresaDAO.buscarPorId(em, empresa.getId())
                        .orElseThrow(() -> new ValidacionException("La empresa ya no existe"));
                actual.setNombre(empresa.getNombre());
                actual.setSector(empresa.getSector());
                actual.setWeb(empresa.getWeb());
                actual.setFechaRegistro(empresa.getFechaRegistro());
            }
            return null;
        });
    }

    public int borrar(int id) {
        return jpa.enTransaccion(em -> {
            Empresa empresa = empresaDAO.buscarPorId(em, id)
                    .orElseThrow(() -> new ValidacionException("La empresa ya no existe"));
            int ofertas = empresa.getOfertas().size();
            empresaDAO.borrar(em, empresa);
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
