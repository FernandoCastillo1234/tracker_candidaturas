package com.tracker.controller;

import com.tracker.util.Formatos;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

import java.time.LocalDate;

final class ColumnasTabla {

    private ColumnasTabla() {
    }

    static <S> Callback<TableColumn<S, LocalDate>, TableCell<S, LocalDate>> fecha() {
        return columna -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate fecha, boolean vacia) {
                super.updateItem(fecha, vacia);
                setText(vacia ? null : Formatos.fecha(fecha));
            }
        };
    }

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
