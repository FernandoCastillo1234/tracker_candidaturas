package com.tracker.model;

import java.time.LocalDate;

/**
 * Criterios de búsqueda de ofertas. Todos son opcionales y se combinan con AND,
 * por lo que permite cualquier combinación (empresa + estado + salario, fecha + empresa, etc.).
 */
public class FiltroOferta {

    private String texto;
    private Integer idEmpresa;
    private EstadoOferta estado;
    private Double salarioMin;
    private Double salarioMax;
    private LocalDate fechaDesde;
    private LocalDate fechaHasta;

    /**
     * @return texto a buscar en el título (o {@code null})
     */
    public String getTexto() {
        return texto;
    }

    public FiltroOferta setTexto(String texto) {
        this.texto = texto;
        return this;
    }

    public Integer getIdEmpresa() {
        return idEmpresa;
    }

    public FiltroOferta setIdEmpresa(Integer idEmpresa) {
        this.idEmpresa = idEmpresa;
        return this;
    }

    public EstadoOferta getEstado() {
        return estado;
    }

    public FiltroOferta setEstado(EstadoOferta estado) {
        this.estado = estado;
        return this;
    }

    public Double getSalarioMin() {
        return salarioMin;
    }

    public FiltroOferta setSalarioMin(Double salarioMin) {
        this.salarioMin = salarioMin;
        return this;
    }

    public Double getSalarioMax() {
        return salarioMax;
    }

    public FiltroOferta setSalarioMax(Double salarioMax) {
        this.salarioMax = salarioMax;
        return this;
    }

    public LocalDate getFechaDesde() {
        return fechaDesde;
    }

    public FiltroOferta setFechaDesde(LocalDate fechaDesde) {
        this.fechaDesde = fechaDesde;
        return this;
    }

    public LocalDate getFechaHasta() {
        return fechaHasta;
    }

    public FiltroOferta setFechaHasta(LocalDate fechaHasta) {
        this.fechaHasta = fechaHasta;
        return this;
    }
}
