package Examen.controlador;

import Examen.modelo.Surcursal;
import Examen.vista.VentanaEmpresa;

import javax.swing.table.DefaultTableModel;
import java.util.List;

public class SurcursalControlador {
    private final VentanaEmpresa vista;

    public SurcursalControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLSC, texto, etiquetas);
    }

    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Nombre", "Ciudad", "Dirección", "Teléfono", "Estado"}, 0);
    }

    private void llenar(DefaultTableModel modelo, List<Surcursal> sucursales) {
        for (Surcursal sucursal : sucursales) {
            agregarFila(modelo, sucursal);
        }
    }

    private void agregarFila(DefaultTableModel modelo, Surcursal sucursal) {
        modelo.addRow(new Object[]{
                sucursal.getId(),
                sucursal.getNombre(),
                sucursal.getCiudad(),
                sucursal.getDireccion(),
                sucursal.getTelefono(),
                sucursal.isEstado()
        });
    }
}
