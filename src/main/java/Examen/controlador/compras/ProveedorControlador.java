package Examen.controlador.compras;

import Examen.modelo.compras.Proveedor;
import Examen.util.ConexionJPA;
import Examen.vista.VentanaEmpresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

/**
 * Gestiona proveedores y compras relacionadas.
 */
public class ProveedorControlador {
    private final VentanaEmpresa vista;

    public ProveedorControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    private String capitalizar(String texto) {
        if (texto == null || texto.isBlank()) return "";
        String[] palabras = texto.trim().toLowerCase().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String p : palabras) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1));
        }
        return sb.toString();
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
                proveedor.getEstado()
        });
    }

    public void PVlistar() {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_PVTabla.setRowSorter(null);
        vista.tbl_PVTabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            llenar(modelo, em.createQuery("FROM Proveedor pr ORDER BY pr.id ASC", Proveedor.class).getResultList());
        }
        vista.tbl_PVTabla.setModel(modelo);
    }

    private boolean camposValidos(String ruc, String nombre, String telefono, String correo, String direccion) {
        if (ruc.isBlank() || nombre.isBlank() || telefono.isBlank() || correo.isBlank() || direccion.isBlank()) {
            JOptionPane.showMessageDialog(vista, "Ruc, Nombre, Teléfono, Correo, Dirección son obligatorios.");
            return false;
        }
        return true;
    }

    public void PVguardar() {
        String ruc = vista.txt_PVRuc.getText().trim();
        String nombre = vista.txt_PVNombre.getText().trim();
        String telefono = vista.txt_PVTelefono.getText().trim();
        String correo = vista.txt_PVCorreo.getText().trim();
        String direccion = vista.txt_PVDireccion.getText().trim();
        if (!camposValidos(ruc, nombre, telefono, correo, direccion)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            Proveedor nuevo = new Proveedor();
            nuevo.setRuc(capitalizar(ruc));
            nuevo.setNombre(capitalizar(nombre));
            nuevo.setTelefono(capitalizar(telefono));
            nuevo.setCorreo(capitalizar(correo));
            nuevo.setDireccion(capitalizar(direccion));

            tx.begin();
            em.persist(nuevo);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Guardado con éxito");
            PVlistar();
        } catch (RuntimeException ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo guardar el proveedor: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void PVactualizar() {
        int id = idSeleccionado();
        if (id == -1) return;

        String ruc = vista.txt_PVRuc.getText().trim();
        String nombre = vista.txt_PVNombre.getText().trim();
        String telefono = vista.txt_PVTelefono.getText().trim();
        String correo = vista.txt_PVCorreo.getText().trim();
        String direccion = vista.txt_PVDireccion.getText().trim();
        if (!camposValidos(ruc, nombre, telefono, correo, direccion)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Proveedor proveedor = em.find(Proveedor.class, id);
            if (proveedor == null) throw new IllegalStateException("El proveedor ya no existe");
            proveedor.setRuc(capitalizar(ruc));
            proveedor.setNombre(capitalizar(nombre));
            proveedor.setTelefono(capitalizar(telefono));
            proveedor.setCorreo(capitalizar(correo));
            proveedor.setDireccion(capitalizar(direccion));
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Actualizado con éxito");
            PVlistar();
        } catch (RuntimeException ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo actualizar el proveedor: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void PVeliminar() {
        int id = idSeleccionado();
        if (id == -1) return;

        if (JOptionPane.showConfirmDialog(vista, "¿Estás seguro de eliminar este proveedor?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Proveedor proveedor = em.find(Proveedor.class, id);
            if (proveedor != null) em.remove(proveedor);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Eliminado con éxito");
            PVlistar();
        } catch (RuntimeException ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo eliminar el proveedor: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void Plimpiar() {
        vista.txt_PVRuc.setText("");
        vista.txt_PVNombre.setText("");
        vista.txt_PVTelefono.setText("");
        vista.txt_PVCorreo.setText("");
        vista.txt_PVDireccion.setText("");
    }

    private int idSeleccionado() {
        int filaVista = vista.tbl_PVTabla.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona un proveedor de la tabla primero");
            return -1;
        }
        return ((Number) vista.tbl_PVTabla.getValueAt(vista.tbl_PVTabla.convertRowIndexToModel(filaVista), 0)).intValue();
    }

    /**
     * Muestra todos los proveedores registrados.
     */
    public void PVTodos() {
        PVlistar();
    }

    /**
     * Consulta proveedores activos.
     */
    public void PVActivos() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Proveedor> lista = em.createQuery("SELECT p FROM Proveedor p WHERE p.estado = true ORDER BY p.nombre", Proveedor.class).getResultList();
            StringBuilder texto = new StringBuilder();
            lista.forEach(p -> texto.append(p.getId()).append(" - ").append(p.getNombre()).append(" - ").append(p.getCorreo()).append("\n"));
            mostrarResultado(texto.toString(), "ID", "Nombre", "Correo");
        }
    }

    /**
     * Consulta proveedores que tienen compras asociadas.
     */
    public void PVConCompras() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Object[]> lista = em.createQuery(
                    "SELECT c.proveedor.nombre, COUNT(c) FROM Compra c GROUP BY c.proveedor.id, c.proveedor.nombre ORDER BY COUNT(c) DESC",
                    Object[].class
            ).getResultList();
            StringBuilder texto = new StringBuilder();
            lista.forEach(p -> texto.append(p[0]).append(" - compras: ").append(p[1]).append("\n"));
            mostrarResultado(texto.toString(), "Proveedor", "Compras");
        }
    }

    /**
     * Consulta proveedores ordenados alfabéticamente por ciudad/dirección.
     */
    public void PVPorCiudad() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Proveedor> lista = em.createQuery("SELECT p FROM Proveedor p ORDER BY p.direccion, p.nombre", Proveedor.class).getResultList();
            StringBuilder texto = new StringBuilder();
            lista.forEach(p -> texto.append(p.getNombre()).append(" - ").append(p.getDireccion()).append("\n"));
            mostrarResultado(texto.toString(), "Proveedor", "Dirección");
        }
    }
}
