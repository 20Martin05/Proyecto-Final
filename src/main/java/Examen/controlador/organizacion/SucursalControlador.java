package Examen.controlador.organizacion;

import Examen.modelo.organizacion.Sucursal;
import Examen.util.ConexionJPA;
import Examen.vista.VentanaEmpresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

/**
 * Gestiona sucursales y empleados.
 */
public class SucursalControlador {
    private final VentanaEmpresa vista;

    public SucursalControlador(VentanaEmpresa vista) {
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
        vista.mostrarResultado(vista.tbl_JPQLSC, texto, etiquetas);
    }

    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Nombre", "Ciudad", "Dirección", "Teléfono", "Estado"}, 0);
    }

    private void llenar(DefaultTableModel modelo, List<Sucursal> sucursales) {
        for (Sucursal sucursal : sucursales) {
            agregarFila(modelo, sucursal);
        }
    }

    private void agregarFila(DefaultTableModel modelo, Sucursal sucursal) {
        modelo.addRow(new Object[]{
                sucursal.getId(),
                sucursal.getNombre(),
                sucursal.getCiudad(),
                sucursal.getDireccion(),
                sucursal.getTelefono(),
                sucursal.getEstado()
        });
    }

    public void SClistar() {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_SCTabla.setRowSorter(null);
        vista.tbl_SCTabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            llenar(modelo, em.createQuery("FROM Sucursal s ORDER BY s.id ASC", Sucursal.class).getResultList());
        }
        vista.tbl_SCTabla.setModel(modelo);
    }

    private boolean camposValidos(String nombre, String ciudad, String direccion, String telefono) {
        if (nombre.isBlank() || ciudad.isBlank() || direccion.isBlank() || telefono.isBlank()) {
            JOptionPane.showMessageDialog(vista, "Nombre, Ciudad, Dirección y Teléfono son obligatorios.");
            return false;
        }
        return true;
    }

    public void SCguardar() {
        String nombre = vista.txt_SCNombre.getText().trim();
        String ciudad = vista.txt_SCCiudad.getText().trim();
        String direccion = vista.txt_SCDireccion.getText().trim();
        String telefono = vista.txt_SCTelefono.getText().trim();
        if (!camposValidos(nombre, ciudad, direccion, telefono)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            Sucursal nueva = new Sucursal();
            nueva.setNombre(capitalizar(nombre));
            nueva.setCiudad(capitalizar(ciudad));
            nueva.setDireccion(capitalizar(direccion));
            nueva.setTelefono(telefono);
            nueva.setEstado(true);

            tx.begin();
            em.persist(nueva);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Sucursal guardada con éxito");
            SClistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo guardar la sucursal: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void SCactualizar() {
        int id = idSeleccionado();
        if (id == -1) return;

        String nombre = vista.txt_SCNombre.getText().trim();
        String ciudad = vista.txt_SCCiudad.getText().trim();
        String direccion = vista.txt_SCDireccion.getText().trim();
        String telefono = vista.txt_SCTelefono.getText().trim();
        if (!camposValidos(nombre, ciudad, direccion, telefono)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Sucursal sucursal = em.find(Sucursal.class, id);
            if (sucursal == null) throw new IllegalStateException("La sucursal ya no existe");

            sucursal.setNombre(capitalizar(nombre));
            sucursal.setCiudad(capitalizar(ciudad));
            sucursal.setDireccion(capitalizar(direccion));
            sucursal.setTelefono(telefono);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Sucursal actualizada con éxito");
            SClistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo actualizar la sucursal: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void SCeliminar() {
        int id = idSeleccionado();
        if (id == -1) return;

        if (JOptionPane.showConfirmDialog(vista, "¿Estás seguro de eliminar esta sucursal?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Sucursal sucursal = em.find(Sucursal.class, id);
            if (sucursal != null) em.remove(sucursal);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Sucursal eliminada con éxito");
            SClistar();
        } catch (RuntimeException ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo eliminar la sucursal: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void SClimpiar() {
        vista.txt_SCNombre.setText("");
        vista.txt_SCCiudad.setText("");
        vista.txt_SCDireccion.setText("");
        vista.txt_SCTelefono.setText("");
        vista.txt_SCEstado.setText("");
    }

    private int idSeleccionado() {
        int filaVista = vista.tbl_SCTabla.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona una sucursal de la tabla primero");
            return -1;
        }
        return ((Number) vista.tbl_SCTabla.getValueAt(vista.tbl_SCTabla.convertRowIndexToModel(filaVista), 0)).intValue();
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void SCTodas() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Sucursal> registros = em.createQuery("SELECT s FROM Sucursal s ORDER BY s.id ASC", Sucursal.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Sucursal registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "Sucursal");
        }
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void SCActivas() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Sucursal> registros = em.createQuery("SELECT s FROM Sucursal s ORDER BY s.id ASC", Sucursal.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Sucursal registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "Sucursal");
        }
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void SCPorCiudad() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Sucursal> registros = em.createQuery("SELECT s FROM Sucursal s ORDER BY s.id ASC", Sucursal.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Sucursal registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "Sucursal");
        }
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void SCConEmpleados() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Sucursal> registros = em.createQuery("SELECT s FROM Sucursal s ORDER BY s.id ASC", Sucursal.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Sucursal registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "Sucursal");
        }
    }
}
