package Examen.controlador.compras;

import Examen.modelo.ventas.*;
import Examen.modelo.inventario.*;
import Examen.modelo.compras.*;
import Examen.modelo.organizacion.*;


import Examen.vista.VentanaEmpresa;

import javax.swing.table.DefaultTableModel;
import java.util.List;

public class ProveedorControlador {
    private final VentanaEmpresa vista;

    public ProveedorControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLPV, texto, etiquetas);
    }

    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "RUC", "Nombre", "Teléfono", "Correo", "Dirección", "Estado"}, 0);
    }

    private void llenar(DefaultTableModel modelo, List<Proveedor> proveedores) {
        for (Proveedor proveedor : proveedores) {
            agregarFila(modelo, proveedor);
        }
    }

    private void agregarFila(DefaultTableModel modelo, Proveedor proveedor) {
        modelo.addRow(new Object[]{
                proveedor.getId(),
                proveedor.getRuc(),
                proveedor.getNombre(),
                proveedor.getTelefono(),
                proveedor.getCorreo(),
                proveedor.getDireccion(),
                proveedor.isEstado()
        });
    }
}
