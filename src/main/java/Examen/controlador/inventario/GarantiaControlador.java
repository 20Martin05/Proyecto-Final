package Examen.controlador.inventario;

import Examen.modelo.ventas.*;
import Examen.modelo.inventario.*;
import Examen.modelo.compras.*;
import Examen.modelo.organizacion.*;


import Examen.vista.VentanaEmpresa;

import javax.swing.table.DefaultTableModel;
import java.util.List;

public class GarantiaControlador {
    private final VentanaEmpresa vista;

    public GarantiaControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLGA, texto, etiquetas);
    }

    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Código", "Descripción", "Meses", "Tipo", "Producto ID", "Estado"}, 0);
    }

    private void llenar(DefaultTableModel modelo, List<Garantia> garantias) {
        for (Garantia garantia : garantias) {
            agregarFila(modelo, garantia);
        }
    }

    private void agregarFila(DefaultTableModel modelo, Garantia garantia) {
        modelo.addRow(new Object[]{
                garantia.getId(),
                garantia.getCodigo(),
                garantia.getDescripcion(),
                garantia.getMesesCobertura(),
                garantia.getTipo(),
                garantia.getProducto() == null ? null : garantia.getProducto().getId(),
                garantia.isEstado()
        });
    }
}
