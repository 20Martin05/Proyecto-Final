package Examen.controlador.compras;

import Examen.modelo.compras.Compra;
import Examen.modelo.compras.Proveedor;
import Examen.modelo.organizacion.Sucursal;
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
 * Gestiona compras mediante CRUD y consultas JPQL.
 */
public class CompraControlador {
    private final VentanaEmpresa vista;

    public CompraControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLCO, texto, etiquetas);
    }

    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Número", "Fecha", "Total", "Proveedor ID", "Sucursal ID", "Estado"}, 0);
    }

    private void llenar(DefaultTableModel modelo, List<Compra> compras) {
        for (Compra compra : compras) {
            agregarFila(modelo, compra);
        }
    }

    private void agregarFila(DefaultTableModel modelo, Compra compra) {
        modelo.addRow(new Object[]{
                compra.getId(),
                compra.getNumero(),
                compra.getFecha(),
                compra.getTotal(),
                compra.getProveedor() == null ? null : compra.getProveedor().getId(),
                compra.getSucursal() == null ? null : compra.getSucursal().getId(),
                compra.getEstado()
        });
    }

    public void COlistar() {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_COTabla.setRowSorter(null);
        vista.tbl_COTabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            llenar(modelo, em.createQuery("FROM Compra c ORDER BY c.id ASC", Compra.class).getResultList());
        }
        vista.tbl_COTabla.setModel(modelo);
    }

    private boolean camposValidos(String numero, String fecha, String total, String proveedorId, String sucursalId) {
        if (numero.isBlank() || fecha.isBlank() || total.isBlank() || proveedorId.isBlank() || sucursalId.isBlank()) {
            JOptionPane.showMessageDialog(vista, "Número, Fecha, Total, Proveedor y Sucursal son obligatorios.");
            return false;
        }
        return true;
    }

    public void COguardar() {
        String numero = vista.txt_CONumero.getText().trim();
        String fecha = vista.txt_COFecha.getText().trim();
        String totalStr = vista.txt_COTotal.getText().trim();
        String proveedorIdStr = vista.txt_COProveedor.getText().trim();
        String sucursalIdStr = vista.txt_COSucursal.getText().trim();
        if (!camposValidos(numero, fecha, totalStr, proveedorIdStr, sucursalIdStr)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            BigDecimal total = new BigDecimal(totalStr);
            LocalDate f = LocalDate.parse(fecha);
            int idProv = Integer.parseInt(proveedorIdStr);
            int idSuc = Integer.parseInt(sucursalIdStr);

            Proveedor prov = em.find(Proveedor.class, idProv);
            if (prov == null) {
                JOptionPane.showMessageDialog(vista, "El proveedor con ID " + idProv + " no existe.");
                return;
            }
            Sucursal suc = em.find(Sucursal.class, idSuc);
            if (suc == null) {
                JOptionPane.showMessageDialog(vista, "La sucursal con ID " + idSuc + " no existe.");
                return;
            }

            Compra nueva = new Compra();
            nueva.setNumero(numero.toUpperCase());
            nueva.setFecha(f);
            nueva.setTotal(total);
            nueva.setProveedor(prov);
            nueva.setSucursal(suc);
            nueva.setEstado("Recibida");

            tx.begin();
            em.persist(nueva);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Compra guardada con éxito");
            COlistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo guardar la compra: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void COactualizar() {
        int id = idSeleccionado();
        if (id == -1) return;

        String numero = vista.txt_CONumero.getText().trim();
        String fecha = vista.txt_COFecha.getText().trim();
        String totalStr = vista.txt_COTotal.getText().trim();
        String proveedorIdStr = vista.txt_COProveedor.getText().trim();
        String sucursalIdStr = vista.txt_COSucursal.getText().trim();
        if (!camposValidos(numero, fecha, totalStr, proveedorIdStr, sucursalIdStr)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            BigDecimal total = new BigDecimal(totalStr);
            LocalDate f = LocalDate.parse(fecha);
            int idProv = Integer.parseInt(proveedorIdStr);
            int idSuc = Integer.parseInt(sucursalIdStr);

            tx.begin();
            Compra compra = em.find(Compra.class, id);
            if (compra == null) throw new IllegalStateException("La compra ya no existe");

            Proveedor prov = em.find(Proveedor.class, idProv);
            if (prov == null) {
                JOptionPane.showMessageDialog(vista, "El proveedor con ID " + idProv + " no existe.");
                return;
            }
            Sucursal suc = em.find(Sucursal.class, idSuc);
            if (suc == null) {
                JOptionPane.showMessageDialog(vista, "La sucursal con ID " + idSuc + " no existe.");
                return;
            }

            compra.setNumero(numero.toUpperCase());
            compra.setFecha(f);
            compra.setTotal(total);
            compra.setProveedor(prov);
            compra.setSucursal(suc);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Compra actualizada con éxito");
            COlistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo actualizar la compra: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void COeliminar() {
        int id = idSeleccionado();
        if (id == -1) return;

        if (JOptionPane.showConfirmDialog(vista, "¿Estás seguro de eliminar esta compra?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Compra compra = em.find(Compra.class, id);
            if (compra != null) em.remove(compra);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Compra eliminada con éxito");
            COlistar();
        } catch (RuntimeException ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo eliminar la compra: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void COlimpiar() {
        vista.txt_CONumero.setText("");
        vista.txt_COFecha.setText("");
        vista.txt_COTotal.setText("");
        vista.txt_COProveedor.setText("");
        vista.txt_COSucursal.setText("");
    }

    private int idSeleccionado() {
        int filaVista = vista.tbl_COTabla.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona una compra de la tabla primero");
            return -1;
        }
        return ((Number) vista.tbl_COTabla.getValueAt(vista.tbl_COTabla.convertRowIndexToModel(filaVista), 0)).intValue();
    }

    /**
     * Ejecuta la consulta JPQL de todas las compras.
     */
    public void COTodas() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Compra> compras = em.createQuery("SELECT c FROM Compra c ORDER BY c.id ASC", Compra.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Compra c : compras)
                resultado.append(" - ID: ").append(c.getId()).append(" - Número: ").append(c.getNumero()).append(" - Total: ").append(c.getTotal()).append(" - Estado: ").append(c.getEstado()).append("\n");
            mostrarResultado(resultado.toString(), "ID", "Número", "Total", "Estado");
        }
    }

    /**
     * Ejecuta la consulta/listado correspondiente a la entidad.
     */
    public void CORecibidas() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Compra> compras = em.createQuery("SELECT c FROM Compra c WHERE c.estado = :estado ORDER BY c.fecha DESC", Compra.class).setParameter("estado", "Recibida").getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Compra c : compras)
                resultado.append(" - Número: ").append(c.getNumero()).append(" - Fecha: ").append(c.getFecha()).append(" - Total: ").append(c.getTotal()).append("\n");
            mostrarResultado(resultado.toString(), "Número", "Fecha", "Total");
        }
    }

    /**
     * Ejecuta la consulta/listado correspondiente a la entidad.
     */
    public void COMayorTotal() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Compra> compras = em.createQuery("SELECT c FROM Compra c ORDER BY c.total DESC", Compra.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Compra c : compras)
                resultado.append(" - Número: ").append(c.getNumero()).append(" - Total: ").append(c.getTotal()).append("\n");
            mostrarResultado(resultado.toString(), "Número", "Total");
        }
    }

    /**
     * Ejecuta la consulta/listado correspondiente a la entidad.
     */
    public void COPorProveedor() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Object[]> compras = em.createQuery("SELECT c.proveedor.nombre, COUNT(c), SUM(c.total) FROM Compra c GROUP BY c.proveedor.nombre ORDER BY SUM(c.total) DESC", Object[].class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Object[] c : compras)
                resultado.append(" - Proveedor: ").append(c[0]).append(" - Compras: ").append(c[1]).append(" - Total: ").append(c[2]).append("\n");
            mostrarResultado(resultado.toString(), "Proveedor", "Compras", "Total");
        }
    }
}
