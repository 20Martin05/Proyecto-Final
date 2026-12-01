package examen.controlador.organizacion;

import examen.modelo.organizacion.Empleado;
import examen.modelo.organizacion.Rol;
import examen.modelo.organizacion.Usuario;
import examen.util.ConexionJPA;
import examen.vista.VentanaEmpresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

/**
 * Controlador de usuarios: administra el CRUD de credenciales y su vinculación con roles y empleados.
 */
public class UsuarioControlador {
    private final VentanaEmpresa vista;

    /**
     * Recibe la vista principal para leer controles del formulario y actualizar tablas o combos.
     */
    public UsuarioControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    /**
     * Envía los resultados de las consultas JPQL a la tabla correspondiente de usuarios.
     */
    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLUS, texto, etiquetas);
    }

    /**
     * Define las columnas de la tabla principal de usuarios.
     */
    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Usuario", "Contraseña", "Email", "Rol ID", "Empleado ID", "Estado"}, 0);
    }

    /**
     * Recorre la lista de usuarios y agrega cada registro al modelo de tabla.
     */
    private void llenar(DefaultTableModel modelo, List<Usuario> usuarios) {
        for (Usuario usuario : usuarios) {
            agregarFila(modelo, usuario);
        }
    }

    /**
     * Inserta una fila con los datos del usuario y los IDs de su rol y empleado asociados.
     */
    private void agregarFila(DefaultTableModel modelo, Usuario usuario) {
        modelo.addRow(new Object[]{
                usuario.getId(),
                usuario.getUsername(),
                usuario.getPassword(),
                usuario.getEmail(),
                usuario.getRol() == null ? null : usuario.getRol().getId(),
                usuario.getEmpleado() == null ? null : usuario.getEmpleado().getId(),
                usuario.getEstado()
        });
    }

    /**
     * Actualiza los combos de rol y empleado, y carga todos los usuarios en la tabla principal.
     */
    public void USlistar() {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_USTabla.setRowSorter(null);
        vista.tbl_USTabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            cargarCombos(em);
            llenar(modelo, em.createQuery("FROM Usuario u ORDER BY u.id ASC", Usuario.class).getResultList());
        }
        vista.tbl_USTabla.setModel(modelo);
    }

    public void USbuscarYMostrar(String texto) {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_USTabla.setRowSorter(null);
        vista.tbl_USTabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Usuario> usuarios = em.createQuery(
                            "SELECT u FROM Usuario u LEFT JOIN u.rol r LEFT JOIN u.empleado e " +
                                    "WHERE LOWER(COALESCE(u.username, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(u.email, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(r.nombre, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(e.nombre, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(e.apellido, '')) LIKE :filtro ORDER BY u.id ASC",
                            Usuario.class)
                    .setParameter("filtro", "%" + texto.toLowerCase() + "%")
                    .getResultList();
            llenar(modelo, usuarios);
        }
        vista.tbl_USTabla.setModel(modelo);
    }

    /**
     * Valida que usuario, contraseña, correo, rol y empleado estén completos.
     */
    private boolean camposInvalidos(String username, String password, String email, String rolId) {
        if (username.isBlank() || password.isBlank() || email.isBlank() || rolId.isBlank()) {
            JOptionPane.showMessageDialog(vista, "Usuario, contraseña, correo y rol son obligatorios.");
            return true;
        }
        return false;
    }

    /**
     * Carga las listas de roles y empleados disponibles en sus respectivos JComboBox.
     */
    private void cargarCombos(EntityManager em) {
        vista.cmb_USRol.removeAllItems();
        for (Rol r : em.createQuery("FROM Rol r ORDER BY r.id ASC", Rol.class).getResultList()) {
            vista.cmb_USRol.addItem(r);
        }
        if (vista.cmb_USRol.getItemCount() > 0) {
            vista.cmb_USRol.setSelectedIndex(0);
        }

        vista.cmb_USEmpleado.removeAllItems();
        for (Empleado e : em.createQuery("FROM Empleado e ORDER BY e.id ASC", Empleado.class).getResultList()) {
            vista.cmb_USEmpleado.addItem(e);
        }
        if (vista.cmb_USEmpleado.getItemCount() > 0) {
            vista.cmb_USEmpleado.setSelectedIndex(0);
        }
    }

    /**
     * Extrae el ID como String del rol o empleado seleccionado en un combo.
     */
    private String valorCombo(JComboBox<?> combo) {
        Object valor = combo.getSelectedItem();
        if (valor == null) return "";
        if (valor instanceof Rol rol) return String.valueOf(rol.getId());
        if (valor instanceof Empleado empleado) return String.valueOf(empleado.getId());
        return valor.toString().trim();
    }

    /**
     * Valida campos, verifica existencia de rol y empleado, normaliza credenciales a minúsculas y guarda el usuario.
     */
    public void USguardar() {
        String username = vista.txt_USUsername.getText().trim();
        String password = vista.txt_USPassword.getText().trim();
        String email = vista.txt_USEmail.getText().trim();
        String rolIdStr = valorCombo(vista.cmb_USRol);
        String empIdStr = valorCombo(vista.cmb_USEmpleado);
        if (camposInvalidos(username, password, email, rolIdStr)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            int rolId = Integer.parseInt(rolIdStr);
            Integer empId = empIdStr.isBlank() ? null : Integer.valueOf(empIdStr);

            Rol rol = em.find(Rol.class, rolId);
            if (rol == null) {
                throw new IllegalStateException("El rol con ID " + rolId + " no existe.");
            }
            Empleado emp = empId == null ? null : em.find(Empleado.class, empId);
            if (empId != null && emp == null) {
                throw new IllegalStateException("El empleado con ID " + empId + " no existe.");
            }

            Usuario nuevo = new Usuario();
            nuevo.setUsername(username.toLowerCase());
            nuevo.setPassword(password);
            nuevo.setEmail(email.toLowerCase());
            nuevo.setRol(rol);
            nuevo.setEmpleado(emp);
            nuevo.setEstado(true);

            tx.begin();
            em.persist(nuevo);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Usuario guardado con éxito");
            USlistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo guardar el usuario: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Actualiza credenciales, rol y empleado del usuario seleccionado y refresca la tabla.
     */
    public void USactualizar() {
        int id = idSeleccionado();
        if (id == -1) return;

        String username = vista.txt_USUsername.getText().trim();
        String password = vista.txt_USPassword.getText().trim();
        String email = vista.txt_USEmail.getText().trim();
        String rolIdStr = valorCombo(vista.cmb_USRol);
        String empIdStr = valorCombo(vista.cmb_USEmpleado);
        if (camposInvalidos(username, password, email, rolIdStr)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            int rolId = Integer.parseInt(rolIdStr);
            Integer empId = empIdStr.isBlank() ? null : Integer.valueOf(empIdStr);

            tx.begin();
            Usuario usuario = em.find(Usuario.class, id);
            if (usuario == null) throw new IllegalStateException("El usuario ya no existe");

            Rol rol = em.find(Rol.class, rolId);
            if (rol == null) {
                throw new IllegalStateException("El rol con ID " + rolId + " no existe.");
            }
            Empleado emp = empId == null ? null : em.find(Empleado.class, empId);
            if (empId != null && emp == null) {
                throw new IllegalStateException("El empleado con ID " + empId + " no existe.");
            }

            usuario.setUsername(username.toLowerCase());
            usuario.setPassword(password);
            usuario.setEmail(email.toLowerCase());
            usuario.setRol(rol);
            usuario.setEmpleado(emp);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Usuario actualizado con éxito");
            USlistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo actualizar el usuario: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Solicita confirmación y elimina de la base de datos el usuario seleccionado.
     */
    public void USeliminar() {
        int id = idSeleccionado();
        if (id == -1) return;

        if (JOptionPane.showConfirmDialog(vista, "¿Estás seguro de eliminar este usuario?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Usuario usuario = em.find(Usuario.class, id);
            if (usuario != null) em.remove(usuario);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Usuario eliminado con éxito");
            USlistar();
        } catch (RuntimeException ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo eliminar el usuario: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Vacía las cajas de texto y reinicia la selección de rol y empleado.
     */
    public void USlimpiar() {
        vista.txt_USUsername.setText("");
        vista.txt_USPassword.setText("");
        vista.txt_USEmail.setText("");
        vista.cmb_USRol.setSelectedIndex(-1);
        vista.cmb_USEmpleado.setSelectedIndex(-1);
    }

    /**
     * Obtiene el ID del usuario seleccionado mapeando la fila visible al modelo de la tabla.
     */
    private int idSeleccionado() {
        int filaVista = vista.tbl_USTabla.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona un usuario de la tabla primero");
            return -1;
        }
        return ((Number) vista.tbl_USTabla.getValueAt(vista.tbl_USTabla.convertRowIndexToModel(filaVista), 0)).intValue();
    }

    /**
     * Consulta JPQL que lista todos los usuarios con su username y correo ordenados por ID.
     */
    public void USTodos() {
        vista.tbl_JPQLUS.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Usuario> registros = em.createQuery(
                    "SELECT u FROM Usuario u ORDER BY u.id ASC", Usuario.class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Usuario u : registros) {
                resultado.append(" - ID: ")
                        .append(u.getId())
                        .append(" - Usuario: ")
                        .append(u.getUsername())
                        .append(" - Correo: ")
                        .append(u.getEmail())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID", "Usuario", "Correo");
        }
    }

    /**
     * Consulta JPQL que filtra los usuarios activos (`estado = true`) ordenados por ID.
     */
    public void USActivos() {
        vista.tbl_JPQLUS.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Usuario> registros = em.createQuery(
                    "SELECT u FROM Usuario u WHERE u.estado = true ORDER BY u.id ASC", Usuario.class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Usuario u : registros) {
                resultado.append(" - ID: ")
                        .append(u.getId())
                        .append(" - Usuario: ")
                        .append(u.getUsername())
                        .append(" - Correo: ")
                        .append(u.getEmail())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID", "Usuario", "Correo");
        }
    }

    /**
     * Consulta JPQL con LEFT JOIN que ordena los usuarios según el nombre de su rol y username.
     */
    public void USPorRol() {
        vista.tbl_JPQLUS.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Usuario> registros = em.createQuery(
                    "SELECT u FROM Usuario u LEFT JOIN u.rol rl " +
                            "ORDER BY COALESCE(rl.nombre, '') ASC, COALESCE(u.username, '') ASC, u.id ASC",
                    Usuario.class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Usuario u : registros) {
                resultado.append(" - Usuario: ")
                        .append(u.getUsername())
                        .append(" - Rol: ")
                        .append(u.getRol() != null ? u.getRol().getNombre() : "Sin rol")
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "Usuario", "Rol");
        }
    }

    /**
     * Consulta JPQL que muestra los usuarios que tienen un empleado vinculado (`empleado IS NOT NULL`).
     */
    public void USConEmpleado() {
        vista.tbl_JPQLUS.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Usuario> registros = em.createQuery(
                    "SELECT u FROM Usuario u WHERE u.empleado IS NOT NULL ORDER BY u.id ASC", Usuario.class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Usuario u : registros) {
                resultado.append(" - Usuario: ")
                        .append(u.getUsername())
                        .append(" - Empleado: ")
                        .append(u.getEmpleado() != null ? u.getEmpleado().getNombre() : "N/A")
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "Usuario", "Empleado");
        }
    }
}
