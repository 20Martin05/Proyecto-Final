package examen.controlador.compras;

import examen.modelo.compras.Compra;
import examen.modelo.compras.Proveedor;
import examen.modelo.organizacion.Sucursal;
import examen.util.ConexionJPA;
import examen.vista.VentanaEmpresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Controlador de compras: conecta la vista Swing con JPA para operaciones CRUD y consultas JPQL.
 */
public class CompraControlador {
    private final VentanaEmpresa vista;

    /**
     * Guarda la referencia a la vista principal para leer inputs y refrescar tablas o combos.
     */
    public CompraControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    /**
     * Envía el texto de una consulta JPQL a la tabla de reportes de compras en la vista.
     */
    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLCO, texto, etiquetas);
    }

    /**
     * Crea el modelo de tabla con las columnas principales de una compra.
     */
    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Número", "Fecha", "Total", "Proveedor ID", "Sucursal ID", "Estado"}, 0);
    }

    /**
     * Recorre la lista de compras obtenida de la base de datos y agrega cada registro al modelo.
     */
    private void llenar(DefaultTableModel modelo, List<Compra> compras) {
        for (Compra compra : compras) {
            agregarFila(modelo, compra);
        }
    }

    /**
     * Inserta una fila con los datos de una compra, extrayendo los IDs de proveedor y sucursal si existen.
     */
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

    /**
     * Recarga los combos de selección y llena la tabla principal con todas las compras ordenadas por ID.
     */
    public void COlistar() {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_COTabla.setRowSorter(null);
        vista.tbl_COTabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            cargarCombos(em);
            llenar(modelo, em.createQuery("FROM Compra c ORDER BY c.id ASC", Compra.class).getResultList());
        }
        vista.tbl_COTabla.setModel(modelo);
    }

    public void CObuscarYMostrar(String texto) {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_COTabla.setRowSorter(null);
        vista.tbl_COTabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Compra> compras = em.createQuery(
                            "SELECT c FROM Compra c LEFT JOIN c.proveedor p LEFT JOIN c.sucursal s " +
                                    "WHERE LOWER(COALESCE(c.numero, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(c.estado, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(p.nombre, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(s.nombre, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(s.ciudad, '')) LIKE :filtro ORDER BY c.id ASC",
                            Compra.class)
                    .setParameter("filtro", "%" + texto.toLowerCase() + "%")
                    .getResultList();
            llenar(modelo, compras);
        }
        vista.tbl_COTabla.setModel(modelo);
    }

    /**
     * Consulta proveedores y sucursales para poblar sus respectivos JComboBox.
     */
    private void cargarCombos(EntityManager em) {
        vista.cmb_COProveedor.removeAllItems();
        for (Proveedor p : em.createQuery("FROM Proveedor p ORDER BY p.id", Proveedor.class).getResultList()) {
            vista.cmb_COProveedor.addItem(p);
        }
        vista.cmb_COSucursal.removeAllItems();
        for (Sucursal s : em.createQuery("FROM Sucursal s ORDER BY s.id", Sucursal.class).getResultList()) {
            vista.cmb_COSucursal.addItem(s);
        }
    }

    /**
     * Extrae el ID como String del elemento seleccionado en un combo de proveedor, sucursal o texto.
     */
    private String valorCombo(JComboBox<?> combo) {
        Object valor = combo.getSelectedItem();
        if (valor == null) return "";
        if (valor instanceof Proveedor proveedor) return String.valueOf(proveedor.getId());
        if (valor instanceof Sucursal sucursal) return String.valueOf(sucursal.getId());
        return valor.toString().trim();
    }

    /**
     * Comprueba que ningún campo obligatorio del formulario esté vacío antes de operar.
     */
    private boolean camposInvalidos(String numero, String fecha, String total, String proveedorId) {
        if (numero.isBlank() || fecha.isBlank() || total.isBlank() || proveedorId.isBlank()) {
            JOptionPane.showMessageDialog(vista, "Número, fecha, total y proveedor son obligatorios.");
            return true;
        }
        try {
            if (new BigDecimal(total).signum() < 0) {
                JOptionPane.showMessageDialog(vista, "El total no puede ser negativo.");
                return true;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vista, "Ingresa un total válido.");
            return true;
        }
        return false;
    }

    /**
     * Valida campos, convierte tipos, verifica que existan proveedor y sucursal y persiste una nueva compra.
     */
    public void COguardar() {
        String numero = vista.txt_CONumero.getText().trim();
        String fecha = vista.txt_COFecha.getText().trim();
        String totalStr = vista.txt_COTotal.getText().trim();
        String proveedorIdStr = valorCombo(vista.cmb_COProveedor);
        String sucursalIdStr = valorCombo(vista.cmb_COSucursal);
        if (camposInvalidos(numero, fecha, totalStr, proveedorIdStr)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            BigDecimal total = new BigDecimal(totalStr);
            LocalDate f = LocalDate.parse(fecha);
            int idProv = Integer.parseInt(proveedorIdStr);
            Integer idSuc = sucursalIdStr.isBlank() ? null : Integer.valueOf(sucursalIdStr);

            Proveedor prov = em.find(Proveedor.class, idProv);
            if (prov == null) {
                JOptionPane.showMessageDialog(vista, "El proveedor con ID " + idProv + " no existe.");
                return;
            }
            Sucursal suc = idSuc == null ? null : em.find(Sucursal.class, idSuc);
            if (idSuc != null && suc == null) {
                throw new IllegalStateException("La sucursal con ID " + idSuc + " no existe.");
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

    /**
     * Actualiza la compra seleccionada dentro de una transacción JPA y refresca la tabla.
     */
    public void COactualizar() {
        int id = idSeleccionado();
        if (id == -1) return;

        String numero = vista.txt_CONumero.getText().trim();
        String fecha = vista.txt_COFecha.getText().trim();
        String totalStr = vista.txt_COTotal.getText().trim();
        String proveedorIdStr = valorCombo(vista.cmb_COProveedor);
        String sucursalIdStr = valorCombo(vista.cmb_COSucursal);
        if (camposInvalidos(numero, fecha, totalStr, proveedorIdStr)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            BigDecimal total = new BigDecimal(totalStr);
            LocalDate f = LocalDate.parse(fecha);
            int idProv = Integer.parseInt(proveedorIdStr);
            Integer idSuc = sucursalIdStr.isBlank() ? null : Integer.valueOf(sucursalIdStr);

            tx.begin();
            Compra compra = em.find(Compra.class, id);
            if (compra == null) throw new IllegalStateException("La compra ya no existe");

            Proveedor prov = em.find(Proveedor.class, idProv);
            if (prov == null) {
                throw new IllegalStateException("El proveedor con ID " + idProv + " no existe.");
            }
            Sucursal suc = idSuc == null ? null : em.find(Sucursal.class, idSuc);
            if (idSuc != null && suc == null) {
                throw new IllegalStateException("La sucursal con ID " + idSuc + " no existe.");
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

    /**
     * Pide confirmación y elimina de la base de datos la compra seleccionada en la tabla.
     */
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

    /**
     * Vacía los campos de texto y deselecciona los combos del formulario de compras.
     */
    public void COlimpiar() {
        vista.txt_CONumero.setText("");
        vista.txt_COFecha.setText("");
        vista.txt_COTotal.setText("");
        vista.cmb_COProveedor.setSelectedIndex(-1);
        vista.cmb_COSucursal.setSelectedIndex(-1);
    }

    /**
     * Devuelve el ID de la fila seleccionada convirtiendo el índice de vista al índice del modelo.
     */
    private int idSeleccionado() {
        int filaVista = vista.tbl_COTabla.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona una compra de la tabla primero");
            return -1;
        }
        return ((Number) vista.tbl_COTabla.getValueAt(vista.tbl_COTabla.convertRowIndexToModel(filaVista), 0)).intValue();
    }

    /**
     * Ejecuta una consulta JPQL para listar todas las compras ordenadas por ID.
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
     * Consulta JPQL que filtra las compras con estado "Recibida" ordenadas por fecha e ID descendentes.
     */
    public void CORecibidas() {
        vista.tbl_JPQLCO.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Compra> compras = em.createQuery(
                    "SELECT c FROM Compra c WHERE LOWER(TRIM(c.estado)) IN ('completada', 'recibida') ORDER BY c.fecha DESC, c.id DESC",
                    Compra.class
            ).getResultList();

            if (compras.isEmpty()) {
                mostrarResultado(" - No se encontraron compras recibidas.\n", "Número", "Fecha", "Total");
                return;
            }

            StringBuilder resultado = new StringBuilder();
            for (Compra c : compras) {
                resultado.append(" - Número: ")
                        .append(c.getNumero())
                        .append(" - Fecha: ")
                        .append(c.getFecha())
                        .append(" - Total: ")
                        .append(c.getTotal())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "Número", "Fecha", "Total");
        }
    }

    /**
     * Consulta JPQL que obtiene el total máximo y mínimo registrado entre las compras.
     */
    public void COMayorYMinimoTotal() {
        vista.tbl_JPQLCO.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Compra> maxList = em.createQuery(
                    "SELECT c FROM Compra c ORDER BY c.total DESC, c.id ASC", Compra.class
            ).setMaxResults(1).getResultList();
            List<Compra> minList = em.createQuery(
                    "SELECT c FROM Compra c ORDER BY c.total ASC, c.id ASC", Compra.class
            ).setMaxResults(1).getResultList();

            StringBuilder resultado = new StringBuilder();
            if (!maxList.isEmpty()) {
                Compra max = maxList.getFirst();
                resultado.append(" - Compra Máxima: ").append(max.getNumero())
                        .append(" (").append(max.getProveedor() != null ? max.getProveedor().getNombre() : "Sin proveedor").append(")")
                        .append(" - Total: ").append(max.getTotal()).append("\n");
            }
            if (!minList.isEmpty()) {
                Compra min = minList.getFirst();
                resultado.append(" - Compra Mínima: ").append(min.getNumero())
                        .append(" (").append(min.getProveedor() != null ? min.getProveedor().getNombre() : "Sin proveedor").append(")")
                        .append(" - Total: ").append(min.getTotal()).append("\n");
            }

            mostrarResultado(resultado.toString(), "Compra Máxima", "Compra Mínima", "Total");
        }
    }

    /**
     * Consulta JPQL que agrupa compras por proveedor con conteo y suma total ordenados de mayor a menor.
     */
    public void COPorProveedor() {
        vista.tbl_JPQLCO.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Object[]> compras = em.createQuery("SELECT c.proveedor.nombre, COUNT(c), SUM(c.total) FROM Compra c GROUP BY c.proveedor.nombre ORDER BY SUM(c.total) DESC", Object[].class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Object[] c : compras)
                resultado.append(" - Proveedor: ").append(c[0]).append(" - Compras: ").append(c[1]).append(" - Total: ").append(c[2]).append("\n");
            mostrarResultado(resultado.toString(), "Proveedor", "Compras", "Total");
        }
    }
}
