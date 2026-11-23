package com.tracker.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Empresa a la que se envían candidaturas.
 */
public class Empresa {

    private int id;
    private String nombre;
    private String sector;
    private String web;
    private LocalDate fechaRegistro;
    private int numOfertas;

    public Empresa() {
    }

    public Empresa(int id, String nombre, String sector, String web, LocalDate fechaRegistro) {
        this.id = id;
        this.nombre = nombre;
        this.sector = sector;
        this.web = web;
        this.fechaRegistro = fechaRegistro;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getSector() {
        return sector;
    }

    public void setSector(String sector) {
        this.sector = sector;
    }

    public String getWeb() {
        return web;
    }

    public void setWeb(String web) {
        this.web = web;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    /**
     * @return número de ofertas asociadas (solo informativo, calculado en las consultas)
     */
    public int getNumOfertas() {
        return numOfertas;
    }

    public void setNumOfertas(int numOfertas) {
        this.numOfertas = numOfertas;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Empresa empresa)) return false;
        return id == empresa.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
