package com.tracker.service;

import com.tracker.dao.EstadisticasDAO;
import com.tracker.db.GestorJpa;
import com.tracker.model.EstadoOferta;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class EstadisticasService {

    public record ConteoEmpresa(String empresa, long ofertas) {
    }

    public record ConteoEstado(EstadoOferta estado, long ofertas, double porcentaje) {
    }

    public record ConteoMes(YearMonth mes, long ofertas) {
    }

    public record Resumen(long total, long aceptadas, double porcentajeExito,
                          List<ConteoEmpresa> porEmpresa, List<ConteoEstado> porEstado, List<ConteoMes> porMes) {
    }

    private final GestorJpa jpa;
    private final EstadisticasDAO estadisticasDAO;

    public EstadisticasService(GestorJpa jpa, EstadisticasDAO estadisticasDAO) {
        this.jpa = jpa;
        this.estadisticasDAO = estadisticasDAO;
    }

    public Resumen resumen() {
        return jpa.consultar(em -> {
            long total = estadisticasDAO.totalOfertas(em);
            long aceptadas = estadisticasDAO.ofertasConEstado(em, EstadoOferta.ACEPTADO);

            List<ConteoEmpresa> porEmpresa = new ArrayList<>();
            for (Object[] fila : estadisticasDAO.ofertasPorEmpresa(em)) {
                porEmpresa.add(new ConteoEmpresa((String) fila[0], ((Number) fila[1]).longValue()));
            }

            Map<EstadoOferta, Long> conteos = new EnumMap<>(EstadoOferta.class);
            for (Object[] fila : estadisticasDAO.ofertasPorEstado(em)) {
                conteos.put((EstadoOferta) fila[0], ((Number) fila[1]).longValue());
            }
            List<ConteoEstado> porEstado = new ArrayList<>();
            for (EstadoOferta estado : EstadoOferta.values()) {
                long n = conteos.getOrDefault(estado, 0L);
                porEstado.add(new ConteoEstado(estado, n, porcentaje(n, total)));
            }

            List<ConteoMes> porMes = new ArrayList<>();
            for (Object[] fila : estadisticasDAO.ofertasPorMes(em)) {
                YearMonth mes = YearMonth.of(((Number) fila[0]).intValue(), ((Number) fila[1]).intValue());
                porMes.add(new ConteoMes(mes, ((Number) fila[2]).longValue()));
            }

            return new Resumen(total, aceptadas, porcentaje(aceptadas, total), porEmpresa, porEstado, porMes);
        });
    }

    static double porcentaje(long parte, long total) {
        return total == 0 ? 0 : Math.round(parte * 1000.0 / total) / 10.0;
    }
}
