package examen.controlador.inventario;

import examen.modelo.inventario.Categoria;
import examen.util.ConexionJPA;
import examen.vista.VentanaEmpresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

/**
 * Controlador de categorías: administra el CRUD de categorías y sus reportes JPQL.
 */
public class CategoriaControlador {
    private final VentanaEmpresa vista;

    /**
     * Guarda la referencia de la vista principal para leer controles y actualizar tablas.
     */
    public CategoriaControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    /**
     * Envía los datos formateados de una consulta JPQL a la tabla de categorías.
     */
    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLCategoria, texto, etiquetas);
    }

    /**
     * Consulta todas las categorías ordenadas por ID y las carga en la tabla principal.
     */
    public void Clistar() {
        DefaultTableModel modelo = new DefaultTableModel(
                new String[]{"ID", "Nombre", "Descripción", "Estado"}, 0);
        vista.tbl_CCategorias.setModel(modelo);

        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Categoria> lista = em.createQuery("SELECT c FROM Categoria c ORDER BY c.id", Categoria.class).getResultList();
            for (Categoria c : lista) {
                modelo.addRow(new Object[]{c.getId(), c.getNombre(), c.getDescripcion(), c.getEstado()});
            }
            cargarComboCategorias(lista);
        }
    }

    /**
     * Filtra las categorías por nombre o descripción, sin distinguir mayúsculas.
     */
    public void CbuscarYMostrar(String texto) {
        DefaultTableModel modelo = new DefaultTableModel(
                new String[]{"ID", "Nombre", "Descripción", "Estado"}, 0);
        vista.tbl_CCategorias.setModel(modelo);

        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Categoria> categorias = em.createQuery(
                            "SELECT c FROM Categoria c " +
                                    "WHERE LOWER(COALESCE(c.nombre, '')) LIKE LOWER(:texto) " +
                                    "OR LOWER(COALESCE(c.descripcion, '')) LIKE LOWER(:texto) " +
                                    "ORDER BY c.id",
                            Categoria.class)
                    .setParameter("texto", "%" + texto + "%")
                    .getResultList();
            for (Categoria categoria : categorias) {
                modelo.addRow(new Object[]{
                        categoria.getId(), categoria.getNombre(),
                        categoria.getDescripcion(), categoria.getEstado()
                });
            }
        }
    }

    private void cargarComboCategorias(List<Categoria> categorias) {
        Object categoriaSeleccionada = vista.cmb_CNombre.getSelectedItem();
        Object productoSeleccionado = vista.cmb_PCategoria.getSelectedItem();
        vista.cmb_CNombre.removeAllItems();
        vista.cmb_PCategoria.removeAllItems();
        for (Categoria categoria : categorias) {
            vista.cmb_CNombre.addItem(categoria.getNombre());
            vista.cmb_PCategoria.addItem(categoria.getNombre());
        }
        vista.cmb_CNombre.setEditable(true);
        if (categoriaSeleccionada != null) vista.cmb_CNombre.setSelectedItem(categoriaSeleccionada.toString());
        if (productoSeleccionado != null) vista.cmb_PCategoria.setSelectedItem(productoSeleccionado.toString());
    }

    /**
     * Verifica que se haya elegido un nombre válido en el combo de categoría.
     */
    private boolean nombreInvalido(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            JOptionPane.showMessageDialog(vista, "Selecciona un nombre de categoría.");
            return true;
        }
        return false;
    }

    /**
     * Crea y guarda una nueva categoría en la base de datos dentro de una transacción.
     */
    public void Cguardar() {
        Object seleccion = vista.cmb_CNombre.getSelectedItem();
        String nombre = seleccion == null ? "" : seleccion.toString().trim();
        if (nombreInvalido(nombre)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            Categoria nuevo = new Categoria();
            nuevo.setNombre(nombre);
            nuevo.setDescripcion(vista.txt_CDescripcion.getText().trim());
            nuevo.setEstado(vista.cmb_CEstado.getSelectedIndex() == 0);
            tx.begin();
            em.persist(nuevo);
            tx.commit();
            JOptionPane.showMessageDialog(vista, "Categoría guardada con éxito");
            Clistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "Error al guardar categoría: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Actualiza la categoría seleccionada en la tabla con los valores actuales del formulario.
     */
    public void Cactualizar() {
        int id = idSeleccionado();
        if (id == -1) return;
        Object seleccion = vista.cmb_CNombre.getSelectedItem();
        String nombre = seleccion == null ? "" : seleccion.toString().trim();
        if (nombreInvalido(nombre)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Categoria categoria = em.find(Categoria.class, id);
            if (categoria == null) throw new IllegalStateException("La categoría ya no existe");
            categoria.setNombre(nombre);
            categoria.setDescripcion(vista.txt_CDescripcion.getText().trim());
            categoria.setEstado(vista.cmb_CEstado.getSelectedIndex() == 0);
            tx.commit();
            JOptionPane.showMessageDialog(vista, "Categoría actualizada con éxito");
            Clistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "Error al actualizar categoría: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Comprueba que la categoría no tenga productos asociados antes de confirmarla y eliminarla.
     */
    public void Celiminar() {
        int id = idSeleccionado();
        if (id == -1) return;

        if (JOptionPane.showConfirmDialog(vista, "¿Estás seguro de eliminar esta categoría?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            long productos = em.createQuery(
                            "SELECT COUNT(p) FROM Productos p WHERE p.categoria.id = :id", Long.class)
                    .setParameter("id", id)
                    .getSingleResult();
            if (productos > 0) {
                JOptionPane.showMessageDialog(vista, "No se puede eliminar: la categoría tiene " + productos + " producto(s).");
                return;
            }

            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                em.createQuery("DELETE FROM Categoria c WHERE c.id = :id").setParameter("id", id).executeUpdate();
                tx.commit();
                JOptionPane.showMessageDialog(vista, "Categoría eliminada con éxito");
                Clistar();
            } catch (RuntimeException ex) {
                if (tx.isActive()) tx.rollback();
                JOptionPane.showMessageDialog(vista, "No se pudo eliminar la categoría: " + ex.getMessage());
            }
        }
    }

    /**
     * Restablece los campos de categoría a su estado inicial.
     */
    public void Climpiar() {
        vista.cmb_CNombre.setSelectedIndex(vista.cmb_CNombre.getItemCount() == 0 ? -1 : 0);
        vista.txt_CDescripcion.setText("");
        if (vista.cmb_CEstado.getItemCount() > 0) vista.cmb_CEstado.setSelectedIndex(0);
    }

    /**
     * Obtiene el ID de la categoría seleccionada mapeando la fila visible al modelo de la tabla.
     */
    private int idSeleccionado() {
        int filaVista = vista.tbl_CCategorias.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona una categoría de la tabla primero");
            return -1;
        }
        return ((Number) vista.tbl_CCategorias.getValueAt(vista.tbl_CCategorias.convertRowIndexToModel(filaVista), 0)).intValue();
    }

    /**
     * Consulta JPQL que muestra todas las categorías con sus datos básicos ordenadas por ID.
     */
    public void CategoriasTotal() {
        vista.tbl_JPQLCategoria.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Categoria> categorias = em.createQuery(
                    "SELECT c FROM Categoria c ORDER BY c.id ASC", Categoria.class
            ).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Categoria c : categorias) {
                resultado.append(" - ID: ")
                        .append(c.getId())
                        .append(" - Nombre: ")
                        .append(c.getNombre())
                        .append(" - Descripción: ")
                        .append(c.getDescripcion())
                        .append(" - Estado: ")
                        .append(c.getEstado())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID", "Nombre", "Descripción", "Estado");
        }
    }

    /**
     * Consulta JPQL que lista únicamente las categorías activas ordenadas por ID.
     */
    public void CategoriasActivas() {
        vista.tbl_JPQLCategoria.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Categoria> activas = em.createQuery(
                    "SELECT c FROM Categoria c WHERE c.estado = true ORDER BY c.id ASC", Categoria.class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Categoria c : activas) {
                resultado.append(" - ID: ")
                        .append(c.getId())
                        .append(" - Nombre: ")
                        .append(c.getNombre())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID", "Nombre");
        }
    }

    /**
     * Consulta JPQL que muestra los productos que tienen categoría asignada junto con su categoría.
     */
    public void CategoriasConProductos() {
        vista.tbl_JPQLCategoria.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Object[]> categorias = em.createQuery(
                    "SELECT DISTINCT p.categoria.id, p.nombre, p.categoria.nombre FROM Productos p " +
                            "WHERE p.categoria IS NOT NULL ORDER BY p.categoria.id ASC",
                    Object[].class
            ).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Object[] p : categorias) {
                resultado.append(" - ID: ")
                        .append(p[0])
                        .append(" - Producto: ")
                        .append(p[1])
                        .append(" - Categoría: ")
                        .append(p[2])
                        .append("\n");
            }

            mostrarResultado(resultado.toString(), "ID", "Producto:", "Categoría:");
        }
    }
}
