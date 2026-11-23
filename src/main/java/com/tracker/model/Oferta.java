package com.tracker.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Candidatura a una oferta de empleo.
 */
public class Oferta {

    private int id;
    private Empresa empresa;
    private String titulo;
    private String descripcion;
    private EstadoOferta estado = EstadoOferta.PENDIENTE;
    private LocalDate fechaPostulacion;
    private String enlace;
    private Double salario;
    private String notas;
    private int numEntrevistas;

    public Oferta() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Empresa getEmpresa() {
        return empresa;
    }

    public void setEmpresa(Empresa empresa) {
        this.empresa = empresa;
    }

    /**
     * @return nombre de la empresa o cadena vacía si no tiene
     */
    public String getNombreEmpresa() {
        return empresa == null ? "" : empresa.getNombre();
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public EstadoOferta getEstado() {
        return estado;
    }

    public void setEstado(EstadoOferta estado) {
        this.estado = estado;
    }

    public LocalDate getFechaPostulacion() {
        return fechaPostulacion;
    }

    public void setFechaPostulacion(LocalDate fechaPostulacion) {
        this.fechaPostulacion = fechaPostulacion;
    }

    public String getEnlace() {
        return enlace;
    }

    public void setEnlace(String enlace) {
        this.enlace = enlace;
    }

    /**
     * @return salario ofrecido o {@code null} si no se conoce
     */
    public Double getSalario() {
        return salario;
    }

    public void setSalario(Double salario) {
        this.salario = salario;
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }

    /**
     * @return número de entrevistas registradas (calculado en las consultas)
     */
    public int getNumEntrevistas() {
        return numEntrevistas;
    }

    public void setNumEntrevistas(int numEntrevistas) {
        this.numEntrevistas = numEntrevistas;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Oferta oferta)) return false;
        return id == oferta.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return titulo + " (" + getNombreEmpresa() + ")";
    }
}
