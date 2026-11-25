package com.tracker.controller;

import com.tracker.util.Formatos;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

import java.time.LocalDate;

/**
 * Fábricas de celdas reutilizables para dar formato a las columnas de las tablas.
 */
final class ColumnasTabla {

    private ColumnasTabla() {
    }

    /**
     * @param <S> tipo de la fila
     * @return fábrica que muestra fechas como dd/MM/yyyy
     */
    static <S> Callback<TableColumn<S, LocalDate>, TableCell<S, LocalDate>> fecha() {
        return columna -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate fecha, boolean vacia) {
                super.updateItem(fecha, vacia);
                setText(vacia ? null : Formatos.fecha(fecha));
            }
        };
    }

    /**
     * @param <S> tipo de la fila
     * @return fábrica que muestra salarios en euros, alineados a la derecha
     */
    static <S> Callback<TableColumn<S, Double>, TableCell<S, Double>> salario() {
        return columna -> new TableCell<>() {
            @Override
            protected void updateItem(Double salario, boolean vacia) {
                super.updateItem(salario, vacia);
                setText(vacia ? null : Formatos.salario(salario));
                setStyle("-fx-alignment: CENTER-RIGHT;");
            }
        };
    }
}
