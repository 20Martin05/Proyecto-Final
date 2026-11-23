package Examen.controlador.organizacion;

import Examen.modelo.organizacion.Empleado;
import Examen.modelo.organizacion.Rol;
import Examen.modelo.organizacion.Usuario;
import Examen.util.ConexionJPA;
import Examen.vista.VentanaEmpresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

/**
 * Gestiona usuarios, roles y empleados.
 */
public class UsuarioControlador {
    private final VentanaEmpresa vista;

    public UsuarioControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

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

    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLUS, texto, etiquetas);
    }

    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Usuario", "Email", "Rol ID", "Empleado ID", "Estado"}, 0);
    }

    private void llenar(DefaultTableModel modelo, List<Usuario> usuarios) {
        for (Usuario usuario : usuarios) {
            agregarFila(modelo, usuario);
        }
    }

    private void agregarFila(DefaultTableModel modelo, Usuario usuario) {
        modelo.addRow(new Object[]{
                usuario.getId(),
                usuario.getUsername(),
                usuario.getEmail(),
                usuario.getRol() == null ? null : usuario.getRol().getId(),
                usuario.getEmpleado() == null ? null : usuario.getEmpleado().getId(),
                usuario.getEstado()
        });
    }

    public void USlistar() {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_USTabla.setRowSorter(null);
        vista.tbl_USTabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            llenar(modelo, em.createQuery("FROM Usuario u ORDER BY u.id ASC", Usuario.class).getResultList());
        }
        vista.tbl_USTabla.setModel(modelo);
    }

    private boolean camposValidos(String username, String password, String email, String rolId, String empleadoId) {
        if (username.isBlank() || password.isBlank() || email.isBlank() || rolId.isBlank() || empleadoId.isBlank()) {
            JOptionPane.showMessageDialog(vista, "Usuario, Contraseña, Email, Rol y Empleado son obligatorios.");
            return false;
        }
        return true;
    }

    public void USguardar() {
        String username = vista.txt_USUsername.getText().trim();
        String password = vista.txt_USPassword.getText().trim();
        String email = vista.txt_USEmail.getText().trim();
        String rolIdStr = vista.txt_USRol.getText().trim();
        String empIdStr = vista.txt_USEmpleado.getText().trim();
        if (!camposValidos(username, password, email, rolIdStr, empIdStr)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            int rolId = Integer.parseInt(rolIdStr);
            int empId = Integer.parseInt(empIdStr);

            Rol rol = em.find(Rol.class, rolId);
            if (rol == null) {
                JOptionPane.showMessageDialog(vista, "El rol con ID " + rolId + " no existe.");
                return;
            }
            Empleado emp = em.find(Empleado.class, empId);
            if (emp == null) {
                JOptionPane.showMessageDialog(vista, "El empleado con ID " + empId + " no existe.");
                return;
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

    public void USactualizar() {
        int id = idSeleccionado();
        if (id == -1) return;

        String username = vista.txt_USUsername.getText().trim();
        String password = vista.txt_USPassword.getText().trim();
        String email = vista.txt_USEmail.getText().trim();
        String rolIdStr = vista.txt_USRol.getText().trim();
        String empIdStr = vista.txt_USEmpleado.getText().trim();
        if (!camposValidos(username, password, email, rolIdStr, empIdStr)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            int rolId = Integer.parseInt(rolIdStr);
            int empId = Integer.parseInt(empIdStr);

            tx.begin();
            Usuario usuario = em.find(Usuario.class, id);
            if (usuario == null) throw new IllegalStateException("El usuario ya no existe");

            Rol rol = em.find(Rol.class, rolId);
            if (rol == null) {
                JOptionPane.showMessageDialog(vista, "El rol con ID " + rolId + " no existe.");
                return;
            }
            Empleado emp = em.find(Empleado.class, empId);
            if (emp == null) {
                JOptionPane.showMessageDialog(vista, "El empleado con ID " + empId + " no existe.");
                return;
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

    public void USlimpiar() {
        vista.txt_USUsername.setText("");
        vista.txt_USPassword.setText("");
        vista.txt_USEmail.setText("");
        vista.txt_USRol.setText("");
        vista.txt_USEmpleado.setText("");
    }

    private int idSeleccionado() {
        int filaVista = vista.tbl_USTabla.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona un usuario de la tabla primero");
            return -1;
        }
        return ((Number) vista.tbl_USTabla.getValueAt(vista.tbl_USTabla.convertRowIndexToModel(filaVista), 0)).intValue();
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void USTodos() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Usuario> registros = em.createQuery("SELECT u FROM Usuario u ORDER BY u.id ASC", Usuario.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Usuario registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "Usuario");
        }
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void USActivos() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Usuario> registros = em.createQuery("SELECT u FROM Usuario u ORDER BY u.id ASC", Usuario.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Usuario registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "Usuario");
        }
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void USPorRol() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Usuario> registros = em.createQuery("SELECT u FROM Usuario u ORDER BY u.id ASC", Usuario.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Usuario registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "Usuario");
        }
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void USConEmpleado() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Usuario> registros = em.createQuery("SELECT u FROM Usuario u ORDER BY u.id ASC", Usuario.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Usuario registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "Usuario");
        }
    }
}
