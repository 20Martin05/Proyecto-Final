package examen.controlador.inventario;

import examen.modelo.inventario.Garantia;
import examen.modelo.inventario.Productos;
import examen.util.ConexionJPA;
import examen.util.Texto;
import examen.vista.VentanaEmpresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

/**
 * Controlador de garantías: gestiona el CRUD de garantías y sus consultas JPQL de cobertura.
 */
public class GarantiaControlador {
    private final VentanaEmpresa vista;

    /**
     * Recibe la vista principal para leer entradas y refrescar tablas o combos de garantías.
     */
    public GarantiaControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    /**
     * Envía los resultados de las consultas JPQL a la tabla de garantías en la vista.
     */
    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLGA, texto, etiquetas);
    }

    /**
     * Define las columnas de la tabla principal de garantías.
     */
    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Código", "Descripción", "Meses", "Tipo", "Producto ID", "Estado"}, 0);
    }

    /**
     * Recorre la lista de garantías y agrega cada registro al modelo de tabla.
     */
    private void llenar(DefaultTableModel modelo, List<Garantia> garantias) {
        for (Garantia garantia : garantias) {
            agregarFila(modelo, garantia);
        }
    }

    /**
     * Inserta una fila con los datos de una garantía y el ID de su producto asociado.
     */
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

    /**
     * Actualiza el combo de productos y carga todas las garantías en la tabla principal.
     */
    public void GAlistar() {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_GATabla.setRowSorter(null);
        vista.tbl_GATabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            cargarCombos(em);
            llenar(modelo, em.createQuery("FROM Garantia g ORDER BY g.id ASC", Garantia.class).getResultList());
        }
        vista.tbl_GATabla.setModel(modelo);
    }

    public void GAbuscarYMostrar(String texto) {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_GATabla.setRowSorter(null);
        vista.tbl_GATabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Garantia> garantias = em.createQuery(
                            "SELECT g FROM Garantia g LEFT JOIN g.productos p " +
                                    "WHERE LOWER(COALESCE(g.codigo, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(g.descripcion, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(g.tipo, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(p.nombre, '')) LIKE :filtro ORDER BY g.id ASC",
                            Garantia.class)
                    .setParameter("filtro", "%" + texto.toLowerCase() + "%")
                    .getResultList();
            llenar(modelo, garantias);
        }
        vista.tbl_GATabla.setModel(modelo);
    }

    /**
     * Carga los productos existentes en el combo de selección de garantía.
     */
    private void cargarCombos(EntityManager em) {
        vista.cmb_GAProducto.removeAllItems();
        for (Productos p : em.createQuery("FROM Productos p ORDER BY p.id ASC", Productos.class).getResultList()) {
            vista.cmb_GAProducto.addItem(p);
        }
        if (vista.cmb_GAProducto.getItemCount() > 0) {
            vista.cmb_GAProducto.setSelectedIndex(0);
        }
    }

    /**
     * Extrae el ID como String del producto seleccionado en el combo.
     */
    private String valorCombo(JComboBox<?> combo) {
        Object valor = combo.getSelectedItem();
        if (valor == null) return "";
        if (valor instanceof Productos producto) return String.valueOf(producto.getId());
        return valor.toString().trim();
    }

    /**
     * Valida que los campos obligatorios del formulario de garantía no estén vacíos.
     */
    private boolean camposInvalidos(String codigo, String descripcion, String meses, String tipo, String productoId) {
        if (codigo.isBlank() || descripcion.isBlank() || meses.isBlank() || tipo.isBlank() || productoId.isBlank()) {
            JOptionPane.showMessageDialog(vista, "Código, Descripción, Meses, Tipo y Producto son obligatorios.");
            return true;
        }
        return false;
    }

    /**
     * Valida datos, verifica que exista el producto y registra una nueva garantía activa.
     */
    public void GAguardar() {
        String codigo = vista.txt_GACodigo.getText().trim();
        String descripcion = vista.txt_GADescripcion.getText().trim();
        String mesesStr = vista.txt_GAMeses.getText().trim();
        String tipo = vista.txt_GATipo.getText().trim();
        String productoIdStr = valorCombo(vista.cmb_GAProducto);
        if (camposInvalidos(codigo, descripcion, mesesStr, tipo, productoIdStr)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            int meses = Integer.parseInt(mesesStr);
            int idProd = Integer.parseInt(productoIdStr);

            Productos prod = em.find(Productos.class, idProd);
            if (prod == null) {
                throw new IllegalStateException("El producto con ID " + idProd + " no existe.");
            }

            Garantia nueva = new Garantia();
            nueva.setCodigo(codigo.toUpperCase());
            nueva.setDescripcion(Texto.capitalizar(descripcion));
            nueva.setMesesCobertura(meses);
            nueva.setTipo(Texto.capitalizar(tipo));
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

    /**
     * Actualiza la garantía seleccionada con los nuevos valores del formulario y refresca la tabla.
     */
    public void GAactualizar() {
        int id = idSeleccionado();
        if (id == -1) return;

        String codigo = vista.txt_GACodigo.getText().trim();
        String descripcion = vista.txt_GADescripcion.getText().trim();
        String mesesStr = vista.txt_GAMeses.getText().trim();
        String tipo = vista.txt_GATipo.getText().trim();
        String productoIdStr = valorCombo(vista.cmb_GAProducto);
        if (camposInvalidos(codigo, descripcion, mesesStr, tipo, productoIdStr)) return;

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
            garantia.setDescripcion(Texto.capitalizar(descripcion));
            garantia.setMesesCobertura(meses);
            garantia.setTipo(Texto.capitalizar(tipo));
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

    /**
     * Pide confirmación y elimina de la base de datos la garantía seleccionada.
     */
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

    /**
     * Limpia los campos de texto y deselecciona el combo de producto.
     */
    public void GAlimpiar() {
        vista.txt_GACodigo.setText("");
        vista.txt_GADescripcion.setText("");
        vista.txt_GAMeses.setText("");
        vista.txt_GATipo.setText("");
        vista.cmb_GAProducto.setSelectedIndex(-1);
    }

    /**
     * Recupera el ID de la garantía seleccionada convirtiendo la fila de vista al modelo.
     */
    private int idSeleccionado() {
        int filaVista = vista.tbl_GATabla.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona una garantía de la tabla primero");
            return -1;
        }
        return ((Number) vista.tbl_GATabla.getValueAt(vista.tbl_GATabla.convertRowIndexToModel(filaVista), 0)).intValue();
    }

    /**
     * Consulta JPQL que lista todas las garantías ordenadas por ID.
     */
    public void GATodas() {
        vista.tbl_JPQLGA.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Garantia> lista = em.createQuery(
                    "SELECT g FROM Garantia g ORDER BY g.id ASC", Garantia.class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Garantia g : lista) {
                resultado.append(" - ID: ")
                        .append(g.getId())
                        .append(" - Código: ")
                        .append(g.getCodigo())
                        .append(" - Tipo: ")
                        .append(g.getTipo())
                        .append(" - Meses: ")
                        .append(g.getMesesCobertura())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID", "Código", "Tipo", "Meses");
        }
    }

    /**
     * Consulta JPQL que filtra las garantías activas ordenadas por código.
     */
    public void GAActivas() {
        vista.tbl_JPQLGA.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Garantia> lista = em.createQuery(
                    "SELECT g FROM Garantia g WHERE g.estado = true ORDER BY g.codigo", Garantia.class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Garantia g : lista) {
                resultado.append(" - Código: ")
                        .append(g.getCodigo())
                        .append(" - Descripción: ")
                        .append(g.getDescripcion())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "Código", "Descripción");
        }
    }

    /**
     * Consulta JPQL que busca garantías cuyo tipo contenga "fabrica" sin importar mayúsculas.
     */
    public void GAFabrica() {
        vista.tbl_JPQLGA.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Garantia> lista = em.createQuery(
                    "SELECT g FROM Garantia g WHERE LOWER(TRIM(g.tipo)) LIKE LOWER(:tipo) ORDER BY g.codigo",
                    Garantia.class
            ).setParameter("tipo", "%fabrica%").getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Garantia g : lista) {
                resultado.append(" - Código: ")
                        .append(g.getCodigo())
                        .append(" - Meses: ")
                        .append(g.getMesesCobertura())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "Código", "Meses");
        }
    }

    /**
     * Consulta JPQL que ordena las garantías de mayor a menor cobertura en meses.
     */
    public void GAMayorCobertura() {
        vista.tbl_JPQLGA.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Garantia> maxList = em.createQuery(
                    "SELECT g FROM Garantia g ORDER BY g.mesesCobertura DESC, g.id ASC", Garantia.class
            ).setMaxResults(1).getResultList();
            List<Garantia> minList = em.createQuery(
                    "SELECT g FROM Garantia g ORDER BY g.mesesCobertura ASC, g.id ASC", Garantia.class
            ).setMaxResults(1).getResultList();

            StringBuilder resultado = new StringBuilder();
            if (!maxList.isEmpty()) {
                Garantia max = maxList.getFirst();
                resultado.append(" - Mayor Cobertura: ").append(max.getCodigo())
                        .append(" (").append(max.getTipo()).append(")")
                        .append(" - Cobertura: ").append(max.getMesesCobertura()).append(" meses\n");
            }
            if (!minList.isEmpty()) {
                Garantia min = minList.getFirst();
                resultado.append(" - Mínima Cobertura: ").append(min.getCodigo())
                        .append(" (").append(min.getTipo()).append(")")
                        .append(" - Cobertura: ").append(min.getMesesCobertura()).append(" meses\n");
            }
            mostrarResultado(resultado.toString(), "Mayor Cobertura", "Mínima Cobertura", "Cobertura");
        }
    }
}
