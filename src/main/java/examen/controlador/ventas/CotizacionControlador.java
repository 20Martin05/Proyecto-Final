package examen.controlador.ventas;

import examen.modelo.ventas.Cliente;
import examen.modelo.ventas.Cotizacion;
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
 * Controlador de cotizaciones: gestiona el CRUD de cotizaciones, validez, totales y consultas JPQL.
 */
public class CotizacionControlador {
    private final VentanaEmpresa vista;

    /**
     * Recibe la vista principal para leer campos y actualizar tablas o combos de cotizaciones.
     */
    public CotizacionControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    /**
     * Envía los resultados formateados de las consultas JPQL a la tabla de cotizaciones.
     */
    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLCT, texto, etiquetas);
    }

    /**
     * Define las columnas de la tabla principal de cotizaciones.
     */
    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Número", "Fecha", "Total", "Cliente ID", "Validez", "Estado"}, 0);
    }

    /**
     * Recorre la lista de cotizaciones y agrega cada registro al modelo de tabla.
     */
    private void llenar(DefaultTableModel modelo, List<Cotizacion> cotizaciones) {
        for (Cotizacion cotizacion : cotizaciones) {
            agregarFila(modelo, cotizacion);
        }
    }

    /**
     * Inserta una fila en la tabla con los datos de la cotización y el ID de su cliente si existe.
     */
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

    /**
     * Actualiza el combo de clientes y carga todas las cotizaciones ordenadas por ID en la tabla.
     */
    public void CTlistar() {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_CTTabla.setRowSorter(null);
        vista.tbl_CTTabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            cargarCombos(em);
            llenar(modelo, em.createQuery("FROM Cotizacion c ORDER BY c.id ASC", Cotizacion.class).getResultList());
        }
        vista.tbl_CTTabla.setModel(modelo);
    }

    public void CTbuscarYMostrar(String texto) {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_CTTabla.setRowSorter(null);
        vista.tbl_CTTabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Cotizacion> cotizaciones = em.createQuery(
                            "SELECT c FROM Cotizacion c LEFT JOIN c.cliente cl " +
                                    "WHERE LOWER(COALESCE(c.numero, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(c.estado, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(cl.nombre, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(cl.apellido, '')) LIKE :filtro ORDER BY c.id ASC",
                            Cotizacion.class)
                    .setParameter("filtro", "%" + texto.toLowerCase() + "%")
                    .getResultList();
            llenar(modelo, cotizaciones);
        }
        vista.tbl_CTTabla.setModel(modelo);
    }

    /**
     * Consulta los clientes registrados para llenar el JComboBox de cotizaciones.
     */
    private void cargarCombos(EntityManager em) {
        vista.cmb_CTCliente.removeAllItems();
        for (Cliente c : em.createQuery("FROM Cliente c ORDER BY c.id ASC", Cliente.class).getResultList()) {
            vista.cmb_CTCliente.addItem(c);
        }
    }

    /**
     * Extrae el ID como String del cliente seleccionado en el combo.
     */
    private String valorCombo(JComboBox<?> combo) {
        Object valor = combo.getSelectedItem();
        if (valor == null) return "";
        if (valor instanceof Cliente cliente) return String.valueOf(cliente.getId());
        return valor.toString().trim();
    }

    /**
     * Verifica que número, fecha, total, cliente y validez estén completos.
     */
    private boolean camposInvalidos(String numero, String fecha, String total, String clienteId, String validez) {
        if (numero.isBlank() || fecha.isBlank() || total.isBlank() || clienteId.isBlank() || validez.isBlank()) {
            JOptionPane.showMessageDialog(vista, "Número, Fecha, Total, Cliente y Validez son obligatorios.");
            return true;
        }
        try {
            if (new BigDecimal(total).signum() < 0 || Integer.parseInt(validez) <= 0) {
                JOptionPane.showMessageDialog(vista, "El total no puede ser negativo y la validez debe ser mayor que cero.");
                return true;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vista, "Ingresa un total y una validez numéricos válidos.");
            return true;
        }
        return false;
    }

    /**
     * Valida datos, verifica que exista el cliente y guarda una nueva cotización en estado "Vigente".
     */
    public void CTguardar() {
        String numero = vista.txt_CTNumero.getText().trim();
        String fecha = vista.txt_CTFecha.getText().trim();
        String totalStr = vista.txt_CTTotal.getText().trim();
        String clienteIdStr = valorCombo(vista.cmb_CTCliente);
        String validezStr = vista.txt_CTValidez.getText().trim();
        if (camposInvalidos(numero, fecha, totalStr, clienteIdStr, validezStr)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            BigDecimal total = new BigDecimal(totalStr);
            LocalDate f = LocalDate.parse(fecha);
            int idCli = Integer.parseInt(clienteIdStr);
            int validez = Integer.parseInt(validezStr);

            Cliente cli = em.find(Cliente.class, idCli);
            if (cli == null) {
                throw new IllegalStateException("El cliente con ID " + idCli + " no existe.");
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

    /**
     * Actualiza la cotización seleccionada dentro de una transacción y refresca la tabla.
     */
    public void CTactualizar() {
        int id = idSeleccionado();
        if (id == -1) return;

        String numero = vista.txt_CTNumero.getText().trim();
        String fecha = vista.txt_CTFecha.getText().trim();
        String totalStr = vista.txt_CTTotal.getText().trim();
        String clienteIdStr = valorCombo(vista.cmb_CTCliente);
        String validezStr = vista.txt_CTValidez.getText().trim();
        if (camposInvalidos(numero, fecha, totalStr, clienteIdStr, validezStr)) return;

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

    /**
     * Solicita confirmación y elimina de la base de datos la cotización seleccionada.
     */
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

    /**
     * Limpia las cajas de texto y deselecciona el combo de cliente.
     */
    public void CTlimpiar() {
        vista.txt_CTNumero.setText("");
        vista.txt_CTFecha.setText("");
        vista.txt_CTTotal.setText("");
        vista.cmb_CTCliente.setSelectedIndex(-1);
        vista.txt_CTValidez.setText("");
    }

    /**
     * Obtiene el ID de la cotización seleccionada convirtiendo la fila visible al modelo.
     */
    private int idSeleccionado() {
        int filaVista = vista.tbl_CTTabla.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona una cotización de la tabla primero");
            return -1;
        }
        return ((Number) vista.tbl_CTTabla.getValueAt(vista.tbl_CTTabla.convertRowIndexToModel(filaVista), 0)).intValue();
    }

    /**
     * Consulta JPQL que lista todas las cotizaciones ordenadas por ID.
     */
    public void CTTodas() {
        vista.tbl_JPQLCT.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Cotizacion> registros = em.createQuery(
                    "SELECT c FROM Cotizacion c ORDER BY c.id ASC", Cotizacion.class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Cotizacion c : registros) {
                resultado.append(" - ID: ")
                        .append(c.getId())
                        .append(" - Número: ")
                        .append(c.getNumero())
                        .append(" - Fecha: ")
                        .append(c.getFecha())
                        .append(" - Total: ")
                        .append(c.getTotal())
                        .append(" - Estado: ")
                        .append(c.getEstado())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID", "Número", "Fecha", "Total", "Estado");
        }
    }

    /**
     * Consulta JPQL que filtra las cotizaciones vigentes ordenadas por fecha e ID descendentes.
     */
    public void CTVigentes() {
        vista.tbl_JPQLCT.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Cotizacion> registros = em.createQuery(
                    "SELECT c FROM Cotizacion c WHERE LOWER(TRIM(c.estado)) IN ('aprobada', 'pendiente', 'vigente') ORDER BY c.fecha DESC, c.id DESC",
                    Cotizacion.class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Cotizacion c : registros) {
                resultado.append(" - ID: ")
                        .append(c.getId())
                        .append(" - Número: ")
                        .append(c.getNumero())
                        .append(" - Fecha: ")
                        .append(c.getFecha())
                        .append(" - Total: ")
                        .append(c.getTotal())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID", "Número", "Fecha", "Total");
        }
    }

    /**
     * Consulta JPQL que obtiene el total máximo y mínimo registrado entre las cotizaciones.
     */
    public void CTMayorTotal() {
        vista.tbl_JPQLCT.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Cotizacion> maxList = em.createQuery(
                    "SELECT c FROM Cotizacion c ORDER BY c.total DESC, c.id ASC", Cotizacion.class
            ).setMaxResults(1).getResultList();
            List<Cotizacion> minList = em.createQuery(
                    "SELECT c FROM Cotizacion c ORDER BY c.total ASC, c.id ASC", Cotizacion.class
            ).setMaxResults(1).getResultList();

            StringBuilder resultado = new StringBuilder();
            if (!maxList.isEmpty()) {
                Cotizacion max = maxList.getFirst();
                resultado.append(" - Cotización Máxima: ").append(max.getNumero())
                        .append(" (").append(max.getCliente() != null ? max.getCliente().getNombre() : "Sin cliente").append(")")
                        .append(" - Total: ").append(max.getTotal()).append("\n");
            }
            if (!minList.isEmpty()) {
                Cotizacion min = minList.getFirst();
                resultado.append(" - Cotización Mínima: ").append(min.getNumero())
                        .append(" (").append(min.getCliente() != null ? min.getCliente().getNombre() : "Sin cliente").append(")")
                        .append(" - Total: ").append(min.getTotal()).append("\n");
            }

            mostrarResultado(resultado.toString(), "Cotización Máxima", "Cotización Mínima", "Total");
        }
    }

    /**
     * Consulta JPQL con LEFT JOIN que agrupa cotizaciones por cliente con conteo y suma total.
     */
    public void CTPorCliente() {
        vista.tbl_JPQLCT.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Object[]> registros = em.createQuery(
                    "SELECT COALESCE(cl.nombre, 'Sin cliente'), COUNT(c), COALESCE(SUM(c.total), 0) " +
                            "FROM Cotizacion c LEFT JOIN c.cliente cl " +
                            "GROUP BY cl.id, cl.nombre " +
                            "ORDER BY COALESCE(SUM(c.total), 0) DESC, COUNT(c) DESC",
                    Object[].class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Object[] fila : registros) {
                resultado.append(" - Cliente: ")
                        .append(fila[0])
                        .append(" - Cotizaciones: ")
                        .append(fila[1])
                        .append(" - Total: ")
                        .append(fila[2])
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "Cliente", "Cotizaciones", "Total");
        }
    }
}
