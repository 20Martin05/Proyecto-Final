package Examen.controlador.compras;

import Examen.modelo.ventas.*;
import Examen.modelo.inventario.*;
import Examen.modelo.compras.*;
import Examen.modelo.organizacion.*;


import Examen.vista.VentanaEmpresa;

import javax.swing.table.DefaultTableModel;
import java.util.List;

public class CompraControlador {
    private final VentanaEmpresa vista;

    public CompraControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLCO, texto, etiquetas);
    }

    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Número", "Fecha", "Total", "Proveedor ID", "Sucursal ID", "Estado"}, 0);
    }

    private void llenar(DefaultTableModel modelo, List<Compra> compras) {
        for (Compra compra : compras) {
            agregarFila(modelo, compra);
        }
    }

    private void agregarFila(DefaultTableModel modelo, Compra compra) {
        modelo.addRow(new Object[]{
                compra.getId(),
                compra.getNumero(),
                compra.getFecha(),
                compra.getTotal(),
                compra.getProveedor() == null ? null : compra.getProveedor().getId(),
                compra.getSucursal() == null ? null : compra.getSucursal().getId(),
                compra.getEstado()
        });
    }
}
