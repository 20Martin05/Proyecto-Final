package examen.controlador.organizacion;

import examen.modelo.organizacion.Rol;
import examen.util.ConexionJPA;
import examen.util.Texto;
import examen.vista.VentanaEmpresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

/**
 * Controlador de roles: gestiona el CRUD de roles, niveles de acceso, permisos y consultas JPQL.
 */
public class RolControlador {
    private final VentanaEmpresa vista;

    /**
     * Recibe la vista principal para leer campos del formulario y actualizar tablas de roles.
     */
    public RolControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    /**
     * Convierte el nivel de acceso a mayúsculas o asigna "MEDIO" si está vacío.
     */
    private String normalizarNivel(String nivel) {
        if (nivel == null || nivel.isBlank()) return "MEDIO";
        return nivel.trim().toUpperCase();
    }

    /**
     * Convierte los permisos a mayúsculas o asigna valores por defecto si no se ingresaron.
     */
    private String normalizarPermisos(String permisos) {
        if (permisos == null || permisos.isBlank()) return "CLIENTES;PRODUCTOS";
        return permisos.trim().toUpperCase();
    }

    /**
     * Interpreta textos como "activo", "si", "1" o "true" para convertirlos a booleano.
     */
    private Boolean parsearEstado(String textoEstado, Boolean porDefecto) {
        if (textoEstado == null || textoEstado.isBlank()) return porDefecto;
        String valor = textoEstado.trim().toLowerCase();
        if (valor.equals("true") || valor.equals("activo") || valor.equals("1") || valor.equals("si") || valor.equals("sí")) {
            return true;
        }
        if (valor.equals("false") || valor.equals("inactivo") || valor.equals("0") || valor.equals("no")) {
            return false;
        }
        return Boolean.parseBoolean(valor);
    }

    /**
     * Envía los resultados de las consultas JPQL a la tabla correspondiente de roles.
     */
    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLRL, texto, etiquetas);
    }

    /**
     * Define las columnas de la tabla principal de roles.
     */
    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Nombre", "Descripción", "Nivel Acceso", "Permisos", "Estado"}, 0);
    }

    /**
     * Recorre la lista de roles y agrega cada registro al modelo de tabla.
     */
    private void llenar(DefaultTableModel modelo, List<Rol> roles) {
        for (Rol rol : roles) {
            agregarFila(modelo, rol);
        }
    }

    /**
     * Inserta una fila con los atributos de un Rol en el modelo de la tabla.
     */
    private void agregarFila(DefaultTableModel modelo, Rol rol) {
        modelo.addRow(new Object[]{
                rol.getId(),
                rol.getNombre(),
                rol.getDescripcion(),
                rol.getNivelAcceso(),
                rol.getPermisos(),
                rol.getEstado()
        });
    }

    /**
     * Consulta todos los roles ordenados por ID y actualiza la tabla de la vista.
     */
    public void RLlistar() {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_RLTabla.setRowSorter(null);
        vista.tbl_RLTabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            llenar(modelo, em.createQuery("FROM Rol r ORDER BY r.id ASC", Rol.class).getResultList());
        }
        vista.tbl_RLTabla.setModel(modelo);
    }

    public void RLbuscarYMostrar(String texto) {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_RLTabla.setRowSorter(null);
        vista.tbl_RLTabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Rol> roles = em.createQuery(
                            "SELECT r FROM Rol r WHERE LOWER(COALESCE(r.nombre, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(r.descripcion, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(r.nivelAcceso, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(r.permisos, '')) LIKE :filtro ORDER BY r.id ASC",
                            Rol.class)
                    .setParameter("filtro", "%" + texto.toLowerCase() + "%")
                    .getResultList();
            llenar(modelo, roles);
        }
        vista.tbl_RLTabla.setModel(modelo);
    }

    /**
     * Valida que nombre y descripción del rol no estén vacíos.
     */
    private boolean camposInvalidos(String nombre, String descripcion) {
        if (nombre.isBlank() || descripcion.isBlank()) {
            JOptionPane.showMessageDialog(vista, "Nombre y Descripción son obligatorios.");
            return true;
        }
        return false;
    }

    /**
     * Normaliza nivel, permisos y estado, y guarda un nuevo rol en la base de datos.
     */
    public void RLguardar() {
        String nombre = vista.txt_RLNombre.getText().trim();
        String descripcion = vista.txt_RLDescripcion.getText().trim();
        String nivelAcceso = normalizarNivel(vista.txt_RLNivelAcceso.getText());
        String permisos = normalizarPermisos(vista.txt_RLPermisos.getText());
        Boolean estado = parsearEstado(vista.txt_RLEstado.getText(), true);
        if (camposInvalidos(nombre, descripcion)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            Rol nuevo = new Rol();
            nuevo.setNombre(Texto.capitalizar(nombre));
            nuevo.setDescripcion(Texto.capitalizar(descripcion));
            nuevo.setNivelAcceso(nivelAcceso);
            nuevo.setPermisos(permisos);
            nuevo.setEstado(estado);

            tx.begin();
            em.persist(nuevo);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Rol guardado con éxito");
            RLlistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo guardar el rol: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Actualiza los campos del rol seleccionado conservando valores opcionales si se dejan en blanco.
     */
    public void RLactualizar() {
        int id = idSeleccionado();
        if (id == -1) return;

        String nombre = vista.txt_RLNombre.getText().trim();
        String descripcion = vista.txt_RLDescripcion.getText().trim();
        String nivelAcceso = vista.txt_RLNivelAcceso.getText().trim();
        String permisos = vista.txt_RLPermisos.getText().trim();
        String textoEstado = vista.txt_RLEstado.getText().trim();
        if (camposInvalidos(nombre, descripcion)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Rol rol = em.find(Rol.class, id);
            if (rol == null) throw new IllegalStateException("El rol ya no existe");

            rol.setNombre(Texto.capitalizar(nombre));
            rol.setDescripcion(Texto.capitalizar(descripcion));
            if (!nivelAcceso.isBlank()) {
                rol.setNivelAcceso(nivelAcceso.toUpperCase());
            }
            if (!permisos.isBlank()) {
                rol.setPermisos(permisos.toUpperCase());
            }
            if (!textoEstado.isBlank()) {
                rol.setEstado(parsearEstado(textoEstado, rol.getEstado()));
            }
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Rol actualizado con éxito");
            RLlistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo actualizar el rol: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Pide confirmación y elimina de la base de datos el rol seleccionado.
     */
    public void RLEliminar() {
        int id = idSeleccionado();
        if (id == -1) return;

        if (JOptionPane.showConfirmDialog(vista, "¿Estás seguro de eliminar este rol?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Rol rol = em.find(Rol.class, id);
            if (rol != null) em.remove(rol);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Rol eliminado con éxito");
            RLlistar();
        } catch (RuntimeException ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo eliminar el rol: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Limpia todas las cajas de texto del formulario de roles.
     */
    public void RLlimpiar() {
        vista.txt_RLNombre.setText("");
        vista.txt_RLDescripcion.setText("");
        vista.txt_RLNivelAcceso.setText("");
        vista.txt_RLPermisos.setText("");
        vista.txt_RLEstado.setText("");
    }

    /**
     * Recupera el ID del rol seleccionado convirtiendo la fila de vista al modelo de tabla.
     */
    private int idSeleccionado() {
        int filaVista = vista.tbl_RLTabla.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona un rol de la tabla primero");
            return -1;
        }
        return ((Number) vista.tbl_RLTabla.getValueAt(vista.tbl_RLTabla.convertRowIndexToModel(filaVista), 0)).intValue();
    }

    /**
     * Consulta JPQL que muestra todos los roles con su nivel de acceso y permisos.
     */
    public void RLTodos() {
        vista.tbl_JPQLRL.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Rol> registros = em.createQuery(
                    "SELECT r FROM Rol r ORDER BY r.id ASC", Rol.class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Rol r : registros) {
                resultado.append(" - ID: ")
                        .append(r.getId())
                        .append(" - Nombre: ")
                        .append(r.getNombre())
                        .append(" - Descripción: ")
                        .append(r.getDescripcion())
                        .append(" - Nivel: ")
                        .append(r.getNivelAcceso())
                        .append(" - Permisos: ")
                        .append(r.getPermisos())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID", "Nombre", "Descripción", "Nivel", "Permisos");
        }
    }

    /**
     * Consulta JPQL que lista únicamente los roles activos (`estado = true`).
     */
    public void RLActivos() {
        vista.tbl_JPQLRL.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Rol> registros = em.createQuery(
                    "SELECT r FROM Rol r WHERE r.estado = true ORDER BY r.id ASC", Rol.class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Rol r : registros) {
                resultado.append(" - ID: ")
                        .append(r.getId())
                        .append(" - Nombre: ")
                        .append(r.getNombre())
                        .append(" - Descripción: ")
                        .append(r.getDescripcion())
                        .append(" - Nivel: ")
                        .append(r.getNivelAcceso())
                        .append(" - Permisos: ")
                        .append(r.getPermisos())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID", "Nombre", "Descripción", "Nivel", "Permisos");
        }
    }

    /**
     * Consulta JPQL con LEFT JOIN que cuenta cuántos usuarios están asignados a cada rol.
     */
    public void RLConUsuarios() {
        vista.tbl_JPQLRL.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Object[]> registros = em.createQuery(
                    "SELECT COALESCE(rl.nombre, 'Sin rol'), COUNT(u) " +
                            "FROM Usuario u LEFT JOIN u.rol rl " +
                            "GROUP BY rl.id, rl.nombre " +
                            "ORDER BY COUNT(u) DESC, COALESCE(rl.nombre, '') ASC",
                    Object[].class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Object[] fila : registros) {
                resultado.append(" - Rol: ")
                        .append(fila[0])
                        .append(" - Usuarios: ")
                        .append(fila[1])
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "Rol", "Usuarios");
        }
    }

    /**
     * Consulta JPQL que filtra roles relacionados con administración buscando "admin" en nombre, descripción o nivel.
     */
    public void RLAdministrativos() {
        vista.tbl_JPQLRL.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Rol> registros = em.createQuery(
                            "SELECT r FROM Rol r " +
                                    "WHERE LOWER(COALESCE(r.nombre, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(r.descripcion, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(r.nivelAcceso, '')) LIKE :filtro " +
                                    "ORDER BY r.id ASC",
                            Rol.class
                    ).setParameter("filtro", "%admin%")
                    .getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Rol r : registros) {
                resultado.append(" - ID: ")
                        .append(r.getId())
                        .append(" - Nombre: ")
                        .append(r.getNombre())
                        .append(" - Descripción: ")
                        .append(r.getDescripcion())
                        .append(" - Nivel: ")
                        .append(r.getNivelAcceso())
                        .append(" - Permisos: ")
                        .append(r.getPermisos())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID", "Nombre", "Descripción", "Nivel", "Permisos");
        }
    }
}