package examen.controlador.organizacion;

import examen.modelo.organizacion.Empleado;
import examen.modelo.organizacion.Sucursal;
import examen.util.ConexionJPA;
import examen.util.Texto;
import examen.vista.VentanaEmpresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.math.BigDecimal;
import java.util.List;

/**
 * Controlador de empleados: administra el CRUD de empleados, cargos, salarios y consultas JPQL.
 */
public class EmpleadoControlador {
    private final VentanaEmpresa vista;

    /**
     * Guarda la referencia de la vista principal para leer campos y actualizar tablas o combos.
     */
    public EmpleadoControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    /**
     * Envía los resultados formateados de las consultas JPQL a la tabla de empleados en la vista.
     */
    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLEM, texto, etiquetas);
    }

    /**
     * Crea el modelo de tabla con las columnas principales de un empleado.
     */
    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Nombre", "Apellido", "Cédula", "Cargo", "Salario", "Sucursal ID", "Estado"}, 0);
    }

    /**
     * Recorre la lista de empleados y agrega cada registro al modelo de tabla.
     */
    private void llenar(DefaultTableModel modelo, List<Empleado> empleados) {
        for (Empleado empleado : empleados) {
            agregarFila(modelo, empleado);
        }
    }

    /**
     * Inserta una fila en la tabla con los atributos del empleado y el ID de su sucursal si existe.
     */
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

    /**
     * Actualiza el combo de sucursales y carga todos los empleados ordenados por ID en la tabla.
     */
    public void EMlistar() {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_EMTabla.setRowSorter(null);
        vista.tbl_EMTabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            cargarCombos(em);
            llenar(modelo, em.createQuery("FROM Empleado e ORDER BY e.id ASC", Empleado.class).getResultList());
        }
        vista.tbl_EMTabla.setModel(modelo);
    }

    public void EMbuscarYMostrar(String texto) {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_EMTabla.setRowSorter(null);
        vista.tbl_EMTabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Empleado> empleados = em.createQuery(
                            "SELECT e FROM Empleado e WHERE LOWER(COALESCE(e.nombre, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(e.apellido, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(e.cedula, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(e.cargo, '')) LIKE :filtro ORDER BY e.id ASC",
                            Empleado.class)
                    .setParameter("filtro", "%" + texto.toLowerCase() + "%")
                    .getResultList();
            llenar(modelo, empleados);
        }
        vista.tbl_EMTabla.setModel(modelo);
    }

    /**
     * Consulta las sucursales disponibles para llenar el JComboBox de asignación.
     */
    private void cargarCombos(EntityManager em) {
        vista.cmb_EMSucursal.removeAllItems();
        for (Sucursal s : em.createQuery("FROM Sucursal s ORDER BY s.id ASC", Sucursal.class).getResultList()) {
            vista.cmb_EMSucursal.addItem(s);
        }
        if (vista.cmb_EMSucursal.getItemCount() > 0) {
            vista.cmb_EMSucursal.setSelectedIndex(0);
        }
    }

    /**
     * Obtiene el ID como String de la sucursal seleccionada en el combo.
     */
    private String valorCombo(JComboBox<?> combo) {
        Object valor = combo.getSelectedItem();
        if (valor == null) return "";
        if (valor instanceof Sucursal sucursal) return String.valueOf(sucursal.getId());
        return valor.toString().trim();
    }

    /**
     * Verifica que ningún campo obligatorio del formulario de empleado esté vacío.
     */
    private boolean camposInvalidos(String nombre, String apellido, String cedula, String cargo, String salario) {
        if (nombre.isBlank() || apellido.isBlank() || cedula.isBlank() || cargo.isBlank() || salario.isBlank()) {
            JOptionPane.showMessageDialog(vista, "Nombre, apellido, cédula, cargo y salario son obligatorios.");
            return true;
        }
        try {
            if (new BigDecimal(salario).signum() < 0) {
                JOptionPane.showMessageDialog(vista, "El salario no puede ser negativo.");
                return true;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vista, "Ingresa un salario válido.");
            return true;
        }
        return false;
    }

    /**
     * Valida datos, convierte salario, verifica que exista la sucursal y guarda el nuevo empleado activo.
     */
    public void EMguardar() {
        String nombre = vista.txt_EMNombre.getText().trim();
        String apellido = vista.txt_EMApellido.getText().trim();
        String cedula = vista.txt_EMCedula.getText().trim();
        String cargo = vista.txt_EMCargo.getText().trim();
        String salarioStr = vista.txt_EMSalario.getText().trim();
        String sucursalIdStr = valorCombo(vista.cmb_EMSucursal);
        if (camposInvalidos(nombre, apellido, cedula, cargo, salarioStr)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            BigDecimal salario = new BigDecimal(salarioStr);
            Integer idSuc = sucursalIdStr.isBlank() ? null : Integer.valueOf(sucursalIdStr);
            Sucursal suc = idSuc == null ? null : em.find(Sucursal.class, idSuc);
            if (idSuc != null && suc == null) {
                throw new IllegalStateException("La sucursal con ID " + idSuc + " no existe.");
            }

            Empleado nuevo = new Empleado();
            nuevo.setNombre(Texto.capitalizar(nombre));
            nuevo.setApellido(Texto.capitalizar(apellido));
            nuevo.setCedula(cedula);
            nuevo.setCargo(Texto.capitalizar(cargo));
            nuevo.setSalario(salario);
            nuevo.setSucursal(suc);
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

    /**
     * Actualiza los datos del empleado seleccionado dentro de una transacción y refresca la tabla.
     */
    public void EMactualizar() {
        int id = idSeleccionado();
        if (id == -1) return;

        String nombre = vista.txt_EMNombre.getText().trim();
        String apellido = vista.txt_EMApellido.getText().trim();
        String cedula = vista.txt_EMCedula.getText().trim();
        String cargo = vista.txt_EMCargo.getText().trim();
        String salarioStr = vista.txt_EMSalario.getText().trim();
        String sucursalIdStr = valorCombo(vista.cmb_EMSucursal);
        if (camposInvalidos(nombre, apellido, cedula, cargo, salarioStr)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            BigDecimal salario = new BigDecimal(salarioStr);
            Integer idSuc = sucursalIdStr.isBlank() ? null : Integer.valueOf(sucursalIdStr);

            tx.begin();
            Empleado emp = em.find(Empleado.class, id);
            if (emp == null) throw new IllegalStateException("El empleado ya no existe");

            Sucursal suc = idSuc == null ? null : em.find(Sucursal.class, idSuc);
            if (idSuc != null && suc == null) {
                throw new IllegalStateException("La sucursal con ID " + idSuc + " no existe.");
            }

            emp.setNombre(Texto.capitalizar(nombre));
            emp.setApellido(Texto.capitalizar(apellido));
            emp.setCedula(cedula);
            emp.setCargo(Texto.capitalizar(cargo));
            emp.setSalario(salario);
            emp.setSucursal(suc);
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

    /**
     * Solicita confirmación y elimina de la base de datos el empleado seleccionado.
     */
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

    /**
     * Limpia las cajas de texto y deselecciona el combo de sucursal.
     */
    public void EMlimpiar() {
        vista.txt_EMNombre.setText("");
        vista.txt_EMApellido.setText("");
        vista.txt_EMCedula.setText("");
        vista.txt_EMCargo.setText("");
        vista.txt_EMSalario.setText("");
        vista.cmb_EMSucursal.setSelectedIndex(-1);
    }

    /**
     * Obtiene el ID del empleado seleccionado convirtiendo el índice de vista al modelo de la tabla.
     */
    private int idSeleccionado() {
        int filaVista = vista.tbl_EMTabla.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona un empleado de la tabla primero");
            return -1;
        }
        return ((Number) vista.tbl_EMTabla.getValueAt(vista.tbl_EMTabla.convertRowIndexToModel(filaVista), 0)).intValue();
    }

    /**
     * Consulta JPQL que lista todos los empleados ordenados por ID.
     */
    public void EMTodos() {
        vista.tbl_JPQLEM.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Empleado> registros = em.createQuery(
                    "SELECT e FROM Empleado e ORDER BY e.id ASC", Empleado.class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Empleado e : registros) {
                resultado.append(" - ID: ")
                        .append(e.getId())
                        .append(" - Nombre: ")
                        .append(e.getNombre())
                        .append(" - Apellido: ")
                        .append(e.getApellido())
                        .append(" - Cargo: ")
                        .append(e.getCargo())
                        .append(" - Salario: ")
                        .append(e.getSalario())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID", "Nombre", "Apellido", "Cargo", "Salario");
        }
    }

    /**
     * Consulta JPQL que filtra los empleados activos (`estado = true`) ordenados por ID.
     */
    public void EMActivos() {
        vista.tbl_JPQLEM.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Empleado> registros = em.createQuery(
                    "SELECT e FROM Empleado e WHERE e.estado = true ORDER BY e.id ASC", Empleado.class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Empleado e : registros) {
                resultado.append(" - ID: ")
                        .append(e.getId())
                        .append(" - Nombre: ")
                        .append(e.getNombre())
                        .append(" - Cargo: ")
                        .append(e.getCargo())
                        .append(" - Salario: ")
                        .append(e.getSalario())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID", "Nombre", "Cargo", "Salario");
        }
    }

    /**
     * Consulta JPQL que ordena los empleados alfabéticamente por cargo y nombre.
     */
    public void EMPorCargo() {
        vista.tbl_JPQLEM.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Empleado> registros = em.createQuery(
                    "SELECT e FROM Empleado e ORDER BY COALESCE(e.cargo, '') ASC, e.nombre ASC, e.id ASC",
                    Empleado.class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (Empleado e : registros) {
                resultado.append(" - Cargo: ")
                        .append(e.getCargo())
                        .append(" - Nombre: ")
                        .append(e.getNombre())
                        .append(" - Apellido: ")
                        .append(e.getApellido())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "Cargo", "Nombre", "Apellido");
        }
    }

    /**
     * Consulta JPQL que ordena los empleados de mayor a menor salario.
     */
    public void EMMayorSalario() {
        vista.tbl_JPQLEM.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<Empleado> maxList = em.createQuery(
                    "SELECT e FROM Empleado e ORDER BY COALESCE(e.salario, 0) DESC, e.id ASC",
                    Empleado.class
            ).setMaxResults(1).getResultList();
            List<Empleado> minList = em.createQuery(
                    "SELECT e FROM Empleado e ORDER BY COALESCE(e.salario, 0) ASC, e.id ASC",
                    Empleado.class
            ).setMaxResults(1).getResultList();

            StringBuilder resultado = new StringBuilder();
            if (!maxList.isEmpty()) {
                Empleado max = maxList.getFirst();
                resultado.append(" - Mayor Salario: ").append(max.getNombre()).append(" ").append(max.getApellido())
                        .append(" (").append(max.getCargo()).append(")")
                        .append(" - Salario: ").append(max.getSalario()).append("\n");
            }
            if (!minList.isEmpty()) {
                Empleado min = minList.getFirst();
                resultado.append(" - Mínimo Salario: ").append(min.getNombre()).append(" ").append(min.getApellido())
                        .append(" (").append(min.getCargo()).append(")")
                        .append(" - Salario: ").append(min.getSalario()).append("\n");
            }
            mostrarResultado(resultado.toString(), "Mayor Salario", "Mínimo Salario", "Salario");
        }
    }
}
