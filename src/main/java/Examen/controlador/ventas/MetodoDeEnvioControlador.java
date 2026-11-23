package Examen.controlador.ventas;

import Examen.modelo.ventas.Factura;
import Examen.modelo.ventas.MetodoDeEnvio;
import Examen.util.ConexionJPA;
import Examen.vista.VentanaEmpresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

/**
 * Gestiona métodos de envío.
 */
public class MetodoDeEnvioControlador {
    private final VentanaEmpresa vista;

    public MetodoDeEnvioControlador(VentanaEmpresa vista) {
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
        vista.mostrarResultado(vista.tbl_JPQLME, texto, etiquetas);
    }

    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Nombre", "Descripción", "Estado"}, 0);
    }

    private void llenar(DefaultTableModel modelo, List<MetodoDeEnvio> metodos) {
        for (MetodoDeEnvio metodo : metodos) {
            agregarFila(modelo, metodo, null);
        }
    }

    private void agregarFila(DefaultTableModel modelo, MetodoDeEnvio metodo, Factura factura) {
        modelo.addRow(new Object[]{
                metodo.getId(),
                metodo.getNombre(),
                metodo.getDescripcion(),
                metodo.getEstado()
        });
    }

    public void MElistar() {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_METabla.setRowSorter(null);
        vista.tbl_METabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            llenar(modelo, em.createQuery("FROM MetodoDeEnvio m ORDER BY m.id ASC", MetodoDeEnvio.class).getResultList());
        }
        vista.tbl_METabla.setModel(modelo);
    }

    private boolean camposValidos(String nombre, String descripcion) {
        if (nombre.isBlank() || descripcion.isBlank()) {
            JOptionPane.showMessageDialog(vista, "Nombre y Descripción son obligatorios.");
            return false;
        }
        return true;
    }

    public void MEguardar() {
        String nombre = vista.txt_MENombre.getText().trim();
        String descripcion = vista.txt_MEDescripcion.getText().trim();
        if (!camposValidos(nombre, descripcion)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            MetodoDeEnvio nuevo = new MetodoDeEnvio();
            nuevo.setNombre(capitalizar(nombre));
            nuevo.setDescripcion(capitalizar(descripcion));
            nuevo.setEstado(true);

            tx.begin();
            em.persist(nuevo);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Método de envío guardado con éxito");
            MElistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo guardar el método de envío: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void MEactualizar() {
        int id = idSeleccionado();
        if (id == -1) return;

        String nombre = vista.txt_MENombre.getText().trim();
        String descripcion = vista.txt_MEDescripcion.getText().trim();
        if (!camposValidos(nombre, descripcion)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            MetodoDeEnvio metodo = em.find(MetodoDeEnvio.class, id);
            if (metodo == null) throw new IllegalStateException("El método de envío ya no existe");

            metodo.setNombre(capitalizar(nombre));
            metodo.setDescripcion(capitalizar(descripcion));
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Método de envío actualizado con éxito");
            MElistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo actualizar el método de envío: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void MEeliminar() {
        int id = idSeleccionado();
        if (id == -1) return;

        if (JOptionPane.showConfirmDialog(vista, "¿Estás seguro de eliminar este método de envío?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            MetodoDeEnvio metodo = em.find(MetodoDeEnvio.class, id);
            if (metodo != null) em.remove(metodo);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Método de envío eliminado con éxito");
            MElistar();
        } catch (RuntimeException ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo eliminar el método de envío: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void MElimpiar() {
        vista.txt_MENombre.setText("");
        vista.txt_MEDescripcion.setText("");
        vista.txt_MECosto.setText("");
        vista.txt_METiempoEntrega.setText("");
        vista.txt_MEEstado.setText("");
    }

    private int idSeleccionado() {
        int filaVista = vista.tbl_METabla.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona un método de envío de la tabla primero");
            return -1;
        }
        return ((Number) vista.tbl_METabla.getValueAt(vista.tbl_METabla.convertRowIndexToModel(filaVista), 0)).intValue();
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void METodos() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<MetodoDeEnvio> registros = em.createQuery("SELECT m FROM MetodoDeEnvio m ORDER BY m.id ASC", MetodoDeEnvio.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (MetodoDeEnvio registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "MetodoDeEnvio");
        }
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void MEActivos() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<MetodoDeEnvio> registros = em.createQuery("SELECT m FROM MetodoDeEnvio m ORDER BY m.id ASC", MetodoDeEnvio.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (MetodoDeEnvio registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "MetodoDeEnvio");
        }
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void MEGratuitos() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<MetodoDeEnvio> registros = em.createQuery("SELECT m FROM MetodoDeEnvio m ORDER BY m.id ASC", MetodoDeEnvio.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (MetodoDeEnvio registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "MetodoDeEnvio");
        }
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void MEMenorCosto() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<MetodoDeEnvio> registros = em.createQuery("SELECT m FROM MetodoDeEnvio m ORDER BY m.id ASC", MetodoDeEnvio.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (MetodoDeEnvio registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "MetodoDeEnvio");
        }
    }
}
