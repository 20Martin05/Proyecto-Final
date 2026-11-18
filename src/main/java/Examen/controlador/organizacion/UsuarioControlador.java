package Examen.controlador.organizacion;

import Examen.modelo.ventas.*;
import Examen.modelo.inventario.*;
import Examen.modelo.compras.*;
import Examen.modelo.organizacion.*;


import Examen.vista.VentanaEmpresa;

import javax.swing.table.DefaultTableModel;
import java.util.List;

public class UsuarioControlador {
    private final VentanaEmpresa vista;

    public UsuarioControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLUS, texto, etiquetas);
    }

    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Usuario", "Email", "Rol ID", "Empleado ID", "Estado"}, 0);
    }

    private void llenar(DefaultTableModel modelo, List<Usuario> usuarios) {
        for (Usuario usuario : usuarios) {
            agregarFila(modelo, usuario);
        }
    }

    private void agregarFila(DefaultTableModel modelo, Usuario usuario) {
        modelo.addRow(new Object[]{
                usuario.getId(),
                usuario.getUsername(),
                usuario.getEmail(),
                usuario.getRol() == null ? null : usuario.getRol().getId(),
                usuario.getEmpleado() == null ? null : usuario.getEmpleado().getId(),
                usuario.isEstado()
        });
    }
}
