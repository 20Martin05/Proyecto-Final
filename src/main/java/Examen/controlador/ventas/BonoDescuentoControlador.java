package Examen.controlador.ventas;

import Examen.modelo.ventas.BonoDescuento;
import Examen.modelo.ventas.Factura;
import Examen.util.ConexionJPA;
import Examen.vista.VentanaEmpresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Gestiona bonos, porcentajes y vigencias.
 */
public class BonoDescuentoControlador {
    private final VentanaEmpresa vista;

    public BonoDescuentoControlador(VentanaEmpresa vista) {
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
        vista.mostrarResultado(vista.tbl_JPQLBD, texto, etiquetas);
    }

    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Código", "Descripción", "Porcentaje", "Monto Mínimo", "Inicio", "Fin", "Estado"}, 0);
    }

    private void llenar(DefaultTableModel modelo, List<BonoDescuento> bonos) {
        for (BonoDescuento bono : bonos) {
            agregarFila(modelo, bono, null);
        }
    }

    private void agregarFila(DefaultTableModel modelo, BonoDescuento bono, Factura factura) {
        modelo.addRow(new Object[]{
                bono.getId(),
                bono.getCodigo(),
                bono.getDescripcion(),
                bono.getPorcentaje(),
                bono.getMontoMinimo(),
                bono.getFechaInicio(),
                bono.getFechaFin(),
                bono.getEstado()
        });
    }

    public void BDlistar() {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_BDTabla.setRowSorter(null);
        vista.tbl_BDTabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            llenar(modelo, em.createQuery("FROM BonoDescuento b ORDER BY b.id ASC", BonoDescuento.class).getResultList());
        }
        vista.tbl_BDTabla.setModel(modelo);
    }

    private boolean camposValidos(String codigo, String descripcion, String porcentaje, String montoMinimo) {
        if (codigo.isBlank() || descripcion.isBlank() || porcentaje.isBlank() || montoMinimo.isBlank()) {
            JOptionPane.showMessageDialog(vista, "Código, Descripción, Porcentaje y Monto Mínimo son obligatorios.");
            return false;
        }
        return true;
    }

    public void BDguardar() {
        String codigo = vista.txt_BDCodigo.getText().trim();
        String descripcion = vista.txt_BDDescripcion.getText().trim();
        String porcentajeStr = vista.txt_BDPorcentaje.getText().trim();
        String montoMinimoStr = vista.txt_BDMontoMinimo.getText().trim();
        if (!camposValidos(codigo, descripcion, porcentajeStr, montoMinimoStr)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            BigDecimal porcentaje = new BigDecimal(porcentajeStr);
            BigDecimal montoMinimo = new BigDecimal(montoMinimoStr);

            BonoDescuento nuevo = new BonoDescuento();
            nuevo.setCodigo(codigo.toUpperCase());
            nuevo.setDescripcion(capitalizar(descripcion));
            nuevo.setPorcentaje(porcentaje);
            nuevo.setMontoMinimo(montoMinimo);
            nuevo.setFechaInicio(LocalDate.now());
            nuevo.setFechaFin(LocalDate.now().plusMonths(3));
            nuevo.setEstado(true);

            tx.begin();
            em.persist(nuevo);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Bono de descuento guardado con éxito");
            BDlistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo guardar el bono de descuento: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void BDactualizar() {
        int id = idSeleccionado();
        if (id == -1) return;

        String codigo = vista.txt_BDCodigo.getText().trim();
        String descripcion = vista.txt_BDDescripcion.getText().trim();
        String porcentajeStr = vista.txt_BDPorcentaje.getText().trim();
        String montoMinimoStr = vista.txt_BDMontoMinimo.getText().trim();
        if (!camposValidos(codigo, descripcion, porcentajeStr, montoMinimoStr)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            BigDecimal porcentaje = new BigDecimal(porcentajeStr);
            BigDecimal montoMinimo = new BigDecimal(montoMinimoStr);

            tx.begin();
            BonoDescuento bono = em.find(BonoDescuento.class, id);
            if (bono == null) throw new IllegalStateException("El bono ya no existe");

            bono.setCodigo(codigo.toUpperCase());
            bono.setDescripcion(capitalizar(descripcion));
            bono.setPorcentaje(porcentaje);
            bono.setMontoMinimo(montoMinimo);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Bono de descuento actualizado con éxito");
            BDlistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo actualizar el bono de descuento: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void BDeliminar() {
        int id = idSeleccionado();
        if (id == -1) return;

        if (JOptionPane.showConfirmDialog(vista, "¿Estás seguro de eliminar este bono de descuento?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            BonoDescuento bono = em.find(BonoDescuento.class, id);
            if (bono != null) em.remove(bono);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Bono de descuento eliminado con éxito");
            BDlistar();
        } catch (RuntimeException ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo eliminar el bono de descuento: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void BDlimpiar() {
        vista.txt_BDCodigo.setText("");
        vista.txt_BDDescripcion.setText("");
        vista.txt_BDPorcentaje.setText("");
        vista.txt_BDMontoMinimo.setText("");
        vista.txt_BDFechaVigencia.setText("");
    }

    private int idSeleccionado() {
        int filaVista = vista.tbl_BDTabla.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona un bono de la tabla primero");
            return -1;
        }
        return ((Number) vista.tbl_BDTabla.getValueAt(vista.tbl_BDTabla.convertRowIndexToModel(filaVista), 0)).intValue();
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void BDTodos() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<BonoDescuento> registros = em.createQuery("SELECT b FROM BonoDescuento b ORDER BY b.id ASC", BonoDescuento.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (BonoDescuento registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "BonoDescuento");
        }
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void BDActivos() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<BonoDescuento> registros = em.createQuery("SELECT b FROM BonoDescuento b ORDER BY b.id ASC", BonoDescuento.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (BonoDescuento registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "BonoDescuento");
        }
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void BDMayorPorcentaje() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<BonoDescuento> registros = em.createQuery("SELECT b FROM BonoDescuento b ORDER BY b.id ASC", BonoDescuento.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (BonoDescuento registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "BonoDescuento");
        }
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void BDVigentes() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<BonoDescuento> registros = em.createQuery("SELECT b FROM BonoDescuento b ORDER BY b.id ASC", BonoDescuento.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (BonoDescuento registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "BonoDescuento");
        }
    }
}
