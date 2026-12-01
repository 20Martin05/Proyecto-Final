package examen.controlador.compras;

import examen.modelo.compras.Proveedor;
import examen.util.ConexionJPA;
import examen.util.Texto;
import examen.vista.VentanaEmpresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

/**
 * Controlador de proveedores: gestiona el CRUD de proveedores y ejecuta consultas JPQL relacionadas.
 */
public class ProveedorControlador {
    private final VentanaEmpresa vista;

    /**
     * Recibe la vista principal para acceder a los campos y tablas de proveedores.
     */
    public ProveedorControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    /**
     * Muestra la salida de las consultas JPQL en la tabla correspondiente de la vista.
     */
    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLPV, texto, etiquetas);
    }

    /**
     * Crea el modelo de tabla con las columnas de proveedor.
     */
    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "RUC", "Nombre", "Teléfono", "Correo", "Dirección", "Estado"}, 0);
    }

    /**
     * Llena el modelo de tabla iterando sobre la lista de proveedores.
     */
    private void llenar(DefaultTableModel modelo, List<Proveedor> proveedores) {
        for (Proveedor proveedor : proveedores) {
            agregarFila(modelo, proveedor);
        }
    }

    /**
     * Agrega una fila a la tabla con los atributos del proveedor.
     */
    private void agregarFila(DefaultTableModel modelo, Proveedor proveedor) {
        modelo.addRow(new Object[]{
                proveedor.getId(),
                proveedor.getRuc(),
                proveedor.getNombre(),
                proveedor.getTelefono(),
                proveedor.getCorreo(),
                proveedor.getDireccion(),
                proveedor.getEstado()
        });
    }

    /**
     * Consulta todos los proveedores ordenados por ID y actualiza la tabla de la vista.
     */
    public void PVlistar() {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_PVTabla.setRowSorter(null);
        vista.tbl_PVTabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            llenar(modelo, em.createQuery("FROM Proveedor pr ORDER BY pr.id ASC", Proveedor.class).getResultList());
        }
        vista.tbl_PVTabla.setModel(modelo);
    }

    public void PVbuscarYMostrar(String texto) {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_PVTabla.setRowSorter(null);
        vista.tbl_PVTabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Proveedor> proveedores = em.createQuery(
                            "SELECT p FROM Proveedor p WHERE LOWER(COALESCE(p.ruc, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(p.nombre, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(p.telefono, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(p.correo, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(p.direccion, '')) LIKE :filtro ORDER BY p.id ASC",
                            Proveedor.class)
                    .setParameter("filtro", "%" + texto.toLowerCase() + "%")
                    .getResultList();
            llenar(modelo, proveedores);
        }
        vista.tbl_PVTabla.setModel(modelo);
    }

    /**
     * Valida que los campos obligatorios del proveedor no estén vacíos.
     */
    private boolean camposInvalidos(String ruc, String nombre, String telefono, String correo, String direccion) {
        if (ruc.isBlank() || nombre.isBlank() || telefono.isBlank() || correo.isBlank() || direccion.isBlank()) {
            JOptionPane.showMessageDialog(vista, "Ruc, Nombre, Teléfono, Correo, Dirección son obligatorios.");
            return true;
        }
        return false;
    }

    /**
     * Crea y guarda un nuevo proveedor en la base de datos usando una transacción JPA.
     */
    public void PVguardar() {
        String ruc = vista.txt_PVRuc.getText().trim();
        String nombre = vista.txt_PVNombre.getText().trim();
        String telefono = vista.txt_PVTelefono.getText().trim();
        String correo = vista.txt_PVCorreo.getText().trim();
        String direccion = vista.txt_PVDireccion.getText().trim();
        if (camposInvalidos(ruc, nombre, telefono, correo, direccion)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            Proveedor nuevo = new Proveedor();
            nuevo.setRuc(Texto.capitalizar(ruc));
            nuevo.setNombre(Texto.capitalizar(nombre));
            nuevo.setTelefono(Texto.capitalizar(telefono));
            nuevo.setCorreo(Texto.capitalizar(correo));
            nuevo.setDireccion(Texto.capitalizar(direccion));

            tx.begin();
            em.persist(nuevo);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Guardado con éxito");
            PVlistar();
        } catch (RuntimeException ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo guardar el proveedor: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Actualiza los datos del proveedor seleccionado dentro de una transacción y refresca la tabla.
     */
    public void PVactualizar() {
        int id = idSeleccionado();
        if (id == -1) return;

        String ruc = vista.txt_PVRuc.getText().trim();
        String nombre = vista.txt_PVNombre.getText().trim();
        String telefono = vista.txt_PVTelefono.getText().trim();
        String correo = vista.txt_PVCorreo.getText().trim();
        String direccion = vista.txt_PVDireccion.getText().trim();
        if (camposInvalidos(ruc, nombre, telefono, correo, direccion)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Proveedor proveedor = em.find(Proveedor.class, id);
            if (proveedor == null) throw new IllegalStateException("El proveedor ya no existe");
            proveedor.setRuc(Texto.capitalizar(ruc));
            proveedor.setNombre(Texto.capitalizar(nombre));
            proveedor.setTelefono(Texto.capitalizar(telefono));
            proveedor.setCorreo(Texto.capitalizar(correo));
            proveedor.setDireccion(Texto.capitalizar(direccion));
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Actualizado con éxito");
            PVlistar();
        } catch (RuntimeException ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo actualizar el proveedor: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Solicita confirmación y elimina de la base de datos el proveedor seleccionado.
     */
    public void PVeliminar() {
        int id = idSeleccionado();
        if (id == -1) return;

        if (JOptionPane.showConfirmDialog(vista, "¿Estás seguro de eliminar este proveedor?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Proveedor proveedor = em.find(Proveedor.class, id);
            if (proveedor != null) em.remove(proveedor);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Eliminado con éxito");
            PVlistar();
        } catch (RuntimeException ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo eliminar el proveedor: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Limpia todos los campos de texto del formulario de proveedores.
     */
    public void Plimpiar() {
        vista.txt_PVRuc.setText("");
        vista.txt_PVNombre.setText("");
        vista.txt_PVTelefono.setText("");
        vista.txt_PVCorreo.setText("");
        vista.txt_PVDireccion.setText("");
    }

    /**
     * Obtiene el ID del proveedor seleccionado en la tabla mapeando la fila de vista al modelo.
     */
    private int idSeleccionado() {
        int filaVista = vista.tbl_PVTabla.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona un proveedor de la tabla primero");
            return -1;
        }
        return ((Number) vista.tbl_PVTabla.getValueAt(vista.tbl_PVTabla.convertRowIndexToModel(filaVista), 0)).intValue();
    }

    /**
     * Consulta JPQL que lista todos los proveedores mostrando ID, nombre y correo.
     */
    public void PVTodos() {
        vista.tbl_JPQLPV.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Proveedor> lista = em.createQuery(
                    "SELECT p FROM Proveedor p ORDER BY p.id ASC", Proveedor.class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Proveedor p : lista) {
                resultado.append(" - ID: ")
                        .append(p.getId())
                        .append(" - Nombre: ")
                        .append(p.getNombre())
                        .append(" - Correo: ")
                        .append(p.getCorreo())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID", "Nombre", "Correo");
        }
    }

    /**
     * Consulta JPQL que obtiene los proveedores activos (`estado = true`) ordenados por nombre.
     */
    public void PVActivos() {
        vista.tbl_JPQLPV.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Proveedor> lista = em.createQuery(
                    "SELECT p FROM Proveedor p WHERE p.estado = true ORDER BY p.nombre", Proveedor.class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Proveedor p : lista) {
                resultado.append(" - ID: ")
                        .append(p.getId())
                        .append(" - Nombre: ")
                        .append(p.getNombre())
                        .append(" - Correo: ")
                        .append(p.getCorreo())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID", "Nombre", "Correo");
        }
    }

    /**
     * Consulta JPQL que cuenta cuántas compras tiene cada proveedor ordenando por cantidad descendente.
     */
    public void PVConCompras() {
        vista.tbl_JPQLPV.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Object[]> lista = em.createQuery(
                    "SELECT c.proveedor.nombre, COUNT(c) FROM Compra c GROUP BY c.proveedor.id, c.proveedor.nombre ORDER BY COUNT(c) DESC",
                    Object[].class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Object[] p : lista) {
                resultado.append(" - Proveedor: ")
                        .append(p[0])
                        .append(" - Compras: ")
                        .append(p[1])
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "Proveedor", "Compras");
        }
    }

    /**
     * Consulta JPQL que ordena los proveedores por dirección y nombre.
     */
    public void PVPorCiudad() {
        vista.tbl_JPQLPV.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Proveedor> lista = em.createQuery(
                    "SELECT p FROM Proveedor p ORDER BY p.direccion, p.nombre", Proveedor.class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Proveedor p : lista) {
                resultado.append(" - Proveedor: ")
                        .append(p.getNombre())
                        .append(" - Dirección: ")
                        .append(p.getDireccion())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "Proveedor", "Dirección");
        }
    }
}