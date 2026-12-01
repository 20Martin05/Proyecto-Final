package examen.controlador.organizacion;

import examen.modelo.organizacion.Sucursal;
import examen.util.ConexionJPA;
import examen.util.Texto;
import examen.vista.VentanaEmpresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

/**
 * Controlador de sucursales: gestiona el CRUD de sucursales y sus consultas JPQL de ubicación y personal.
 */
public class SucursalControlador {
    private final VentanaEmpresa vista;

    /**
     * Guarda la referencia de la vista principal para leer campos y refrescar tablas de sucursales.
     */
    public SucursalControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    /**
     * Muestra los resultados de las consultas JPQL en la tabla correspondiente de sucursales.
     */
    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLSC, texto, etiquetas);
    }

    /**
     * Define las columnas de la tabla principal de sucursales.
     */
    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Nombre", "Ciudad", "Dirección", "Teléfono", "Estado"}, 0);
    }

    /**
     * Recorre la lista de sucursales y agrega cada registro al modelo de tabla.
     */
    private void llenar(DefaultTableModel modelo, List<Sucursal> sucursales) {
        for (Sucursal sucursal : sucursales) {
            agregarFila(modelo, sucursal);
        }
    }

    /**
     * Inserta una fila con los atributos de una Sucursal en el modelo de la tabla.
     */
    private void agregarFila(DefaultTableModel modelo, Sucursal sucursal) {
        modelo.addRow(new Object[]{
                sucursal.getId(),
                sucursal.getNombre(),
                sucursal.getCiudad(),
                sucursal.getDireccion(),
                sucursal.getTelefono(),
                sucursal.getEstado()
        });
    }

    /**
     * Consulta todas las sucursales ordenadas por ID y actualiza la tabla de la vista.
     */
    public void SClistar() {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_SCTabla.setRowSorter(null);
        vista.tbl_SCTabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            llenar(modelo, em.createQuery("FROM Sucursal s ORDER BY s.id ASC", Sucursal.class).getResultList());
        }
        vista.tbl_SCTabla.setModel(modelo);
    }

    public void SCbuscarYMostrar(String texto) {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_SCTabla.setRowSorter(null);
        vista.tbl_SCTabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Sucursal> sucursales = em.createQuery(
                            "SELECT s FROM Sucursal s WHERE LOWER(COALESCE(s.nombre, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(s.ciudad, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(s.direccion, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(s.telefono, '')) LIKE :filtro ORDER BY s.id ASC",
                            Sucursal.class)
                    .setParameter("filtro", "%" + texto.toLowerCase() + "%")
                    .getResultList();
            llenar(modelo, sucursales);
        }
        vista.tbl_SCTabla.setModel(modelo);
    }

    /**
     * Valida que nombre, ciudad, dirección y teléfono no estén vacíos.
     */
    private boolean camposInvalidos(String nombre, String ciudad, String direccion, String telefono) {
        if (nombre.isBlank() || ciudad.isBlank() || direccion.isBlank() || telefono.isBlank()) {
            JOptionPane.showMessageDialog(vista, "Nombre, Ciudad, Dirección y Teléfono son obligatorios.");
            return true;
        }
        return false;
    }

    /**
     * Crea y guarda una nueva sucursal activa en la base de datos dentro de una transacción.
     */
    public void SCguardar() {
        String nombre = vista.txt_SCNombre.getText().trim();
        String ciudad = vista.txt_SCCiudad.getText().trim();
        String direccion = vista.txt_SCDireccion.getText().trim();
        String telefono = vista.txt_SCTelefono.getText().trim();
        if (camposInvalidos(nombre, ciudad, direccion, telefono)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            Sucursal nueva = new Sucursal();
            nueva.setNombre(Texto.capitalizar(nombre));
            nueva.setCiudad(Texto.capitalizar(ciudad));
            nueva.setDireccion(Texto.capitalizar(direccion));
            nueva.setTelefono(telefono);
            nueva.setEstado(true);

            tx.begin();
            em.persist(nueva);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Sucursal guardada con éxito");
            SClistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo guardar la sucursal: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Actualiza los datos de la sucursal seleccionada y refresca la tabla principal.
     */
    public void SCactualizar() {
        int id = idSeleccionado();
        if (id == -1) return;

        String nombre = vista.txt_SCNombre.getText().trim();
        String ciudad = vista.txt_SCCiudad.getText().trim();
        String direccion = vista.txt_SCDireccion.getText().trim();
        String telefono = vista.txt_SCTelefono.getText().trim();
        if (camposInvalidos(nombre, ciudad, direccion, telefono)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Sucursal sucursal = em.find(Sucursal.class, id);
            if (sucursal == null) throw new IllegalStateException("La sucursal ya no existe");

            sucursal.setNombre(Texto.capitalizar(nombre));
            sucursal.setCiudad(Texto.capitalizar(ciudad));
            sucursal.setDireccion(Texto.capitalizar(direccion));
            sucursal.setTelefono(telefono);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Sucursal actualizada con éxito");
            SClistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo actualizar la sucursal: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Solicita confirmación y elimina de la base de datos la sucursal seleccionada.
     */
    public void SCeliminar() {
        int id = idSeleccionado();
        if (id == -1) return;

        if (JOptionPane.showConfirmDialog(vista, "¿Estás seguro de eliminar esta sucursal?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Sucursal sucursal = em.find(Sucursal.class, id);
            if (sucursal != null) em.remove(sucursal);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Sucursal eliminada con éxito");
            SClistar();
        } catch (RuntimeException ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo eliminar la sucursal: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Limpia todas las cajas de texto del formulario de sucursales.
     */
    public void SClimpiar() {
        vista.txt_SCNombre.setText("");
        vista.txt_SCCiudad.setText("");
        vista.txt_SCDireccion.setText("");
        vista.txt_SCTelefono.setText("");
        vista.txt_SCEstado.setText("");
    }

    /**
     * Recupera el ID de la sucursal seleccionada mapeando el índice de vista al modelo.
     */
    private int idSeleccionado() {
        int filaVista = vista.tbl_SCTabla.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona una sucursal de la tabla primero");
            return -1;
        }
        return ((Number) vista.tbl_SCTabla.getValueAt(vista.tbl_SCTabla.convertRowIndexToModel(filaVista), 0)).intValue();
    }

    /**
     * Consulta JPQL que muestra todas las sucursales ordenadas por ID.
     */
    public void SCTodas() {
        vista.tbl_JPQLSC.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Sucursal> registros = em.createQuery(
                    "SELECT s FROM Sucursal s ORDER BY s.id ASC", Sucursal.class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Sucursal s : registros) {
                resultado.append(" - ID: ")
                        .append(s.getId())
                        .append(" - Nombre: ")
                        .append(s.getNombre())
                        .append(" - Ciudad: ")
                        .append(s.getCiudad())
                        .append(" - Teléfono: ")
                        .append(s.getTelefono())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID", "Nombre", "Ciudad", "Teléfono");
        }
    }

    /**
     * Consulta JPQL que lista únicamente las sucursales activas (`estado = true`).
     */
    public void SCActivas() {
        vista.tbl_JPQLSC.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Sucursal> registros = em.createQuery(
                    "SELECT s FROM Sucursal s WHERE s.estado = true ORDER BY s.id ASC", Sucursal.class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Sucursal s : registros) {
                resultado.append(" - ID: ")
                        .append(s.getId())
                        .append(" - Nombre: ")
                        .append(s.getNombre())
                        .append(" - Ciudad: ")
                        .append(s.getCiudad())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID", "Nombre", "Ciudad");
        }
    }

    /**
     * Consulta JPQL que ordena las sucursales alfabéticamente por ciudad y nombre.
     */
    public void SCPorCiudad() {
        vista.tbl_JPQLSC.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Sucursal> registros = em.createQuery(
                    "SELECT s FROM Sucursal s ORDER BY COALESCE(s.ciudad, '') ASC, COALESCE(s.nombre, '') ASC, s.id ASC",
                    Sucursal.class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Sucursal s : registros) {
                resultado.append(" - Ciudad: ")
                        .append(s.getCiudad())
                        .append(" - Nombre: ")
                        .append(s.getNombre())
                        .append(" - Dirección: ")
                        .append(s.getDireccion())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "Ciudad", "Nombre", "Dirección");
        }
    }

    /**
     * Consulta JPQL con LEFT JOIN que cuenta cuántos empleados pertenecen a cada sucursal.
     */
    public void SCConEmpleados() {
        vista.tbl_JPQLSC.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Object[]> registros = em.createQuery(
                    "SELECT COALESCE(sc.nombre, 'Sin sucursal'), COUNT(e) " +
                            "FROM Empleado e LEFT JOIN e.sucursal sc " +
                            "GROUP BY sc.id, sc.nombre " +
                            "ORDER BY COUNT(e) DESC, COALESCE(sc.nombre, '') ASC",
                    Object[].class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Object[] fila : registros) {
                resultado.append(" - Sucursal: ")
                        .append(fila[0])
                        .append(" - Empleados: ")
                        .append(fila[1])
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "Sucursal", "Empleados");
        }
    }
}