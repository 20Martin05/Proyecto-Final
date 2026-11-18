package Examen.controlador.ventas;

import Examen.modelo.ventas.*;
import Examen.modelo.inventario.*;
import Examen.modelo.compras.*;
import Examen.modelo.organizacion.*;



import Examen.vista.VentanaEmpresa;

import javax.swing.table.DefaultTableModel;
import java.util.List;

public class MetodoDeEnvioControlador {
    private final VentanaEmpresa vista;

    public MetodoDeEnvioControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLME, texto, etiquetas);
    }

    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Nombre", "Descripción", "Estado"}, 0);
    }

    private void llenar(DefaultTableModel modelo, List<MetodoDeEnvio> metodos) {
        for (MetodoDeEnvio metodo : metodos) {
            if (metodo.getFacturas().isEmpty()) {
                agregarFila(modelo, metodo, null);
            } else {
                for (Factura factura : metodo.getFacturas()) {
                    agregarFila(modelo, metodo, factura);
                }
            }
        }
    }

    private void agregarFila(DefaultTableModel modelo, MetodoDeEnvio metodo, Factura factura) {
        modelo.addRow(new Object[]{
                metodo.getId(),
                metodo.getNombre(),
                metodo.getDescripcion(),
                metodo.isEstado()
        });
    }
}
