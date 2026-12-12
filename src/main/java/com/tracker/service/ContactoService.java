package com.tracker.service;

import com.tracker.dao.ContactoDAO;
import com.tracker.dao.EmpresaDAO;
import com.tracker.db.GestorJpa;
import com.tracker.model.Contacto;
import com.tracker.model.Empresa;

import java.util.ArrayList;
import java.util.List;

public class ContactoService {

    private final GestorJpa jpa;
    private final ContactoDAO contactoDAO;
    private final EmpresaDAO empresaDAO;

    public ContactoService(GestorJpa jpa, ContactoDAO contactoDAO, EmpresaDAO empresaDAO) {
        this.jpa = jpa;
        this.contactoDAO = contactoDAO;
        this.empresaDAO = empresaDAO;
    }

    public List<Contacto> buscar(String texto, Integer idEmpresa) {
        return jpa.consultar(em -> contactoDAO.buscar(em, texto, idEmpresa));
    }

    public List<Contacto> listarPorEmpresa(int idEmpresa) {
        return buscar(null, idEmpresa);
    }

    public void guardar(Contacto contacto) {
        validar(contacto);
        jpa.enTransaccion(em -> {
            Empresa empresa = empresaDAO.buscarPorId(em, contacto.getEmpresa().getId())
                    .orElseThrow(() -> new ValidacionException("La empresa seleccionada ya no existe"));
            if (contacto.getId() == 0) {
                contacto.setNombre(contacto.getNombre().trim());
                empresa.addContacto(contacto);
                contactoDAO.insertar(em, contacto);
            } else {
                Contacto actual = contactoDAO.buscarPorId(em, contacto.getId())
                        .orElseThrow(() -> new ValidacionException("El contacto ya no existe"));
                actual.setEmpresa(empresa);
                actual.setNombre(contacto.getNombre().trim());
                actual.setCargo(contacto.getCargo());
                actual.setEmail(contacto.getEmail());
                actual.setTelefono(contacto.getTelefono());
                actual.setLinkedin(contacto.getLinkedin());
            }
            return null;
        });
    }

    public void borrar(int id) {
        jpa.enTransaccion(em -> {
            Contacto contacto = contactoDAO.buscarPorId(em, id)
                    .orElseThrow(() -> new ValidacionException("El contacto ya no existe"));
            contacto.getEmpresa().getContactos().remove(contacto);
            contactoDAO.borrar(em, contacto);
            return null;
        });
    }

    static void validar(Contacto contacto) {
        List<String> errores = new ArrayList<>();
        if (Validaciones.estaVacio(contacto.getNombre())) {
            errores.add("El nombre es obligatorio");
        } else if (contacto.getNombre().trim().length() > 100) {
            errores.add("El nombre no puede superar los 100 caracteres");
        }
        if (contacto.getEmpresa() == null || contacto.getEmpresa().getId() == 0) {
            errores.add("Debes elegir una empresa");
        }
        if (!Validaciones.estaVacio(contacto.getEmail()) && !Validaciones.esEmail(contacto.getEmail())) {
            errores.add("El email no tiene un formato válido");
        }
        if (!Validaciones.estaVacio(contacto.getTelefono()) && !Validaciones.esTelefono(contacto.getTelefono())) {
            errores.add("El teléfono solo puede tener números, espacios, +, - y paréntesis");
        }
        if (!Validaciones.estaVacio(contacto.getLinkedin()) && !Validaciones.esUrl(contacto.getLinkedin())) {
            errores.add("El perfil de LinkedIn debe empezar por http:// o https://");
        }
        if (Validaciones.estaVacio(contacto.getEmail()) && Validaciones.estaVacio(contacto.getTelefono())) {
            errores.add("Indica al menos un email o un teléfono");
        }
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
    }
}
