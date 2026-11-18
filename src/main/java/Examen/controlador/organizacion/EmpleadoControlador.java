package Examen.controlador.organizacion;

import Examen.modelo.ventas.*;
import Examen.modelo.inventario.*;
import Examen.modelo.compras.*;
import Examen.modelo.organizacion.*;


import Examen.vista.VentanaEmpresa;

import javax.swing.table.DefaultTableModel;
import java.util.List;

public class EmpleadoControlador {
    private final VentanaEmpresa vista;

    public EmpleadoControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLEM, texto, etiquetas);
    }

    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Nombre", "Apellido", "Cédula", "Cargo", "Salario", "Sucursal ID", "Estado"}, 0);
    }

    private void llenar(DefaultTableModel modelo, List<Empleado> empleados) {
        for (Empleado empleado : empleados) {
            agregarFila(modelo, empleado);
        }
    }

    private void agregarFila(DefaultTableModel modelo, Empleado empleado) {
        modelo.addRow(new Object[]{
                empleado.getId(),
                empleado.getNombre(),
                empleado.getApellido(),
                empleado.getCedula(),
                empleado.getCargo(),
                empleado.getSalario(),
                empleado.getSucursal() == null ? null : empleado.getSucursal().getId(),
                empleado.isEstado()
        });
    }
}
