package Examen.controlador.ventas;

import Examen.modelo.ventas.*;
import Examen.modelo.inventario.*;
import Examen.modelo.compras.*;
import Examen.modelo.organizacion.*;



import Examen.vista.VentanaEmpresa;

import javax.swing.table.DefaultTableModel;
import java.util.List;

public class BonoDescuentoControlador {
    private final VentanaEmpresa vista;

    public BonoDescuentoControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLBD, texto, etiquetas);
    }

    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Código", "Descripción", "Porcentaje", "Monto Mínimo", "Inicio", "Fin", "Estado"}, 0);
    }

    private void llenar(DefaultTableModel modelo, List<BonoDescuento> bonos) {
        for (BonoDescuento bono : bonos) {
            if (bono.getFacturas().isEmpty()) {
                agregarFila(modelo, bono, null);
            } else {
                for (Factura factura : bono.getFacturas()) {
                    agregarFila(modelo, bono, factura);
                }
            }
        }
    }

    private void agregarFila(DefaultTableModel modelo, BonoDescuento bono, Factura factura) {
        modelo.addRow(new Object[]{
                bono.getId(),
                bono.getCodigo(),
                bono.getDescripcion(),
                bono.getPorcentaje(),
                bono.getMontoMinimo(),
                bono.getFechaInicio(),
                bono.getFechaFin(),
                bono.isEstado()
        });
    }
}
