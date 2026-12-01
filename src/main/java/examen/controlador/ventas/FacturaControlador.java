package examen.controlador.ventas;

import examen.modelo.inventario.Productos;
import examen.modelo.ventas.Cliente;
import examen.modelo.ventas.Factura;
import examen.modelo.ventas.FacturaDetalle;
import examen.modelo.ventas.MetodoDePago;
import examen.util.ConexionJPA;
import examen.vista.VentanaEmpresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

/**
 * Controlador de facturas: administra el CRUD de facturas, control de stock y reportes de ventas en JPQL.
 */
public class FacturaControlador {
    private final VentanaEmpresa vista;

    /**
     * Recibe la vista principal para leer campos del formulario y actualizar tablas o combos.
     */
    public FacturaControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    /**
     * Envía los resultados de las consultas JPQL a la tabla de reportes de facturas.
     */
    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLFactura, texto, etiquetas);
    }

    /**
     * Define las columnas de la tabla principal de facturas.
     */
    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Cliente ID", "Cliente", "Número", "Fecha", "Subtotal", "Impuesto", "Total"}, 0);
    }

    /**
     * Recorre la lista de facturas y agrega cada registro al modelo de tabla.
     */
    private void llenar(DefaultTableModel m, List<Factura> facturas) {
        for (Factura f : facturas) {
            Integer clienteId = f.getCliente() != null ? f.getCliente().getId() : null;
            String clienteNombre = f.getCliente() != null ? f.getCliente().getNombre() : "";
            m.addRow(new Object[]{
                    f.getId(), clienteId, clienteNombre,
                    f.getNumero(), f.getFecha(), f.getSubtotal(), f.getImpuesto(), f.getTotal()
            });
        }
    }

    /**
     * Consulta todas las facturas ordenadas por ID y refresca la tabla principal.
     */
    public void Flistar() {
        vista.tbl_FFacturas.setRowSorter(null);
        DefaultTableModel m = crearModelo();
        vista.tbl_FFacturas.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            llenar(m, em.createQuery("FROM Factura f ORDER BY f.id ASC", Factura.class).getResultList());
        }
        vista.tbl_FFacturas.setModel(m);
    }

    /**
     * Carga los nombres de clientes y productos disponibles en los combos de facturación.
     */
    public void cargarCombos() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            if (vista.cmb_FCliente != null) {
                vista.cmb_FCliente.removeAllItems();
                for (Cliente c : em.createQuery("FROM Cliente", Cliente.class
                ).getResultList()) {
                    vista.cmb_FCliente.addItem(c.getNombre());
                }
            }
            if (vista.cmb_FProducto != null) {
                vista.cmb_FProducto.removeAllItems();
                for (Productos p : em.createQuery("FROM Productos", Productos.class
                ).getResultList()) {
                    vista.cmb_FProducto.addItem(p.getNombre());
                }
            }
            if (vista.cmb_FMetodoPago != null) {
                vista.cmb_FMetodoPago.removeAllItems();
                for (MetodoDePago metodo : em.createQuery(
                        "SELECT m FROM MetodoDePago m WHERE m.estado = true ORDER BY m.id", MetodoDePago.class
                ).getResultList()) {
                    vista.cmb_FMetodoPago.addItem(metodo);
                }
            }
        }
    }

    /**
     * Busca facturas cuyo nombre de cliente coincida parcialmente con el texto ingresado.
     */
    public List<Factura> FbuscarPorCliente(String cliente) {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            return em.createQuery(
                            "SELECT f FROM Factura f JOIN FETCH f.cliente c " +
                                    "WHERE LOWER(c.nombre) LIKE LOWER(:filtro) " +
                                    "OR LOWER(f.numero) LIKE LOWER(:filtro) ORDER BY f.id",
                            Factura.class)
                    .setParameter("filtro", "%" + cliente + "%")
                    .getResultList();
        }
    }

    /**
     * Actualiza la tabla principal con las facturas filtradas por cliente.
     */
    public void FbuscarYMostrar(String texto) {
        vista.tbl_FFacturas.setRowSorter(null);
        DefaultTableModel modelo = crearModelo();
        vista.tbl_FFacturas.setAutoCreateColumnsFromModel(true);
        llenar(modelo, FbuscarPorCliente(texto));
        vista.tbl_FFacturas.setModel(modelo);
    }

    /**
     * Crea y guarda una nueva factura con sus datos de cabecera dentro de una transacción.
     */
    public void Fguardar() {
        Integer cantidad = solicitarCantidad();
        if (cantidad == null) return;
        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Factura f = new Factura();
            leerCabecera(em, f);
            Productos producto = productoSeleccionado(em);
            descontarStock(producto, cantidad);
            f.agregarDetalle(crearDetalle(f, producto, cantidad));
            calcularImportes(f, producto, cantidad);
            em.persist(f);

            tx.commit();
            JOptionPane.showMessageDialog(vista, "Factura guardada con éxito");
            Flistar();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo guardar la factura: " + e.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Actualiza la factura seleccionada y devuelve al inventario el stock del primer detalle si existe.
     */
    public void Factualizar() {
        int id = idSeleccionado();
        if (id == -1) return;
        Integer cantidad = solicitarCantidad();
        if (cantidad == null) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Factura f = em.find(Factura.class, id);
            if (f == null) throw new IllegalStateException("La factura ya no existe");

            for (FacturaDetalle detalle : List.copyOf(f.getDetalles())) {
                devolverStock(detalle.getProductos(), detalle.getCantidad());
                f.removerDetalle(detalle);
            }
            leerCabecera(em, f);
            Productos producto = productoSeleccionado(em);
            descontarStock(producto, cantidad);
            f.agregarDetalle(crearDetalle(f, producto, cantidad));
            calcularImportes(f, producto, cantidad);

            tx.commit();
            JOptionPane.showMessageDialog(vista, "Factura actualizada con éxito");
            Flistar();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo actualizar la factura: " + e.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Pide confirmación, devuelve el stock de los detalles al inventario y elimina la factura.
     */
    public void Feliminar() {
        int id = idSeleccionado();
        if (id == -1) return;

        if (JOptionPane.showConfirmDialog(vista,
                "¿Estás seguro de eliminar esta factura? El stock se devolverá.",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Factura f = em.find(Factura.class, id);
            if (f != null) {
                for (FacturaDetalle d : f.getDetalles()) {
                    devolverStock(d.getProductos(), d.getCantidad());
                }
                em.remove(f);
            }
            tx.commit();
            JOptionPane.showMessageDialog(vista, "Factura eliminada con éxito");
            Flistar();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo eliminar la factura: " + e.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Limpia las cajas de texto del formulario de facturas.
     */
    public void Flimpiar() {
        vista.txt_FNumero.setText("");
        vista.txt_FFecha.setText("");
        vista.txt_FSubTotal.setText("");
        vista.txt_FImpuesto.setText("");
        vista.txt_FTotal.setText("");
    }

    /**
     * Carga los datos de la fila seleccionada en los campos del formulario y combos.
     */
    public void Fcargar() {
        int filaVista = vista.tbl_FFacturas.getSelectedRow();
        if (filaVista < 0) return;
        int fila = vista.tbl_FFacturas.convertRowIndexToModel(filaVista);

        vista.txt_FNumero.setText(String.valueOf(vista.tbl_FFacturas.getValueAt(fila, 3)));
        vista.txt_FFecha.setText(String.valueOf(vista.tbl_FFacturas.getValueAt(fila, 4)));
        vista.txt_FSubTotal.setText(String.valueOf(vista.tbl_FFacturas.getValueAt(fila, 5)));
        vista.txt_FImpuesto.setText(String.valueOf(vista.tbl_FFacturas.getValueAt(fila, 6)));
        vista.txt_FTotal.setText(String.valueOf(vista.tbl_FFacturas.getValueAt(fila, 7)));
        vista.cmb_FCliente.setSelectedItem(String.valueOf(vista.tbl_FFacturas.getValueAt(fila, 2)));

        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            Factura f = em.find(Factura.class, ((Number) vista.tbl_FFacturas.getValueAt(fila, 0)).intValue());
            if (f != null && f.getMetodoPago() != null) {
                MetodoDePago metodoFactura = f.getMetodoPago();
                boolean encontrado = false;
                for (int i = 0; i < vista.cmb_FMetodoPago.getItemCount(); i++) {
                    MetodoDePago metodoCombo = vista.cmb_FMetodoPago.getItemAt(i);
                    if (metodoCombo.getId().equals(metodoFactura.getId())) {
                        vista.cmb_FMetodoPago.setSelectedIndex(i);
                        encontrado = true;
                        break;
                    }
                }
                if (!encontrado) {
                    vista.cmb_FMetodoPago.addItem(metodoFactura);
                    vista.cmb_FMetodoPago.setSelectedItem(metodoFactura);
                }
            }
            if (f != null && !f.getDetalles().isEmpty()) {
                FacturaDetalle d = f.getDetalles().getFirst();
                if (d.getProductos() != null) {
                    vista.cmb_FProducto.setSelectedItem(d.getProductos().getNombre());
                }
            }
        }
    }

    /**
     * Construye un objeto FacturaDetalle vinculando factura, producto, cantidad y precio unitario.
     */
    private FacturaDetalle crearDetalle(Factura f, Productos p, int cantidad) {
        FacturaDetalle linea = new FacturaDetalle();
        linea.setFactura(f);
        linea.setProductos(p);
        linea.setCantidad(cantidad);
        linea.setPrecioUnitario(BigDecimal.valueOf(p.getPrecio()));
        return linea;
    }

    private Integer solicitarCantidad() {
        String entrada = JOptionPane.showInputDialog(vista, "Cantidad del producto:", "1");
        if (entrada == null) return null;
        try {
            int cantidad = Integer.parseInt(entrada.trim());
            if (cantidad <= 0) throw new NumberFormatException();
            return cantidad;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vista, "La cantidad debe ser un entero mayor que cero.");
            return null;
        }
    }

    private void calcularImportes(Factura factura, Productos producto, int cantidad) {
        BigDecimal subtotal = BigDecimal.valueOf(producto.getPrecio())
                .multiply(BigDecimal.valueOf(cantidad)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal impuesto = subtotal.multiply(new BigDecimal("0.15")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(impuesto).setScale(2, RoundingMode.HALF_UP);
        factura.setSubtotal(subtotal);
        factura.setImpuesto(impuesto);
        factura.setTotal(total);
        vista.txt_FSubTotal.setText(subtotal.toPlainString());
        vista.txt_FImpuesto.setText(impuesto.toPlainString());
        vista.txt_FTotal.setText(total.toPlainString());
    }

    /**
     * Lee los campos de cabecera de la vista, valida el cliente y los asigna a la factura.
     */
    private void leerCabecera(EntityManager em, Factura f) {
        f.setNumero(vista.txt_FNumero.getText().trim());
        f.setFecha(LocalDate.parse(vista.txt_FFecha.getText().trim()));

        Object clienteSel = vista.cmb_FCliente.getSelectedItem();
        if (clienteSel == null) throw new IllegalStateException("Selecciona un cliente");
        Cliente c = em.createQuery("FROM Cliente c WHERE c.nombre = :n", Cliente.class)
                .setParameter("n", clienteSel.toString())
                .getResultStream().findFirst()
                .orElseThrow(() -> new IllegalStateException("Cliente no encontrado"));
        f.setCliente(c);

        Object metodoSeleccionado = vista.cmb_FMetodoPago.getSelectedItem();
        if (!(metodoSeleccionado instanceof MetodoDePago metodoCombo)) {
            throw new IllegalStateException("Selecciona un método de pago activo.");
        }
        MetodoDePago metodoPago = em.find(MetodoDePago.class, metodoCombo.getId());
        if (metodoPago == null) throw new IllegalStateException("El método de pago ya no existe.");
        f.setMetodoPago(metodoPago);
    }

    /**
     * Busca y devuelve la entidad Productos correspondiente al nombre seleccionado en el combo.
     */
    private Productos productoSeleccionado(EntityManager em) {
        Object sel = vista.cmb_FProducto.getSelectedItem();
        if (sel == null) throw new IllegalStateException("Selecciona un producto");
        return em.createQuery("FROM Productos p WHERE p.nombre = :n", Productos.class)
                .setParameter("n", sel.toString())
                .getResultStream().findFirst()
                .orElseThrow(() -> new IllegalStateException("Producto no encontrado"));
    }

    /**
     * Verifica disponibilidad y resta la cantidad vendida del stock del producto.
     */
    private void descontarStock(Productos p, int cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        if (p.getCantidad() < cantidad) {
            throw new IllegalStateException("Stock insuficiente de " + p.getNombre()
                    + " (disponible: " + p.getCantidad() + ")");
        }
        p.setCantidad(p.getCantidad() - cantidad);
    }

    /**
     * Suma de vuelta al producto la cantidad de unidades liberadas.
     */
    private void devolverStock(Productos p, int cantidad) {
        p.setCantidad(p.getCantidad() + cantidad);
    }

    /**
     * Recupera el ID de la factura seleccionada mapeando el índice visible al modelo.
     */
    private int idSeleccionado() {
        int filaVista = vista.tbl_FFacturas.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona una factura");
            return -1;
        }
        return ((Number) vista.tbl_FFacturas.getValueAt(vista.tbl_FFacturas.convertRowIndexToModel(filaVista), 0)).intValue();
    }

    /**
     * Consulta JPQL que lista todas las facturas con cliente, número, fecha y total.
     */
    public void FacturasTotal() {
        vista.tbl_FFacturas.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Factura> facturas = em.createQuery(
                            "SELECT f FROM Factura f ORDER BY f.id ASC", Factura.class)
                    .getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Factura f : facturas) {
                resultado.append(" - ID: ")
                        .append(f.getId())
                        .append(" - Cliente: ")
                        .append(f.getCliente().getNombre())
                        .append(" - Número: ")
                        .append(f.getNumero())
                        .append(" - Fecha: ")
                        .append(f.getFecha())
                        .append(" - Total: ")
                        .append(f.getTotal())
                        .append("\n");

            }
            mostrarResultado(resultado.toString(), "ID:", "Cliente", "Número:", "Fecha:", "Total:");
        }
    }

    /**
     * Consulta JPQL que detalla subtotales, impuestos y totales, y calcula la suma global de ventas.
     */
    public void VentasTotal() {
        vista.tbl_JPQLFactura.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Object[]> ventas = em.createQuery(
                    "SELECT f.id, f.subtotal, f.impuesto, f.total FROM Factura f ORDER BY f.id ASC",
                    Object[].class
            ).getResultList();
            BigDecimal sumaVentas = em.createQuery(
                    "SELECT COALESCE(SUM(f.total), 0) FROM Factura f", BigDecimal.class
            ).getSingleResult();
            StringBuilder resultado = new StringBuilder();
            for (Object[] f : ventas) {
                resultado.append(" - ID: ")
                        .append(f[0])
                        .append(" - SUBTOTAL: ")
                        .append(f[1])
                        .append(" - IMPUESTO: ")
                        .append(f[2])
                        .append(" - TOTAL: ")
                        .append(f[3])
                        .append("\n");
            }
            resultado.append("\nSuma total de ventas: ")
                    .append(sumaVentas);
            mostrarResultado(resultado.toString(), "ID", "SUBTOTAL:", "IMPUESTO:", "TOTAL:",
                    "Suma total de ventas:");
        }
    }

    /**
     * Consulta JPQL que obtiene el monto de venta máximo y mínimo entre las facturas.
     */
    public void MaximoYMinimoTotal() {
        vista.tbl_JPQLFactura.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Factura> maxList = em.createQuery(
                    "SELECT f FROM Factura f ORDER BY f.total DESC, f.id ASC", Factura.class
            ).setMaxResults(1).getResultList();
            List<Factura> minList = em.createQuery(
                    "SELECT f FROM Factura f ORDER BY f.total ASC, f.id ASC", Factura.class
            ).setMaxResults(1).getResultList();

            StringBuilder resultado = new StringBuilder();
            if (!maxList.isEmpty()) {
                Factura max = maxList.getFirst();
                resultado.append("Máximo de ventas: ").append(max.getNumero())
                        .append(" (").append(max.getCliente() != null ? max.getCliente().getNombre() : "Sin cliente").append(")")
                        .append(" - ").append(max.getTotal()).append("\n");
            }
            if (!minList.isEmpty()) {
                Factura min = minList.getFirst();
                resultado.append("Mínimo de ventas: ").append(min.getNumero())
                        .append(" (").append(min.getCliente() != null ? min.getCliente().getNombre() : "Sin cliente").append(")")
                        .append(" - ").append(min.getTotal()).append("\n");
            }
            mostrarResultado(resultado.toString(), "Máximo de ventas:", "Mínimo de ventas:");
        }
    }

    /**
     * Consulta JPQL que lista el ID y fecha de cada factura ordenada por ID.
     */
    public void FacturasPorFecha() {
        vista.tbl_JPQLFactura.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Object[]> Fecha = em.createQuery(
                    "SELECT f.id, f.fecha FROM Factura f ORDER BY f.id ASC", Object[].class
            ).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Object[] f : Fecha) {
                resultado.append("- ID:")
                        .append(f[0])
                        .append(" - Fecha: ")
                        .append(f[1])
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID", "Fecha");
        }
    }

    /**
     * Consulta JPQL que lista los clientes registrados con ID, nombre y apellido.
     */
    public void FacturasPorCliente() {
        vista.tbl_JPQLFactura.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Object[]> Clientes = em.createQuery(
                    "SELECT DISTINCT c.id, c.nombre, c.apellido FROM Cliente c ORDER BY c.id ASC", Object[].class
            ).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Object[] c : Clientes) {
                resultado.append(" - ID: ")
                        .append(c[0])
                        .append(" - Nombre: ")
                        .append(c[1])
                        .append(" - Apellido: ")
                        .append(c[2])
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID:", "Nombre:", "Apellido:");
        }
    }

}
