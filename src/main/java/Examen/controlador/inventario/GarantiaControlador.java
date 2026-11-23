package Examen.controlador.inventario;

import Examen.modelo.inventario.Garantia;
import Examen.modelo.inventario.Productos;
import Examen.util.ConexionJPA;
import Examen.vista.VentanaEmpresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

/**
 * Gestiona garantías y coberturas.
 */
public class GarantiaControlador {
    private final VentanaEmpresa vista;

    public GarantiaControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    private String capitalizar(String texto) {
        if (texto == null || texto.isBlank()) return "";
        String[] palabras = texto.trim().toLowerCase().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String p : palabras) {
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1));
        }
        return sb.toString();
    }

    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLGA, texto, etiquetas);
    }

    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Código", "Descripción", "Meses", "Tipo", "Producto ID", "Estado"}, 0);
    }

    private void llenar(DefaultTableModel modelo, List<Garantia> garantias) {
        for (Garantia garantia : garantias) {
            agregarFila(modelo, garantia);
        }
    }

    private void agregarFila(DefaultTableModel modelo, Garantia garantia) {
        modelo.addRow(new Object[]{
                garantia.getId(),
                garantia.getCodigo(),
                garantia.getDescripcion(),
                garantia.getMesesCobertura(),
                garantia.getTipo(),
                garantia.getProductos() == null ? null : garantia.getProductos().getId(),
                garantia.getEstado()
        });
    }

    public void GAlistar() {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_GATabla.setRowSorter(null);
        vista.tbl_GATabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            llenar(modelo, em.createQuery("FROM Garantia g ORDER BY g.id ASC", Garantia.class).getResultList());
        }
        vista.tbl_GATabla.setModel(modelo);
    }

    private boolean camposValidos(String codigo, String descripcion, String meses, String tipo, String productoId) {
        if (codigo.isBlank() || descripcion.isBlank() || meses.isBlank() || tipo.isBlank() || productoId.isBlank()) {
            JOptionPane.showMessageDialog(vista, "Código, Descripción, Meses, Tipo y Producto son obligatorios.");
            return false;
        }
        return true;
    }

    public void GAguardar() {
        String codigo = vista.txt_GACodigo.getText().trim();
        String descripcion = vista.txt_GADescripcion.getText().trim();
        String mesesStr = vista.txt_GAMeses.getText().trim();
        String tipo = vista.txt_GATipo.getText().trim();
        String productoIdStr = vista.txt_GAProducto.getText().trim();
        if (!camposValidos(codigo, descripcion, mesesStr, tipo, productoIdStr)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            int meses = Integer.parseInt(mesesStr);
            int idProd = Integer.parseInt(productoIdStr);

            Productos prod = em.find(Productos.class, idProd);
            if (prod == null) {
                JOptionPane.showMessageDialog(vista, "El producto con ID " + idProd + " no existe.");
                return;
            }

            Garantia nueva = new Garantia();
            nueva.setCodigo(codigo.toUpperCase());
            nueva.setDescripcion(capitalizar(descripcion));
            nueva.setMesesCobertura(meses);
            nueva.setTipo(capitalizar(tipo));
            nueva.setProductos(prod);
            nueva.setEstado(true);

            tx.begin();
            em.persist(nueva);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Garantía guardada con éxito");
            GAlistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo guardar la garantía: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void GAactualizar() {
        int id = idSeleccionado();
        if (id == -1) return;

        String codigo = vista.txt_GACodigo.getText().trim();
        String descripcion = vista.txt_GADescripcion.getText().trim();
        String mesesStr = vista.txt_GAMeses.getText().trim();
        String tipo = vista.txt_GATipo.getText().trim();
        String productoIdStr = vista.txt_GAProducto.getText().trim();
        if (!camposValidos(codigo, descripcion, mesesStr, tipo, productoIdStr)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            int meses = Integer.parseInt(mesesStr);
            int idProd = Integer.parseInt(productoIdStr);

            tx.begin();
            Garantia garantia = em.find(Garantia.class, id);
            if (garantia == null) throw new IllegalStateException("La garantía ya no existe");

            Productos prod = em.find(Productos.class, idProd);
            if (prod == null) {
                JOptionPane.showMessageDialog(vista, "El producto con ID " + idProd + " no existe.");
                return;
            }

            garantia.setCodigo(codigo.toUpperCase());
            garantia.setDescripcion(capitalizar(descripcion));
            garantia.setMesesCobertura(meses);
            garantia.setTipo(capitalizar(tipo));
            garantia.setProductos(prod);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Garantía actualizada con éxito");
            GAlistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo actualizar la garantía: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void GAeliminar() {
        int id = idSeleccionado();
        if (id == -1) return;

        if (JOptionPane.showConfirmDialog(vista, "¿Estás seguro de eliminar esta garantía?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Garantia garantia = em.find(Garantia.class, id);
            if (garantia != null) em.remove(garantia);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Garantía eliminada con éxito");
            GAlistar();
        } catch (RuntimeException ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo eliminar la garantía: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void GAlimpiar() {
        vista.txt_GACodigo.setText("");
        vista.txt_GADescripcion.setText("");
        vista.txt_GAMeses.setText("");
        vista.txt_GATipo.setText("");
        vista.txt_GAProducto.setText("");
    }

    private int idSeleccionado() {
        int filaVista = vista.tbl_GATabla.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona una garantía de la tabla primero");
            return -1;
        }
        return ((Number) vista.tbl_GATabla.getValueAt(vista.tbl_GATabla.convertRowIndexToModel(filaVista), 0)).intValue();
    }

    /**
     * Ejecuta la consulta/listado correspondiente a la entidad.
     */
    public void GATodas() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Garantia> lista = em.createQuery("SELECT g FROM Garantia g ORDER BY g.id ASC", Garantia.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Garantia g : lista)
                resultado.append(" - ID: ").append(g.getId()).append(" - Código: ").append(g.getCodigo()).append(" - Tipo: ").append(g.getTipo()).append(" - Meses: ").append(g.getMesesCobertura()).append("\n");
            mostrarResultado(resultado.toString(), "ID", "Código", "Tipo", "Meses");
        }
    }

    /**
     * Ejecuta la consulta/listado correspondiente a la entidad.
     */
    public void GAActivas() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Garantia> lista = em.createQuery("SELECT g FROM Garantia g WHERE g.estado = true ORDER BY g.codigo", Garantia.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Garantia g : lista)
                resultado.append(" - Código: ").append(g.getCodigo()).append(" - Descripción: ").append(g.getDescripcion()).append("\n");
            mostrarResultado(resultado.toString(), "Código", "Descripción");
        }
    }

    /**
     * Ejecuta la consulta/listado correspondiente a la entidad.
     */
    public void GAFabrica() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Garantia> lista = em.createQuery("SELECT g FROM Garantia g WHERE LOWER(g.tipo) = LOWER(:tipo) ORDER BY g.codigo", Garantia.class).setParameter("tipo", "Fábrica").getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Garantia g : lista)
                resultado.append(" - Código: ").append(g.getCodigo()).append(" - Meses: ").append(g.getMesesCobertura()).append("\n");
            mostrarResultado(resultado.toString(), "Código", "Meses");
        }
    }

    /**
     * Ejecuta la consulta/listado correspondiente a la entidad.
     */
    public void GAMayorCobertura() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Garantia> lista = em.createQuery("SELECT g FROM Garantia g ORDER BY g.mesesCobertura DESC", Garantia.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Garantia g : lista)
                resultado.append(" - Código: ").append(g.getCodigo()).append(" - Cobertura: ").append(g.getMesesCobertura()).append(" meses\n");
            mostrarResultado(resultado.toString(), "Código", "Cobertura");
        }
    }
}
