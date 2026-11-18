package Examen.controlador.ventas;

import Examen.modelo.ventas.*;
import Examen.modelo.inventario.*;
import Examen.modelo.compras.*;
import Examen.modelo.organizacion.*;


import Examen.vista.VentanaEmpresa;

import javax.swing.table.DefaultTableModel;
import java.util.List;

public class CotizacionControlador {
    private final VentanaEmpresa vista;

    public CotizacionControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLCT, texto, etiquetas);
    }

    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Número", "Fecha", "Total", "Cliente ID", "Validez", "Estado"}, 0);
    }

    private void llenar(DefaultTableModel modelo, List<Cotizacion> cotizaciones) {
        for (Cotizacion cotizacion : cotizaciones) {
            agregarFila(modelo, cotizacion);
        }
    }

    private void agregarFila(DefaultTableModel modelo, Cotizacion cotizacion) {
        modelo.addRow(new Object[]{
                cotizacion.getId(),
                cotizacion.getNumero(),
                cotizacion.getFecha(),
                cotizacion.getTotal(),
                cotizacion.getCliente() == null ? null : cotizacion.getCliente().getId(),
                cotizacion.getValidez(),
                cotizacion.getEstado()
        });
    }
}
