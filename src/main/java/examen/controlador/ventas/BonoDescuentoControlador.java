package examen.controlador.ventas;

import examen.modelo.ventas.BonoDescuento;
import examen.util.ConexionJPA;
import examen.util.Texto;
import examen.vista.VentanaEmpresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Controlador de bonos de descuento: gestiona el CRUD de bonos, vigencias y consultas JPQL.
 */
public class BonoDescuentoControlador {
    private final VentanaEmpresa vista;

    /**
     * Recibe la vista principal para leer campos del formulario y actualizar tablas.
     */
    public BonoDescuentoControlador(VentanaEmpresa vista) {
        this.vista = vista;
    }

    /**
     * Envía los resultados formateados de una consulta JPQL a la tabla de bonos.
     */
    private void mostrarResultado(String texto, String... etiquetas) {
        vista.mostrarResultado(vista.tbl_JPQLBD, texto, etiquetas);
    }

    /**
     * Crea el modelo de tabla con las columnas principales de un bono de descuento.
     */
    private DefaultTableModel crearModelo() {
        return new DefaultTableModel(
                new String[]{"ID", "Código", "Descripción", "Porcentaje", "Monto Mínimo", "Inicio", "Fin", "Estado"}, 0);
    }

    /**
     * Recorre la lista de bonos y agrega cada registro al modelo de tabla.
     */
    private void llenar(DefaultTableModel modelo, List<BonoDescuento> bonos) {
        for (BonoDescuento bono : bonos) {
            agregarFila(modelo, bono);
        }
    }

    /**
     * Inserta una fila en la tabla con los atributos del bono de descuento.
     */
    private void agregarFila(DefaultTableModel modelo, BonoDescuento bono) {
        modelo.addRow(new Object[]{
                bono.getId(),
                bono.getCodigo(),
                bono.getDescripcion(),
                bono.getPorcentaje(),
                bono.getMontoMinimo(),
                bono.getFechaInicio(),
                bono.getFechaFin(),
                bono.getEstado()
        });
    }

    /**
     * Consulta todos los bonos ordenados por ID y refresca la tabla principal.
     */
    public void BDlistar() {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_BDTabla.setRowSorter(null);
        vista.tbl_BDTabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            llenar(modelo, em.createQuery("FROM BonoDescuento b ORDER BY b.id ASC", BonoDescuento.class).getResultList());
        }
        vista.tbl_BDTabla.setModel(modelo);
    }

    public void BDbuscarYMostrar(String texto) {
        DefaultTableModel modelo = crearModelo();
        vista.tbl_BDTabla.setRowSorter(null);
        vista.tbl_BDTabla.setAutoCreateColumnsFromModel(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<BonoDescuento> bonos = em.createQuery(
                            "SELECT b FROM BonoDescuento b WHERE LOWER(COALESCE(b.codigo, '')) LIKE :filtro " +
                                    "OR LOWER(COALESCE(b.descripcion, '')) LIKE :filtro ORDER BY b.id ASC",
                            BonoDescuento.class)
                    .setParameter("filtro", "%" + texto.toLowerCase() + "%")
                    .getResultList();
            llenar(modelo, bonos);
        }
        vista.tbl_BDTabla.setModel(modelo);
    }

    /**
     * Valida que código, descripción, porcentaje y monto mínimo no estén vacíos.
     */
    private boolean camposInvalidos(String codigo, String descripcion, String porcentaje, String montoMinimo) {
        if (codigo.isBlank() || descripcion.isBlank() || porcentaje.isBlank() || montoMinimo.isBlank()) {
            JOptionPane.showMessageDialog(vista, "Código, Descripción, Porcentaje y Monto Mínimo son obligatorios.");
            return true;
        }
        return false;
    }

    /**
     * Crea y guarda un nuevo bono activo con vigencia de 3 meses desde la fecha actual.
     */
    public void BDguardar() {
        String codigo = vista.txt_BDCodigo.getText().trim();
        String descripcion = vista.txt_BDDescripcion.getText().trim();
        String porcentajeStr = vista.txt_BDPorcentaje.getText().trim();
        String montoMinimoStr = vista.txt_BDMontoMinimo.getText().trim();
        if (camposInvalidos(codigo, descripcion, porcentajeStr, montoMinimoStr)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            BigDecimal porcentaje = new BigDecimal(porcentajeStr);
            BigDecimal montoMinimo = new BigDecimal(montoMinimoStr);

            BonoDescuento nuevo = new BonoDescuento();
            nuevo.setCodigo(codigo.toUpperCase());
            nuevo.setDescripcion(Texto.capitalizar(descripcion));
            nuevo.setPorcentaje(porcentaje);
            nuevo.setMontoMinimo(montoMinimo);
            nuevo.setFechaInicio(LocalDate.now());
            nuevo.setFechaFin(LocalDate.now().plusMonths(3));
            nuevo.setEstado(true);

            tx.begin();
            em.persist(nuevo);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Bono de descuento guardado con éxito");
            BDlistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo guardar el bono de descuento: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Actualiza los datos del bono seleccionado dentro de una transacción y refresca la tabla.
     */
    public void BDactualizar() {
        int id = idSeleccionado();
        if (id == -1) return;

        String codigo = vista.txt_BDCodigo.getText().trim();
        String descripcion = vista.txt_BDDescripcion.getText().trim();
        String porcentajeStr = vista.txt_BDPorcentaje.getText().trim();
        String montoMinimoStr = vista.txt_BDMontoMinimo.getText().trim();
        if (camposInvalidos(codigo, descripcion, porcentajeStr, montoMinimoStr)) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            BigDecimal porcentaje = new BigDecimal(porcentajeStr);
            BigDecimal montoMinimo = new BigDecimal(montoMinimoStr);

            tx.begin();
            BonoDescuento bono = em.find(BonoDescuento.class, id);
            if (bono == null) throw new IllegalStateException("El bono ya no existe");

            bono.setCodigo(codigo.toUpperCase());
            bono.setDescripcion(Texto.capitalizar(descripcion));
            bono.setPorcentaje(porcentaje);
            bono.setMontoMinimo(montoMinimo);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Bono de descuento actualizado con éxito");
            BDlistar();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo actualizar el bono de descuento: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Solicita confirmación y elimina de la base de datos el bono seleccionado.
     */
    public void BDeliminar() {
        int id = idSeleccionado();
        if (id == -1) return;

        if (JOptionPane.showConfirmDialog(vista, "¿Estás seguro de eliminar este bono de descuento?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        EntityManager em = ConexionJPA.crearEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            BonoDescuento bono = em.find(BonoDescuento.class, id);
            if (bono != null) em.remove(bono);
            tx.commit();

            JOptionPane.showMessageDialog(vista, "Bono de descuento eliminado con éxito");
            BDlistar();
        } catch (RuntimeException ex) {
            if (tx.isActive()) tx.rollback();
            JOptionPane.showMessageDialog(vista, "No se pudo eliminar el bono de descuento: " + ex.getMessage());
        } finally {
            if (em.isOpen()) em.close();
        }
    }

    /**
     * Limpia todas las cajas de texto del formulario de bonos.
     */
    public void BDlimpiar() {
        vista.txt_BDCodigo.setText("");
        vista.txt_BDDescripcion.setText("");
        vista.txt_BDPorcentaje.setText("");
        vista.txt_BDMontoMinimo.setText("");
        vista.txt_BDFechaVigencia.setText("");
    }

    /**
     * Obtiene el ID del bono seleccionado mapeando el índice visible al modelo de la tabla.
     */
    private int idSeleccionado() {
        int filaVista = vista.tbl_BDTabla.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona un bono de la tabla primero");
            return -1;
        }
        return ((Number) vista.tbl_BDTabla.getValueAt(vista.tbl_BDTabla.convertRowIndexToModel(filaVista), 0)).intValue();
    }

    /**
     * Consulta JPQL que lista todos los bonos con su código y porcentaje ordenados por ID.
     */
    public void BDTodos() {
        vista.tbl_JPQLBD.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<BonoDescuento> registros = em.createQuery(
                    "SELECT b FROM BonoDescuento b ORDER BY b.id ASC", BonoDescuento.class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (BonoDescuento b : registros) {
                resultado.append(" - ID: ")
                        .append(b.getId())
                        .append(" - Código: ")
                        .append(b.getCodigo())
                        .append(" - Porcentaje: ")
                        .append(b.getPorcentaje())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID", "Código", "Porcentaje");
        }
    }

    /**
     * Consulta JPQL que filtra los bonos activos (`estado = true`) ordenados por ID.
     */
    public void BDActivos() {
        vista.tbl_JPQLBD.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<BonoDescuento> registros = em.createQuery(
                    "SELECT b FROM BonoDescuento b WHERE b.estado = true ORDER BY b.id ASC", BonoDescuento.class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (BonoDescuento b : registros) {
                resultado.append(" - Código: ")
                        .append(b.getCodigo())
                        .append(" - Descripción: ")
                        .append(b.getDescripcion())
                        .append(" - Porcentaje: ")
                        .append(b.getPorcentaje())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "Código", "Descripción", "Porcentaje");
        }
    }

    /**
     * Consulta JPQL que calcula el porcentaje máximo y mínimo entre todos los bonos.
     */
    public void BDMayorYMinimoPorcentaje() {
        vista.tbl_JPQLBD.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<BonoDescuento> maxList = em.createQuery(
                    "SELECT b FROM BonoDescuento b ORDER BY b.porcentaje DESC, b.id ASC", BonoDescuento.class
            ).setMaxResults(1).getResultList();
            List<BonoDescuento> minList = em.createQuery(
                    "SELECT b FROM BonoDescuento b ORDER BY b.porcentaje ASC, b.id ASC", BonoDescuento.class
            ).setMaxResults(1).getResultList();

            StringBuilder resultado = new StringBuilder();
            if (!maxList.isEmpty()) {
                BonoDescuento max = maxList.getFirst();
                resultado.append(" - Máximo Porcentaje: ").append(max.getCodigo())
                        .append(" - ").append(max.getPorcentaje()).append("%\n");
            }
            if (!minList.isEmpty()) {
                BonoDescuento min = minList.getFirst();
                resultado.append(" - Mínimo Porcentaje: ").append(min.getCodigo())
                        .append(" - ").append(min.getPorcentaje()).append("%\n");
            }

            mostrarResultado(resultado.toString(), "Máximo Porcentaje", "Mínimo Porcentaje");
        }
    }

    /**
     * Consulta JPQL que lista los bonos activos ordenados de forma descendente por ID.
     */
    public void BDVigentes() {
        vista.tbl_JPQLBD.setEnabled(true);
        try (EntityManager em = ConexionJPA.crearEntityManager()) {
            List<BonoDescuento> registros = em.createQuery(
                    "SELECT b FROM BonoDescuento b WHERE b.estado = true ORDER BY b.id DESC", BonoDescuento.class
            ).getResultList();

            StringBuilder resultado = new StringBuilder();
            for (BonoDescuento b : registros) {
                resultado.append(" - ID: ")
                        .append(b.getId())
                        .append(" - Código: ")
                        .append(b.getCodigo())
                        .append(" - Porcentaje: ")
                        .append(b.getPorcentaje())
                        .append("\n");
            }
            mostrarResultado(resultado.toString(), "ID", "Código", "Porcentaje");
        }
    }
}