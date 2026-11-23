package Examen.controlador.organizacion;

import Examen.modelo.organizacion.Empleado;
import Examen.util.ConexionJPA;
import Examen.vista.VentanaEmpresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.math.BigDecimal;
import java.util.List;

/**
 * Gestiona empleados, cargos y salarios.
 */
public class EmpleadoControlador {
    private final VentanaEmpresa vista;

    public EmpleadoControlador(VentanaEmpresa vista) {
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
        vista.mostrarResultado(vista.tbl_JPQLEM, texto, etiquetas);
    }

    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Nombre", "Apellido", "Cédula", "Cargo", "Salario", "Sucursal ID", "Estado"}, 0);
    }

    private void llenar(DefaultTableModel modelo, List<Empleado> empleados) {
        for (Empleado empleado : empleados) {
            agregarFila(modelo, empleado);
        }
    }

    private void agregarFila(DefaultTableModel modelo, Empleado empleado) {
        modelo.addRow(new Object[]{
                empleado.getId(),
                empleado.getNombre(),
                empleado.getApellido(),
                empleado.getCedula(),
                empleado.getCargo(),
                empleado.getSalario(),
                empleado.getSucursal() == null ? null : empleado.getSucursal().getId(),
                empleado.getEstado()
        });
    }

    public void EMlistar() {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_EMTabla.setRowSorter(null);
        vista.tbl_EMTabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            llenar(modelo, em.createQuery("FROM Empleado e ORDER BY e.id ASC", Empleado.class).getResultList());
        }
        vista.tbl_EMTabla.setModel(modelo);
    }

    private boolean camposValidos(String nombre, String apellido, String cedula, String cargo, String salario) {
        if (nombre.isBlank() || apellido.isBlank() || cedula.isBlank() || cargo.isBlank() || salario.isBlank()) {
            JOptionPane.showMessageDialog(vista, "Nombre, Apellido, Cédula, Cargo y Salario son obligatorios.");
            return false;
        }
        return true;
    }

    public void EMguardar() {
        String nombre = vista.txt_EMNombre.getText().trim();
        String apellido = vista.txt_EMApellido.getText().trim();
        String cedula = vista.txt_EMCedula.getText().trim();
        String cargo = vista.txt_EMCargo.getText().trim();
        String salarioStr = vista.txt_EMSalario.getText().trim();
        if (!camposValidos(nombre, apellido, cedula, cargo, salarioStr)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            BigDecimal salario = new BigDecimal(salarioStr);

            Empleado nuevo = new Empleado();
            nuevo.setNombre(capitalizar(nombre));
            nuevo.setApellido(capitalizar(apellido));
            nuevo.setCedula(cedula);
            nuevo.setCargo(capitalizar(cargo));
            nuevo.setSalario(salario);
            nuevo.setEstado(true);

            tx.begin();
            em.persist(nuevo);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Empleado guardado con éxito");
            EMlistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo guardar el empleado: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void EMactualizar() {
        int id = idSeleccionado();
        if (id == -1) return;

        String nombre = vista.txt_EMNombre.getText().trim();
        String apellido = vista.txt_EMApellido.getText().trim();
        String cedula = vista.txt_EMCedula.getText().trim();
        String cargo = vista.txt_EMCargo.getText().trim();
        String salarioStr = vista.txt_EMSalario.getText().trim();
        if (!camposValidos(nombre, apellido, cedula, cargo, salarioStr)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            BigDecimal salario = new BigDecimal(salarioStr);

            tx.begin();
            Empleado emp = em.find(Empleado.class, id);
            if (emp == null) throw new IllegalStateException("El empleado ya no existe");

            emp.setNombre(capitalizar(nombre));
            emp.setApellido(capitalizar(apellido));
            emp.setCedula(cedula);
            emp.setCargo(capitalizar(cargo));
            emp.setSalario(salario);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Empleado actualizado con éxito");
            EMlistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo actualizar el empleado: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void EMeliminar() {
        int id = idSeleccionado();
        if (id == -1) return;

        if (JOptionPane.showConfirmDialog(vista, "¿Estás seguro de eliminar este empleado?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Empleado emp = em.find(Empleado.class, id);
            if (emp != null) em.remove(emp);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Empleado eliminado con éxito");
            EMlistar();
        } catch (RuntimeException ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo eliminar el empleado: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    public void EMlimpiar() {
        vista.txt_EMNombre.setText("");
        vista.txt_EMApellido.setText("");
        vista.txt_EMCedula.setText("");
        vista.txt_EMCargo.setText("");
        vista.txt_EMSalario.setText("");
    }

    private int idSeleccionado() {
        int filaVista = vista.tbl_EMTabla.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona un empleado de la tabla primero");
            return -1;
        }
        return ((Number) vista.tbl_EMTabla.getValueAt(vista.tbl_EMTabla.convertRowIndexToModel(filaVista), 0)).intValue();
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void EMTodos() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Empleado> registros = em.createQuery("SELECT e FROM Empleado e ORDER BY e.id ASC", Empleado.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Empleado registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "Empleado");
        }
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void EMActivos() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Empleado> registros = em.createQuery("SELECT e FROM Empleado e ORDER BY e.id ASC", Empleado.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Empleado registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "Empleado");
        }
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void EMPorCargo() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Empleado> registros = em.createQuery("SELECT e FROM Empleado e ORDER BY e.id ASC", Empleado.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Empleado registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "Empleado");
        }
    }

    /**
     * Ejecuta una consulta JPQL y prepara el resultado para la exposición.
     */
    public void EMMayorSalario() {
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Empleado> registros = em.createQuery("SELECT e FROM Empleado e ORDER BY e.id ASC", Empleado.class).getResultList();
            StringBuilder resultado = new StringBuilder();
            for (Empleado registro : registros) resultado.append(" - ").append(registro).append("\\n");
            mostrarResultado(resultado.toString(), "Empleado");
        }
    }
}
