package Examen.controlador.inventario;

import Examen.modelo.inventario.Categoria;
import Examen.modelo.inventario.Productos;
import Examen.util.ConexionJPA;
import Examen.vista.VentanaEmpresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

/**
 * Controlador de productos: gestiona el CRUD, búsqueda por nombre y consultas JPQL de inventario.
 */
public class ProductosControlador {
    private final VentanaEmpresa vista;

    /**
     * Recibe la vista principal para leer campos del formulario y actualizar tablas.
     */
    public ProductosControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    /**
     * Pone en mayúscula la primera letra de cada palabra del texto recibido.
     */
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

    /**
     * Crea el modelo de tabla con las columnas principales de un producto.
     */
    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(new String[]{"ID", "Categoria ID", "Nombre", "Precio", "Cantidad"}, 0);
    }

    /**
     * Llena el modelo de tabla con los productos recibidos y el ID de su categoría si existe.
     */
    private void llenar(DefaultTableModel modelo, List<Productos> lista) {
        for (Productos p : lista) {
            Integer catId = p.getCategoria() == null ? null : p.getCategoria().getId();
            modelo.addRow(new Object[]{p.getId(), catId, p.getNombre(), p.getPrecio(), p.getCantidad()});
        }
    }

    /**
     * Consulta todos los productos ordenados por ID y actualiza la tabla principal.
     */
    public void Plistar() {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_PProductos.setRowSorter(null);
        vista.tbl_PProductos.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            llenar(modelo, em.createQuery("FROM Productos p ORDER BY p.id ASC", Productos.class).getResultList());
        }
        vista.tbl_PProductos.setModel(modelo);
    }

    /**
     * Busca productos cuyo nombre coincida parcialmente con el texto indicado sin importar mayúsculas.
     */
    public List<Productos> PbuscarPorNombre(String nombre) {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            return em.createQuery("SELECT p FROM Productos p WHERE LOWER(p.nombre) LIKE LOWER(:nombre) ORDER BY p.id ASC", Productos.class)
                    .setParameter("nombre", "%" + nombre + "%")
                    .getResultList();
        }
    }

    /**
     * Carga en la tabla los productos filtrados por nombre.
     */
    public void PbuscarYMostrar(String texto) {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_PProductos.setRowSorter(null);
        vista.tbl_PProductos.setAutoCreateColumnsFromModel(true);
        llenar(modelo, PbuscarPorNombre(texto));
        vista.tbl_PProductos.setModel(modelo);
    }

    /**
     * Envía los resultados de las consultas JPQL a la tabla de reportes de productos.
     */
    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLProductos, texto, etiquetas);
    }

    /**
     * Verifica que nombre, precio y cantidad no estén vacíos.
     */
    private boolean camposValidos(String nombre, String precio, String cantidad) {
        if (nombre.isBlank() || precio.isBlank() || cantidad.isBlank()) {
            JOptionPane.showMessageDialog(vista, "Nombre, precio y cantidad son obligatorios.");
            return false;
        }
        try {
            double valorPrecio = Double.parseDouble(precio);
            int valorCantidad = Integer.parseInt(cantidad);
            if (!Double.isFinite(valorPrecio) || valorPrecio < 0 || valorCantidad < 0) {
                JOptionPane.showMessageDialog(vista, "El precio y la cantidad no pueden ser negativos.");
                return false;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vista, "Ingresa un precio y una cantidad válidos.");
            return false;
        }
        return true;
    }

    /**
     * Valida campos, convierte precio y cantidad, asocia categoría y guarda el nuevo producto.
     */
    public void Pguardar() {
        String nombre = vista.txt_PNombre.getText().trim();
        String precio = vista.txt_PPrecio.getText().trim();
        String cantidad = vista.txt_PCantidad.getText().trim();
        if (!camposValidos(nombre, precio, cantidad)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            Productos nuevo = new Productos();
            nuevo.setNombre(capitalizar(nombre));
            nuevo.setPrecio(Double.parseDouble(precio));
            nuevo.setCantidad(Integer.parseInt(cantidad));
            nuevo.setCategoria(categoriaSeleccionada(em));

            tx.begin();
            em.persist(nuevo);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Guardado con éxito");
            Plistar();
        } catch (NumberFormatException ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "Precio y cantidad deben ser valores numéricos válidos.");
        } catch (RuntimeException ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo guardar el producto: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Actualiza los datos del producto seleccionado dentro de una transacción y refresca la tabla.
     */
    public void Pactualizar() {
        int id = idSeleccionado();
        if (id == -1) return;

        String nombre = vista.txt_PNombre.getText().trim();
        String precio = vista.txt_PPrecio.getText().trim();
        String cantidad = vista.txt_PCantidad.getText().trim();
        if (!camposValidos(nombre, precio, cantidad)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Productos producto = em.find(Productos.class, id);
            if (producto == null) throw new IllegalStateException("El producto ya no existe");
            producto.setNombre(capitalizar(nombre));
            producto.setPrecio(Double.parseDouble(precio));
            producto.setCantidad(Integer.parseInt(cantidad));
            producto.setCategoria(categoriaSeleccionada(em));
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Actualizado con éxito");
            Plistar();
        } catch (NumberFormatException ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "Precio y cantidad deben ser valores numéricos válidos.");
        } catch (RuntimeException ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo actualizar el producto: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Busca en la base de datos la entidad Categoria correspondiente al valor seleccionado en el combo.
     */
    private Categoria categoriaSeleccionada(EntityManager em) {
        Object seleccion = vista.cmb_PCategoria.getSelectedItem();
        if (seleccion == null || seleccion.toString().isBlank()) return null;
        return em.createQuery("FROM Categoria c WHERE c.nombre = :nombre", Categoria.class)
                .setParameter("nombre", seleccion.toString())
                .getResultStream().findFirst().orElse(null);
    }

    /**
     * Solicita confirmación y elimina de la base de datos el producto seleccionado.
     */
    public void Peliminar() {
        int id = idSeleccionado();
        if (id == -1) return;

        if (JOptionPane.showConfirmDialog(vista, "¿Estás seguro de eliminar este producto?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Productos producto = em.find(Productos.class, id);
            if (producto != null) em.remove(producto);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Eliminado con éxito");
            Plistar();
        } catch (RuntimeException ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo eliminar el producto: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Vacía las cajas de texto del formulario de productos.
     */
    public void Plimpiar() {
        vista.txt_PNombre.setText("");
        vista.txt_PPrecio.setText("");
        vista.txt_PCantidad.setText("");
    }

    /**
     * Devuelve el ID del producto seleccionado convirtiendo la fila de vista al modelo.
     */
    private int idSeleccionado() {
        int filaVista = vista.tbl_PProductos.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona un producto de la tabla primero");
            return -1;
        }
        return ((Number) vista.tbl_PProductos.getValueAt(vista.tbl_PProductos.convertRowIndexToModel(filaVista), 0)).intValue();
    }

    /**
     * Consulta JPQL que muestra ID, nombre, precio y cantidad de todos los productos ordenados por ID.
     */
    public void ProductosTotal() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Object[]> productos = em.createQuery(
                    "SELECT p.id, p.nombre, p.precio, p.cantidad FROM Productos p ORDER BY p.id ASC",
                    Object[].class
            ).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Object[] p : productos) {
                resultado.append(" - ID: ")
                        .append(p[0])
                        .append(" - Nombre: ")
                        .append(p[1])
                        .append(" - Precio: ")
                        .append(p[2])
                        .append(" - Cantidad: ")
                        .append(p[3])
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID", "Nombre", "Precio", "Cantidad");
        }
    }

    /**
     * Consulta JPQL que calcula el precio máximo y mínimo entre todos los productos.
     */
    public void MaximoYMinimoPrecio() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Productos> maxList = em.createQuery(
                    "SELECT p FROM Productos p ORDER BY p.precio DESC, p.id ASC", Productos.class
            ).setMaxResults(1).getResultList();
            List<Productos> minList = em.createQuery(
                    "SELECT p FROM Productos p ORDER BY p.precio ASC, p.id ASC", Productos.class
            ).setMaxResults(1).getResultList();

            StringBuilder resultado = new StringBuilder();
            if (!maxList.isEmpty()) {
                Productos max = maxList.get(0);
                resultado.append("Máximo de precio: ").append(max.getNombre())
                        .append(" - $").append(max.getPrecio()).append("\n");
            }
            if (!minList.isEmpty()) {
                Productos min = minList.get(0);
                resultado.append("Mínimo de precio: ").append(min.getNombre())
                        .append(" - $").append(min.getPrecio()).append("\n");
            }
            mostrarResultado(resultado.toString(), "Máximo de precio:", "Mínimo de precio:");
        }
    }

    /**
     * Consulta JPQL que calcula la cantidad máxima y mínima en existencia entre los productos.
     */
    public void MaximoYMinimoCantidad() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Productos> maxList = em.createQuery(
                    "SELECT p FROM Productos p ORDER BY p.cantidad DESC, p.id ASC", Productos.class
            ).setMaxResults(1).getResultList();
            List<Productos> minList = em.createQuery(
                    "SELECT p FROM Productos p ORDER BY p.cantidad ASC, p.id ASC", Productos.class
            ).setMaxResults(1).getResultList();

            StringBuilder resultado = new StringBuilder();
            if (!maxList.isEmpty()) {
                Productos max = maxList.get(0);
                resultado.append("Máxima cantidad: ").append(max.getNombre())
                        .append(" - ").append(max.getCantidad()).append("\n");
            }
            if (!minList.isEmpty()) {
                Productos min = minList.get(0);
                resultado.append("Mínima cantidad: ").append(min.getNombre())
                        .append(" - ").append(min.getCantidad()).append("\n");
            }
            mostrarResultado(resultado.toString(), "Máxima cantidad:", "Mínima cantidad:");
        }
    }

}
