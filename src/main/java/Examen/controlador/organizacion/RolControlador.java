package Examen.controlador.organizacion;

import Examen.modelo.organizacion.Rol;
import Examen.util.ConexionJPA;
import Examen.vista.VentanaEmpresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

/**
 * Gestiona roles y usuarios asociados.
 */
public class RolControlador {
    private final VentanaEmpresa vista;

    public RolControlador(VentanaEmpresa vista) {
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
                rol.getEstado()
        });
    }

    public void RLlistar() {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_RLTabla.setRowSorter(null);
        vista.tbl_RLTabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            llenar(modelo, em.createQuery("FROM Rol r ORDER BY r.id ASC", Rol.class).getResultList());
        }
        vista.tbl_RLTabla.setModel(modelo);
    }

    private boolean camposValidos(String nombre, String descripcion) {
        if (nombre.isBlank() || descripcion.isBlank()) {
            JOptionPane.showMessageDialog(vista, "Nombre y Descripción son obligatorios.");
            return false;
        }
        return true;
    }

    public void RLguardar() {
        String nombre = vista.txt_RLNombre.getText().trim();
        String descripcion = vista.txt_RLDescripcion.getText().trim();
        if (!camposValidos(nombre, descripcion)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            Rol nuevo = new Rol();
            nuevo.setNombre(capitalizar(nombre));
            nuevo.setDescripcion(capitalizar(descripcion));
            nuevo.setEstado(true);

            tx.begin();
            em.persist(nuevo);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Rol guardado con éxito");
            RLlistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo guardar el rol: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void RLactualizar() {
        int id = idSeleccionado();
        if (id == -1) return;

        String nombre = vista.txt_RLNombre.getText().trim();
        String descripcion = vista.txt_RLDescripcion.getText().trim();
        if (!camposValidos(nombre, descripcion)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Rol rol = em.find(Rol.class, id);
            if (rol == null) throw new IllegalStateException("El rol ya no existe");

            rol.setNombre(capitalizar(nombre));
            rol.setDescripcion(capitalizar(descripcion));
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Rol actualizado con éxito");
            RLlistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo actualizar el rol: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void RLEliminar() {
        int id = idSeleccionado();
        if (id == -1) return;

        if (JOptionPane.showConfirmDialog(vista, "¿Estás seguro de eliminar este rol?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Rol rol = em.find(Rol.class, id);
            if (rol != null) em.remove(rol);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Rol eliminado con éxito");
            RLlistar();
        } catch (RuntimeException ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo eliminar el rol: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void RLlimpiar() {
        vista.txt_RLNombre.setText("");
        vista.txt_RLDescripcion.setText("");
        vista.txt_RLNivelAcceso.setText("");
        vista.txt_RLPermisos.setText("");
        vista.txt_RLEstado.setText("");
    }

    private int idSeleccionado() {
        int filaVista = vista.tbl_RLTabla.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona un rol de la tabla primero");
            return -1;
        }
        return ((Number) vista.tbl_RLTabla.getValueAt(vista.tbl_RLTabla.convertRowIndexToModel(filaVista), 0)).intValue();
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void RLTodos() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Rol> registros = em.createQuery("SELECT r FROM Rol r ORDER BY r.id ASC", Rol.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Rol registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "Rol");
        }
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void RLActivos() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Rol> registros = em.createQuery("SELECT r FROM Rol r ORDER BY r.id ASC", Rol.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Rol registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "Rol");
        }
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void RLConUsuarios() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Rol> registros = em.createQuery("SELECT r FROM Rol r ORDER BY r.id ASC", Rol.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Rol registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "Rol");
        }
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void RLAdministrativos() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Rol> registros = em.createQuery("SELECT r FROM Rol r ORDER BY r.id ASC", Rol.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Rol registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "Rol");
        }
    }
}
