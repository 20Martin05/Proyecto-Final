package examen.controlador.ventas;

import examen.modelo.ventas.MetodoDeEnvio;
import examen.util.ConexionJPA;
import examen.util.Texto;
import examen.vista.VentanaEmpresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

/**
 * Controlador de métodos de envío: gestiona el CRUD de métodos de envío y sus consultas JPQL.
 */
public class MetodoDeEnvioControlador {
    private final VentanaEmpresa vista;

    /**
     * Recibe la vista principal para leer campos y actualizar tablas de métodos de envío.
     */
    public MetodoDeEnvioControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    /**
     * Envía los resultados de las consultas JPQL a la tabla correspondiente de métodos de envío.
     */
    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLME, texto, etiquetas);
    }

    /**
     * Define las columnas de la tabla principal de métodos de envío.
     */
    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Nombre", "Descripción", "Tiempo Entrega", "Estado"}, 0);
    }

    /**
     * Recorre la lista de métodos de envío y agrega cada registro al modelo de tabla.
     */
    private void llenar(DefaultTableModel modelo, List<MetodoDeEnvio> metodos) {
        for (MetodoDeEnvio metodo : metodos) {
            agregarFila(modelo, metodo);
        }
    }

    /**
     * Inserta una fila con los atributos de un MetodoDeEnvio en la tabla.
     */
    private void agregarFila(DefaultTableModel modelo, MetodoDeEnvio metodo) {
        modelo.addRow(new Object[]{
                metodo.getId(),
                metodo.getNombre(),
                metodo.getDescripcion(),
                metodo.getTiempoEntrega(),
                metodo.getEstado()
        });
    }

    /**
     * Consulta todos los métodos de envío ordenados por ID y actualiza la tabla principal.
     */
    public void MElistar() {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_METabla.setRowSorter(null);
        vista.tbl_METabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            llenar(modelo, em.createQuery("FROM MetodoDeEnvio m ORDER BY m.id ASC", MetodoDeEnvio.class).getResultList());
        }
        vista.tbl_METabla.setModel(modelo);
    }

    public void MEbuscarYMostrar(String texto) {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_METabla.setRowSorter(null);
        vista.tbl_METabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<MetodoDeEnvio> metodos = em.createQuery(
                            "SELECT m FROM MetodoDeEnvio m WHERE LOWER(COALESCE(m.nombre, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(m.descripcion, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(m.tiempoEntrega, '')) LIKE :filtro ORDER BY m.id ASC",
                            MetodoDeEnvio.class)
                    .setParameter("filtro", "%" + texto.toLowerCase() + "%")
                    .getResultList();
            llenar(modelo, metodos);
        }
        vista.tbl_METabla.setModel(modelo);
    }

    /**
     * Verifica que nombre y descripción del método de envío no estén vacíos.
     */
    private boolean camposInvalidos(String nombre, String descripcion) {
        if (nombre.isBlank() || descripcion.isBlank()) {
            JOptionPane.showMessageDialog(vista, "Nombre y Descripción son obligatorios.");
            return true;
        }
        return false;
    }

    /**
     * Crea y guarda un nuevo método de envío activo dentro de una transacción JPA.
     */
    public void MEguardar() {
        String nombre = vista.txt_MENombre.getText().trim();
        String descripcion = vista.txt_MEDescripcion.getText().trim();
        if (camposInvalidos(nombre, descripcion)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            MetodoDeEnvio nuevo = new MetodoDeEnvio();
            nuevo.setNombre(Texto.capitalizar(nombre));
            nuevo.setDescripcion(Texto.capitalizar(descripcion));
            nuevo.setEstado(true);

            tx.begin();
            em.persist(nuevo);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Método de envío guardado con éxito");
            MElistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo guardar el método de envío: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Actualiza el método de envío seleccionado con los datos del formulario y refresca la tabla.
     */
    public void MEactualizar() {
        int id = idSeleccionado();
        if (id == -1) return;

        String nombre = vista.txt_MENombre.getText().trim();
        String descripcion = vista.txt_MEDescripcion.getText().trim();
        if (camposInvalidos(nombre, descripcion)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            MetodoDeEnvio metodo = em.find(MetodoDeEnvio.class, id);
            if (metodo == null) throw new IllegalStateException("El método de envío ya no existe");

            metodo.setNombre(Texto.capitalizar(nombre));
            metodo.setDescripcion(Texto.capitalizar(descripcion));
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Método de envío actualizado con éxito");
            MElistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo actualizar el método de envío: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Solicita confirmación y elimina de la base de datos el método de envío seleccionado.
     */
    public void MEeliminar() {
        int id = idSeleccionado();
        if (id == -1) return;

        if (JOptionPane.showConfirmDialog(vista, "¿Estás seguro de eliminar este método de envío?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            MetodoDeEnvio metodo = em.find(MetodoDeEnvio.class, id);
            if (metodo != null) em.remove(metodo);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Método de envío eliminado con éxito");
            MElistar();
        } catch (RuntimeException ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo eliminar el método de envío: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Limpia las cajas de texto del formulario de métodos de envío.
     */
    public void MElimpiar() {
        vista.txt_MENombre.setText("");
        vista.txt_MEDescripcion.setText("");
        vista.txt_METiempoEntrega.setText("");
        vista.txt_MEEstado.setText("");
    }

    /**
     * Obtiene el ID del método de envío seleccionado mapeando la fila visible al modelo.
     */
    private int idSeleccionado() {
        int filaVista = vista.tbl_METabla.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona un método de envío de la tabla primero");
            return -1;
        }
        return ((Number) vista.tbl_METabla.getValueAt(vista.tbl_METabla.convertRowIndexToModel(filaVista), 0)).intValue();
    }

    /**
     * Consulta JPQL que lista todos los métodos de envío ordenados por ID.
     */
    public void METodos() {
        vista.tbl_JPQLME.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<MetodoDeEnvio> registros = em.createQuery(
                    "SELECT m FROM MetodoDeEnvio m ORDER BY m.id ASC", MetodoDeEnvio.class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (MetodoDeEnvio m : registros) {
                resultado.append(" - ID: ")
                        .append(m.getId())
                        .append(" - Nombre: ")
                        .append(m.getNombre())
                        .append(" - Descripción: ")
                        .append(m.getDescripcion())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID", "Nombre", "Descripción");
        }
    }

    /**
     * Consulta JPQL que filtra los métodos de envío activos (`estado = true`) ordenados por ID.
     */
    public void MEActivos() {
        vista.tbl_JPQLME.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<MetodoDeEnvio> registros = em.createQuery(
                    "SELECT m FROM MetodoDeEnvio m WHERE m.estado = true ORDER BY m.id ASC", MetodoDeEnvio.class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (MetodoDeEnvio m : registros) {
                resultado.append(" - ID: ")
                        .append(m.getId())
                        .append(" - Nombre: ")
                        .append(m.getNombre())
                        .append(" - Descripción: ")
                        .append(m.getDescripcion())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID", "Nombre", "Descripción");
        }
    }

    /**
     * Consulta JPQL que busca métodos de envío cuyo nombre o descripción contenga "grat".
     */
    public void MEGratuitos() {
        vista.tbl_JPQLME.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<MetodoDeEnvio> registros = em.createQuery(
                            "SELECT m FROM MetodoDeEnvio m WHERE LOWER(m.nombre) LIKE :grat OR LOWER(m.descripcion) LIKE :grat OR LOWER(m.nombre) LIKE :retiro OR LOWER(m.descripcion) LIKE :sinCosto ORDER BY m.id ASC",
                            MetodoDeEnvio.class
                    ).setParameter("grat", "%grat%")
                    .setParameter("retiro", "%retiro%")
                    .setParameter("sinCosto", "%sin costo%")
                    .getResultList();

            if (registros.isEmpty()) {
                mostrarResultado(" - No se encontraron métodos de envío gratuitos.\n", "ID", "Nombre", "Descripción");
                return;
            }

            StringBuilder resultado = new StringBuilder();
            for (MetodoDeEnvio m : registros) {
                resultado.append(" - ID: ")
                        .append(m.getId())
                        .append(" - Nombre: ")
                        .append(m.getNombre())
                        .append(" - Descripción: ")
                        .append(m.getDescripcion())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID", "Nombre", "Descripción");
        }
    }

    /**
     * Consulta JPQL que lista los métodos de envío ordenados alfabéticamente por nombre e ID.
     */
    public void MEMenorCosto() {
        vista.tbl_JPQLME.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<MetodoDeEnvio> maxList = em.createQuery(
                    "SELECT m FROM MetodoDeEnvio m ORDER BY COALESCE(m.tiempoEntrega, m.nombre) DESC, m.id ASC", MetodoDeEnvio.class
            ).setMaxResults(1).getResultList();
            List<MetodoDeEnvio> minList = em.createQuery(
                    "SELECT m FROM MetodoDeEnvio m ORDER BY COALESCE(m.tiempoEntrega, m.nombre) ASC, m.id ASC", MetodoDeEnvio.class
            ).setMaxResults(1).getResultList();

            StringBuilder resultado = new StringBuilder();
            if (!maxList.isEmpty()) {
                MetodoDeEnvio max = maxList.getFirst();
                resultado.append(" - Mayor: ").append(max.getNombre())
                        .append(" - Tiempo: ").append(max.getTiempoEntrega() != null ? max.getTiempoEntrega() : max.getDescripcion()).append("\n");
            }
            if (!minList.isEmpty()) {
                MetodoDeEnvio min = minList.getFirst();
                resultado.append(" - Mínimo: ").append(min.getNombre())
                        .append(" - Tiempo: ").append(min.getTiempoEntrega() != null ? min.getTiempoEntrega() : min.getDescripcion()).append("\n");
            }
            mostrarResultado(resultado.toString(), "Mayor", "Mínimo", "Tiempo");
        }
    }
}