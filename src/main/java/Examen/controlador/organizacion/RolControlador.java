package Examen.controlador.organizacion;

import Examen.modelo.ventas.*;
import Examen.modelo.inventario.*;
import Examen.modelo.compras.*;
import Examen.modelo.organizacion.*;


import Examen.vista.VentanaEmpresa;

import javax.swing.table.DefaultTableModel;
import java.util.List;

public class RolControlador {
    private final VentanaEmpresa vista;

    public RolControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLRL, texto, etiquetas);
    }

    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Nombre", "Descripción", "Estado"}, 0);
    }

    private void llenar(DefaultTableModel modelo, List<Rol> roles) {
        for (Rol rol : roles) {
            agregarFila(modelo, rol);
        }
    }

    private void agregarFila(DefaultTableModel modelo, Rol rol) {
        modelo.addRow(new Object[]{
                rol.getId(),
                rol.getNombre(),
                rol.getDescripcion(),
                rol.isEstado()
        });
    }
}
