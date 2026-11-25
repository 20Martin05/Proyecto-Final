package Examen.controlador.ventas;

import Examen.modelo.ventas.Cliente;
import Examen.modelo.ventas.Factura;
import Examen.util.ConexionJPA;
import Examen.vista.VentanaEmpresa;
import jakarta.persistence.EntityManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

/**
 * Controlador de clientes: gestiona el CRUD, búsqueda por nombre y consultas JPQL de clientes.
 */
@SuppressWarnings("unchecked")
public class ClientesControlador {
    private final VentanaEmpresa vista;

    /**
     * Recibe la vista principal para leer campos y actualizar tablas o combos.
     */
    public ClientesControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    /**
     * Envía los resultados de las consultas JPQL a la tabla correspondiente de clientes.
     */
    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLClientes, texto, etiquetas);
    }

    /**
     * Define las columnas principales de la tabla de clientes.
     */
    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Nombre", "Apellido", "Cédula", "Teléfono", "Correo"}, 0);
    }

    /**
     * Capitaliza la inicial de cada palabra para estandarizar nombres y apellidos.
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
     * Recorre la lista de clientes y agrega cada registro al modelo de tabla.
     */
    private void llenar(DefaultTableModel modelo, List<Cliente> lista) {
        for (Cliente c : lista) {
            modelo.addRow(new Object[]{
                    c.getId(), c.getNombre(), c.getApellido(), c.getCedula(), c.getTelefono(), c.getCorreo()
            });
        }
    }

    /**
     * Consulta todos los clientes ordenados por ID y actualiza la tabla principal.
     */
    public void CLlistar() {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_CLClientes.setRowSorter(null);
        vista.tbl_CLClientes.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            llenar(modelo, em.createQuery("FROM Cliente c ORDER BY c.id ASC", Cliente.class).getResultList());
        }
        vista.tbl_CLClientes.setModel(modelo);
    }

    /**
     * Carga los números de factura existentes en el combo auxiliar de facturas.
     */
    public void cargarComboFacturas() {
        if (vista.cmb_PRFactura == null) return;
        vista.cmb_PRFactura.removeAllItems();
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            for (Factura f : em.createQuery("FROM Factura", Factura.class).getResultList()) {
                vista.cmb_PRFactura.addItem(f.getNumero());
            }
        }
    }

    /**
     * Busca clientes cuyo nombre contenga el texto indicado sin distinguir mayúsculas.
     */
    public List<Cliente> CLbuscarPorNombre(String nombre) {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            return em.createQuery(
                            "SELECT c FROM Cliente c WHERE LOWER(c.nombre) LIKE LOWER(:nombre) ORDER BY c.id ASC",
                            Cliente.class)
                    .setParameter("nombre", "%" + nombre + "%")
                    .getResultList();
        }
    }

    /**
     * Muestra en la tabla los clientes filtrados por nombre.
     */
    public void CLbuscarYMostrar(String texto) {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_CLClientes.setRowSorter(null);
        vista.tbl_CLClientes.setAutoCreateColumnsFromModel(true);
        llenar(modelo, CLbuscarPorNombre(texto));
        vista.tbl_CLClientes.setModel(modelo);
    }

    /**
     * Recupera el ID del cliente seleccionado mapeando la fila visible al modelo de tabla.
     */
    private int idSeleccionado() {
        int filaVista = vista.tbl_CLClientes.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona un cliente de la tabla primero");
            return -1;
        }
        int fila = vista.tbl_CLClientes.convertRowIndexToModel(filaVista);
        return ((Number) vista.tbl_CLClientes.getValueAt(fila, 0)).intValue();
    }

    /**
     * Verifica que nombre, apellido y cédula no estén vacíos.
     */
    private boolean camposValidos(String nombre, String apellido, String cedula) {
        if (nombre.isBlank() || apellido.isBlank() || cedula.isBlank()) {
            JOptionPane.showMessageDialog(vista, "Nombre, apellido y cédula son obligatorios.");
            return false;
        }
        return true;
    }

    /**
     * Carga los clientes en el combo de cotizaciones.
     */
    private void cargarCombos(EntityManager em) {
        vista.cmb_CTCliente.removeAllItems();
        for (Cliente c : em.createQuery("FROM Cliente c ORDER BY c.id ASC", Cliente.class).getResultList()) {
            vista.cmb_CTCliente.addItem(c);
        }
    }

    /**
     * Extrae el ID como String del cliente seleccionado en un combo.
     */
    private String valorComboCliente(JComboBox combo) {
        Object valor = combo.getSelectedItem();
        if (valor == null) return "";
        if (valor instanceof Cliente cliente) return String.valueOf(cliente.getId());
        return valor.toString().trim();
    }

    /**
     * Valida campos, formatea datos y guarda un nuevo cliente en la base de datos.
     */
    public void CLguardar() {
        String nombre = capitalizar(vista.txt_CLNombre.getText());
        String apellido = capitalizar(vista.txt_CLApellido.getText());
        String cedula = vista.txt_CLCedula.getText().trim();
        String telefono = vista.txt_CLTelefono.getText().trim();
        String correo = vista.txt_CLCorreo.getText().trim().toLowerCase();

        if (!camposValidos(nombre, apellido, cedula)) return;

        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            Cliente nuevo = new Cliente();
            nuevo.setNombre(nombre);
            nuevo.setApellido(apellido);
            nuevo.setCedula(cedula);
            nuevo.setTelefono(telefono);
            nuevo.setCorreo(correo);

            em.getTransaction().begin();
            em.persist(nuevo);
            em.getTransaction().commit();
            JOptionPane.showMessageDialog(vista, "Cliente guardado con éxito");
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(vista, "No se pudo guardar el cliente: " + ex.getMessage());
        }
        CLlistar();
        cargarComboFacturas();
    }

    /**
     * Actualiza los datos del cliente seleccionado y refresca la tabla principal.
     */
    public void CLactualizar() {
        int id = idSeleccionado();
        if (id == -1) return;

        String nuevoNombre = capitalizar(vista.txt_CLNombre.getText());
        String nuevoApellido = capitalizar(vista.txt_CLApellido.getText());
        String nuevaCedula = vista.txt_CLCedula.getText().trim();
        String nuevoTelefono = vista.txt_CLTelefono.getText().trim();
        String nuevoCorreo = vista.txt_CLCorreo.getText().trim().toLowerCase();

        if (!camposValidos(nuevoNombre, nuevoApellido, nuevaCedula)) return;

        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            em.getTransaction().begin();
            Cliente cliente = em.find(Cliente.class, id);
            if (cliente != null) {
                cliente.setNombre(nuevoNombre);
                cliente.setApellido(nuevoApellido);
                cliente.setCedula(nuevaCedula);
                cliente.setTelefono(nuevoTelefono);
                cliente.setCorreo(nuevoCorreo);
            }
            em.getTransaction().commit();
            JOptionPane.showMessageDialog(vista, "Cliente actualizado con éxito");
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(vista, "No se pudo actualizar el cliente: " + ex.getMessage());
        }
        CLlistar();
    }

    /**
     * Impide borrar clientes con facturas asociadas y elimina el registro seleccionado previa confirmación.
     */
    public void CLeliminar() {
        int id = idSeleccionado();
        if (id == -1) return;

        int confirmacion = JOptionPane.showConfirmDialog(vista,
                "¿Estás seguro de eliminar este cliente?", "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (confirmacion != JOptionPane.YES_OPTION) return;

        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            long facturas = em.createQuery(
                            "SELECT COUNT(f) FROM Factura f WHERE f.cliente.id = :id", Long.class)
                    .setParameter("id", id)
                    .getSingleResult();
            if (facturas > 0) {
                JOptionPane.showMessageDialog(vista,
                        "No se puede eliminar: el cliente tiene " + facturas + " factura(s) registradas.");
                return;
            }

            em.getTransaction().begin();
            Cliente cliente = em.find(Cliente.class, id);
            if (cliente != null) em.remove(cliente);
            em.getTransaction().commit();
            JOptionPane.showMessageDialog(vista, "Cliente eliminado con éxito");
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(vista, "No se pudo eliminar el cliente: " + ex.getMessage());
        }
        CLlistar();
        cargarComboFacturas();
    }

    /**
     * Limpia todas las cajas de texto del formulario de clientes.
     */
    public void CLlimpiar() {
        vista.txt_CLNombre.setText("");
        vista.txt_CLApellido.setText("");
        vista.txt_CLCedula.setText("");
        vista.txt_CLTelefono.setText("");
        vista.txt_CLCorreo.setText("");
    }

    /**
     * Consulta JPQL que muestra todos los clientes registrados con sus datos completos.
     */
    public void ClientesTotal() {
        vista.tbl_JPQLClientes.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Cliente> clientes = em.createQuery("SELECT c FROM Cliente c", Cliente.class
            ).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Cliente c : clientes) {
                resultado.append(" - ID: ")
                        .append(c.getId())
                        .append(" - NOMBRE: ")
                        .append(c.getNombre())
                        .append(" - APELLIDO: ")
                        .append(c.getApellido())
                        .append(" - CEDULA: ")
                        .append(c.getCedula())
                        .append(" - TELÉFONO: ")
                        .append(c.getTelefono())
                        .append(" - CORREO: ")
                        .append(c.getCorreo())
                        .append("\n");

            }
            mostrarResultado(resultado.toString(), "ID", "NOMBRE", "APELLIDO", "CEDULA", "TELÉFONO", "CORREO");
        }
    }

    /**
     * Consulta JPQL con JOIN que muestra los clientes que tienen facturas emitidas y su número de factura.
     */
    public void ClientesConFactura() {
        vista.tbl_JPQLClientes.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Object[]> clientes = em.createQuery(
                    "SELECT DISTINCT c.id, f.numero, c.nombre, c.apellido " +
                            "FROM Factura f JOIN f.cliente c " +
                            "ORDER BY c.id ASC, f.numero ASC",
                    Object[].class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Object[] c : clientes) {
                resultado.append(" - ID: ")
                        .append(c[0])
                        .append(" - FACTURA: ")
                        .append(c[1])
                        .append(" - NOMBRE: ")
                        .append(c[2])
                        .append(" - APELLIDO: ")
                        .append(c[3])
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID:", "FACTURA:", "NOMBRE:", "APELLIDO:");
        }
    }

    /**
     * Consulta JPQL que obtiene el ID y nombre de los clientes ordenados por ID.
     */
    public void ClientesPorNombre() {
        vista.tbl_JPQLClientes.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Object[]> clientes = em.createQuery(
                    "SELECT c.id, c.nombre FROM Cliente c " +
                            "ORDER BY c.id ASC", Object[].class
            ).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Object[] c : clientes) {
                resultado.append(" - ID: ")
                        .append(c[0])
                        .append(" - NOMBRE: ")
                        .append(c[1])
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID:", "NOMBRE:");
        }
    }

    /**
     * Consulta JPQL que obtiene el ID y apellido de los clientes ordenados por ID.
     */
    public void ClientesPorApellido() {
        vista.tbl_JPQLClientes.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Object[]> clientes = em.createQuery(
                    "SELECT c.id, c.apellido FROM Cliente c " +
                            "ORDER BY c.id ASC", Object[].class
            ).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Object[] c : clientes) {
                resultado.append(" - ID: ")
                        .append(c[0])
                        .append(" - APELLIDO: ")
                        .append(c[1])
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID:", "APELLIDO:");
        }
    }

}