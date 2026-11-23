package Examen.controlador.ventas;

import Examen.modelo.ventas.Cliente;
import Examen.modelo.ventas.Cotizacion;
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
 * Gestiona cotizaciones y totales.
 */
public class CotizacionControlador {
    private final VentanaEmpresa vista;

    public CotizacionControlador(VentanaEmpresa vista) {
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
        vista.mostrarResultado(vista.tbl_JPQLCT, texto, etiquetas);
    }

    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Número", "Fecha", "Total", "Cliente ID", "Validez", "Estado"}, 0);
    }

    private void llenar(DefaultTableModel modelo, List<Cotizacion> cotizaciones) {
        for (Cotizacion cotizacion : cotizaciones) {
            agregarFila(modelo, cotizacion);
        }
    }

    private void agregarFila(DefaultTableModel modelo, Cotizacion cotizacion) {
        modelo.addRow(new Object[]{
                cotizacion.getId(),
                cotizacion.getNumero(),
                cotizacion.getFecha(),
                cotizacion.getTotal(),
                cotizacion.getCliente() == null ? null : cotizacion.getCliente().getId(),
                cotizacion.getValidez(),
                cotizacion.getEstado()
        });
    }

    public void CTlistar() {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_CTTabla.setRowSorter(null);
        vista.tbl_CTTabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            llenar(modelo, em.createQuery("FROM Cotizacion c ORDER BY c.id ASC", Cotizacion.class).getResultList());
        }
        vista.tbl_CTTabla.setModel(modelo);
    }

    private boolean camposValidos(String numero, String fecha, String total, String clienteId, String validez) {
        if (numero.isBlank() || fecha.isBlank() || total.isBlank() || clienteId.isBlank() || validez.isBlank()) {
            JOptionPane.showMessageDialog(vista, "Número, Fecha, Total, Cliente y Validez son obligatorios.");
            return false;
        }
        return true;
    }

    public void CTguardar() {
        String numero = vista.txt_CTNumero.getText().trim();
        String fecha = vista.txt_CTFecha.getText().trim();
        String totalStr = vista.txt_CTTotal.getText().trim();
        String clienteIdStr = vista.txt_CTCliente.getText().trim();
        String validezStr = vista.txt_CTValidez.getText().trim();
        if (!camposValidos(numero, fecha, totalStr, clienteIdStr, validezStr)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            BigDecimal total = new BigDecimal(totalStr);
            LocalDate f = LocalDate.parse(fecha);
            int idCli = Integer.parseInt(clienteIdStr);
            int validez = Integer.parseInt(validezStr);

            Cliente cli = em.find(Cliente.class, idCli);
            if (cli == null) {
                JOptionPane.showMessageDialog(vista, "El cliente con ID " + idCli + " no existe.");
                return;
            }

            Cotizacion nueva = new Cotizacion();
            nueva.setNumero(numero.toUpperCase());
            nueva.setFecha(f);
            nueva.setTotal(total);
            nueva.setCliente(cli);
            nueva.setValidez(validez);
            nueva.setEstado("Vigente");

            tx.begin();
            em.persist(nueva);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Cotización guardada con éxito");
            CTlistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo guardar la cotización: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void CTactualizar() {
        int id = idSeleccionado();
        if (id == -1) return;

        String numero = vista.txt_CTNumero.getText().trim();
        String fecha = vista.txt_CTFecha.getText().trim();
        String totalStr = vista.txt_CTTotal.getText().trim();
        String clienteIdStr = vista.txt_CTCliente.getText().trim();
        String validezStr = vista.txt_CTValidez.getText().trim();
        if (!camposValidos(numero, fecha, totalStr, clienteIdStr, validezStr)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            BigDecimal total = new BigDecimal(totalStr);
            LocalDate f = LocalDate.parse(fecha);
            int idCli = Integer.parseInt(clienteIdStr);
            int validez = Integer.parseInt(validezStr);

            tx.begin();
            Cotizacion cotizacion = em.find(Cotizacion.class, id);
            if (cotizacion == null) throw new IllegalStateException("La cotización ya no existe");

            Cliente cli = em.find(Cliente.class, idCli);
            if (cli == null) {
                JOptionPane.showMessageDialog(vista, "El cliente con ID " + idCli + " no existe.");
                return;
            }

            cotizacion.setNumero(numero.toUpperCase());
            cotizacion.setFecha(f);
            cotizacion.setTotal(total);
            cotizacion.setCliente(cli);
            cotizacion.setValidez(validez);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Cotización actualizada con éxito");
            CTlistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo actualizar la cotización: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void CTeliminar() {
        int id = idSeleccionado();
        if (id == -1) return;

        if (JOptionPane.showConfirmDialog(vista, "¿Estás seguro de eliminar esta cotización?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Cotizacion cotizacion = em.find(Cotizacion.class, id);
            if (cotizacion != null) em.remove(cotizacion);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Cotización eliminada con éxito");
            CTlistar();
        } catch (RuntimeException ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo eliminar la cotización: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void CTlimpiar() {
        vista.txt_CTNumero.setText("");
        vista.txt_CTFecha.setText("");
        vista.txt_CTTotal.setText("");
        vista.txt_CTCliente.setText("");
        vista.txt_CTValidez.setText("");
    }

    private int idSeleccionado() {
        int filaVista = vista.tbl_CTTabla.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona una cotización de la tabla primero");
            return -1;
        }
        return ((Number) vista.tbl_CTTabla.getValueAt(vista.tbl_CTTabla.convertRowIndexToModel(filaVista), 0)).intValue();
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void CTTodas() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Cotizacion> registros = em.createQuery("SELECT c FROM Cotizacion c ORDER BY c.id ASC", Cotizacion.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Cotizacion registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "Cotizacion");
        }
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void CTVigentes() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Cotizacion> registros = em.createQuery("SELECT c FROM Cotizacion c ORDER BY c.id ASC", Cotizacion.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Cotizacion registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "Cotizacion");
        }
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void CTMayorTotal() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Cotizacion> registros = em.createQuery("SELECT c FROM Cotizacion c ORDER BY c.id ASC", Cotizacion.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Cotizacion registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "Cotizacion");
        }
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void CTPorCliente() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Cotizacion> registros = em.createQuery("SELECT c FROM Cotizacion c ORDER BY c.id ASC", Cotizacion.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Cotizacion registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "Cotizacion");
        }
    }
}
