package examen.vista;

import examen.controlador.compras.CompraControlador;
import examen.controlador.compras.ProveedorControlador;
import examen.controlador.inventario.CategoriaControlador;
import examen.controlador.inventario.GarantiaControlador;
import examen.controlador.inventario.ProductosControlador;
import examen.controlador.organizacion.EmpleadoControlador;
import examen.controlador.organizacion.RolControlador;
import examen.controlador.organizacion.SucursalControlador;
import examen.controlador.organizacion.UsuarioControlador;
import examen.controlador.ventas.*;
import examen.vista.base.VentanaEmpresaUI;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class VentanaEmpresa extends VentanaEmpresaUI {

    private final ProductosControlador Pcontrolador;
    private final CategoriaControlador Ccontrolador;
    private final FacturaControlador Fcontrolador;
    private final ClientesControlador CLcontrolador;
    private final MetodoDePagoControlador MPcontrolador;
    private final CompraControlador COcontrolador;
    private final ProveedorControlador PVcontrolador;
    private final GarantiaControlador Gcontrolador;
    private final EmpleadoControlador Econtrolador;
    private final RolControlador RLcontrolador;
    private final SucursalControlador Scontrolador;
    private final UsuarioControlador Ucontrolador;
    private final BonoDescuentoControlador BDcontrolador;
    private final CotizacionControlador CTcontrolador;
    private final MetodoDeEnvioControlador MEcontrolador;

    public VentanaEmpresa() {
        this.Pcontrolador = new ProductosControlador(this);
        this.Ccontrolador = new CategoriaControlador(this);
        this.Fcontrolador = new FacturaControlador(this);
        this.CLcontrolador = new ClientesControlador(this);
        this.MPcontrolador = new MetodoDePagoControlador(this);
        this.COcontrolador = new CompraControlador(this);
        this.PVcontrolador = new ProveedorControlador(this);
        this.Gcontrolador = new GarantiaControlador(this);
        this.Econtrolador = new EmpleadoControlador(this);
        this.RLcontrolador = new RolControlador(this);
        this.Scontrolador = new SucursalControlador(this);
        this.Ucontrolador = new UsuarioControlador(this);
        this.BDcontrolador = new BonoDescuentoControlador(this);
        this.CTcontrolador = new CotizacionControlador(this);
        this.MEcontrolador = new MetodoDeEnvioControlador(this);

        setTitle("Gestión Empresarial - Corporación Favorita");
        setContentPane(PanelPrincipal);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);

        iniciar();
    }

    /**
     * Inicializa controladores, combos y eventos al abrir la ventana principal.
     */
    public void iniciar() {
        cargarCombos();
        configurarEventos();

        Pcontrolador.Plistar();
        configurarSorter(tbl_PProductos);

        Ccontrolador.Clistar();

        Fcontrolador.cargarCombos();
        Fcontrolador.Flistar();
        configurarSorter(tbl_FFacturas);

        CLcontrolador.CLlistar();
        CLcontrolador.cargarComboFacturas();
        configurarSorter(tbl_CLClientes);

        MPcontrolador.cargarCombosMetodoDePago();
        MPcontrolador.MPlistar();
        configurarSorter(tbl_MPMetodoDePago);

        PVcontrolador.PVlistar();
        configurarSorter(tbl_PVTabla);

        COcontrolador.COlistar();
        configurarSorter(tbl_COTabla);

        Gcontrolador.GAlistar();
        configurarSorter(tbl_GATabla);

        Econtrolador.EMlistar();
        configurarSorter(tbl_EMTabla);

        RLcontrolador.RLlistar();
        configurarSorter(tbl_RLTabla);

        Scontrolador.SClistar();
        configurarSorter(tbl_SCTabla);

        Ucontrolador.USlistar();
        configurarSorter(tbl_USTabla);

        BDcontrolador.BDlistar();
        configurarSorter(tbl_BDTabla);

        CTcontrolador.CTlistar();
        configurarSorter(tbl_CTTabla);

        MEcontrolador.MElistar();
        configurarSorter(tbl_METabla);

        configurarCalculoAutomaticoFactura();
        configurarSeleccionTablas();
    }

    private void configurarCalculoAutomaticoFactura() {
        txt_FImpuesto.setEditable(false);
        txt_FTotal.setEditable(false);

        txt_FSubTotal.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                calcularTotales();
            }

            public void removeUpdate(DocumentEvent e) {
                calcularTotales();
            }

            public void changedUpdate(DocumentEvent e) {
                calcularTotales();
            }

            private void calcularTotales() {
                String texto = txt_FSubTotal.getText().trim();
                if (texto.isEmpty()) {
                    txt_FImpuesto.setText("");
                    txt_FTotal.setText("");
                    return;
                }
                try {
                    BigDecimal subtotal = new BigDecimal(texto);
                    if (subtotal.compareTo(BigDecimal.ZERO) < 0) {
                        txt_FImpuesto.setText("");
                        txt_FTotal.setText("");
                        return;
                    }
                    BigDecimal impuesto = subtotal.multiply(new BigDecimal("0.15")).setScale(2, RoundingMode.HALF_UP);
                    BigDecimal total = subtotal.add(impuesto).setScale(2, RoundingMode.HALF_UP);
                    txt_FImpuesto.setText(impuesto.toPlainString());
                    txt_FTotal.setText(total.toPlainString());
                } catch (NumberFormatException ex) {
                    txt_FImpuesto.setText("");
                    txt_FTotal.setText("");
                }
            }
        });
    }

    /**
     * Ordena por la columna 0 como número. Solo se aplica a tablas cuya
     * columna 0 es el ID (entero). Si el valor no es numérico, se trata como 0
     * para evitar NumberFormatException durante el ordenamiento.
     */
    private void configurarSorter(JTable tabla) {
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>((DefaultTableModel) tabla.getModel());
        sorter.setComparator(0, Comparator.comparingInt(valor -> {
            try {
                return Integer.parseInt(valor.toString());
            } catch (NumberFormatException e) {
                return 0;
            }
        }));
        tabla.setRowSorter(sorter);
    }

    private void recargarTodo() {
        Fcontrolador.cargarCombos();
        CLcontrolador.cargarComboFacturas();
        Pcontrolador.Plistar();
        Ccontrolador.Clistar();
        Fcontrolador.Flistar();
        CLcontrolador.CLlistar();
    }

    private void cargarCombos() {
        String[] pagos = {"", "EFECTIVO", "TARJETA", "TRANSFERENCIA"};
        String[] estados = {"ACTIVO", "INACTIVO"};
        cmb_CEstado.removeAllItems();
        for (String estado : estados) {
            cmb_CEstado.addItem(estado);
        }

        cmb_MPPago.removeAllItems();
        for (String pago : pagos) {
            cmb_MPPago.addItem(pago);
        }
        cmb_MPPago.setSelectedIndex(0);

        cmb_MPEstado.removeAllItems();
        for (String estado : estados) {
            cmb_MPEstado.addItem(estado);
        }
        cmb_MPEstado.setSelectedIndex(0);
    }

    private void agregarBuscador(JTextField campo, Consumer<String> accion) {
        campo.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                accion.accept(campo.getText().trim());
            }

            public void removeUpdate(DocumentEvent e) {
                accion.accept(campo.getText().trim());
            }

            public void changedUpdate(DocumentEvent e) {
                accion.accept(campo.getText().trim());
            }
        });
    }

    public void mostrarResultado(JTextPane panel, String texto, String... etiquetas) {
        panel.setText(texto);
        StyledDocument documento = panel.getStyledDocument();
        SimpleAttributeSet negrita = new SimpleAttributeSet();
        StyleConstants.setBold(negrita, true);

        for (String etiqueta : etiquetas) {
            int inicio = texto.indexOf(etiqueta);
            while (inicio >= 0) {
                documento.setCharacterAttributes(inicio, etiqueta.length(), negrita, false);
                inicio = texto.indexOf(etiqueta, inicio + etiqueta.length());
            }
        }
    }

    private String valorCelda(JTable tabla, int filaModelo, int columna) {
        if (columna < 0 || columna >= tabla.getModel().getColumnCount()) return "";
        Object val = tabla.getModel().getValueAt(filaModelo, columna);
        return val == null ? "" : val.toString();
    }

    private void seleccionarComboPorId(JComboBox<?> combo, String idStr) {
        if (combo == null) return;
        if (idStr == null || idStr.isBlank()) {
            combo.setSelectedIndex(-1);
            return;
        }
        String objetivo = idStr.trim();
        for (int i = 0; i < combo.getItemCount(); i++) {
            Object item = combo.getItemAt(i);
            if (item == null) continue;
            try {
                Method getId = item.getClass().getMethod("getId");
                Object idVal = getId.invoke(item);
                if (idVal != null && objetivo.equals(String.valueOf(idVal))) {
                    combo.setSelectedIndex(i);
                    return;
                }
            } catch (Exception ignored) {
                if (objetivo.equals(item.toString().trim())) {
                    combo.setSelectedIndex(i);
                    return;
                }
            }
        }
        combo.setSelectedItem(objetivo);
    }

    private void alSeleccionarFila(JTable tabla, IntConsumer accionFilaModelo) {
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int filaVista = tabla.getSelectedRow();
            if (filaVista < 0) return;
            int filaModelo = tabla.convertRowIndexToModel(filaVista);
            accionFilaModelo.accept(filaModelo);
        });
    }

    private void configurarSeleccionTablas() {
        // CLIENTE -> 0:ID, 1:Nombre, 2:Apellido, 3:Cédula, 4:Teléfono, 5:Correo
        alSeleccionarFila(tbl_CLClientes, fila -> {
            txt_CLNombre.setText(valorCelda(tbl_CLClientes, fila, 1));
            txt_CLApellido.setText(valorCelda(tbl_CLClientes, fila, 2));
            txt_CLCedula.setText(valorCelda(tbl_CLClientes, fila, 3));
            txt_CLTelefono.setText(valorCelda(tbl_CLClientes, fila, 4));
            txt_CLCorreo.setText(valorCelda(tbl_CLClientes, fila, 5));
        });

        // CATEGORÍA -> 0:ID, 1:Nombre, 2:Descripción, 3:Estado
        alSeleccionarFila(tbl_CCategorias, fila -> {
            cmb_CNombre.setSelectedItem(valorCelda(tbl_CCategorias, fila, 1));
            txt_CDescripcion.setText(valorCelda(tbl_CCategorias, fila, 2));
            boolean activo = Boolean.parseBoolean(valorCelda(tbl_CCategorias, fila, 3));
            cmb_CEstado.setSelectedItem(activo ? "ACTIVO" : "INACTIVO");
        });

        // PRODUCTOS -> 0:ID, 1:ID de categoría, 2:Nombre, 3:Precio, 4:Cantidad
        alSeleccionarFila(tbl_PProductos, fila -> {
            txt_PNombre.setText(valorCelda(tbl_PProductos, fila, 2));
            txt_PPrecio.setText(valorCelda(tbl_PProductos, fila, 3));
            txt_PCantidad.setText(valorCelda(tbl_PProductos, fila, 4));

            String catIdStr = valorCelda(tbl_PProductos, fila, 1);
            if (!catIdStr.isEmpty()) {
                for (int i = 0; i < tbl_CCategorias.getRowCount(); i++) {
                    if (catIdStr.equals(valorCelda(tbl_CCategorias, i, 0))) {
                        cmb_PCategoria.setSelectedItem(valorCelda(tbl_CCategorias, i, 1));
                        break;
                    }
                }
            }
        });

        // FACTURA -> 0:ID, 1:Cliente ID, 2:Cliente, 3:Número, 4:Fecha, 5:Subtotal, 6:Impuesto, 7:Total
        alSeleccionarFila(tbl_FFacturas, fila -> {
            cmb_FCliente.setSelectedItem(valorCelda(tbl_FFacturas, fila, 2));
            txt_FNumero.setText(valorCelda(tbl_FFacturas, fila, 3));
            txt_FFecha.setText(valorCelda(tbl_FFacturas, fila, 4));
            txt_FSubTotal.setText(valorCelda(tbl_FFacturas, fila, 5));
            txt_FImpuesto.setText(valorCelda(tbl_FFacturas, fila, 6));
            txt_FTotal.setText(valorCelda(tbl_FFacturas, fila, 7));
            Fcontrolador.Fcargar();
        });

        // MÉTODO DE PAGO -> 0:ID, 1:Factura ID, 2:Cliente ID, 3:Pago, 4:Descripción, 5:Estado
        alSeleccionarFila(tbl_MPMetodoDePago, fila -> {
            cmb_MPPago.setSelectedItem(valorCelda(tbl_MPMetodoDePago, fila, 3));
            txt_MPDescripcion.setText(valorCelda(tbl_MPMetodoDePago, fila, 4));
            boolean activo = Boolean.parseBoolean(valorCelda(tbl_MPMetodoDePago, fila, 5));
            cmb_MPEstado.setSelectedItem(activo ? "ACTIVO" : "INACTIVO");
        });

        // EMPLEADO -> 0:ID, 1:Nombre, 2:Apellido, 3:Cédula, 4:Cargo, 5:Salario, 6:Sucursal ID, 7:Estado
        alSeleccionarFila(tbl_EMTabla, fila -> {
            txt_EMNombre.setText(valorCelda(tbl_EMTabla, fila, 1));
            txt_EMApellido.setText(valorCelda(tbl_EMTabla, fila, 2));
            txt_EMCedula.setText(valorCelda(tbl_EMTabla, fila, 3));
            txt_EMCargo.setText(valorCelda(tbl_EMTabla, fila, 4));
            txt_EMSalario.setText(valorCelda(tbl_EMTabla, fila, 5));
        });

        // DESCUENTOS / BONOS
        alSeleccionarFila(tbl_BDTabla, fila -> {
            txt_BDCodigo.setText(valorCelda(tbl_BDTabla, fila, 1));
            txt_BDDescripcion.setText(valorCelda(tbl_BDTabla, fila, 2));
            txt_BDPorcentaje.setText(valorCelda(tbl_BDTabla, fila, 3));
            txt_BDMontoMinimo.setText(valorCelda(tbl_BDTabla, fila, 4));
            txt_BDFechaVigencia.setText(valorCelda(tbl_BDTabla, fila, 5));
        });

        // COMPRA -> 0:ID, 1:Número, 2:Fecha, 3:Total, 4:Proveedor ID, 5:Sucursal ID, 6:Estado
        alSeleccionarFila(tbl_COTabla, fila -> {
            txt_CONumero.setText(valorCelda(tbl_COTabla, fila, 1));
            txt_COFecha.setText(valorCelda(tbl_COTabla, fila, 2));
            txt_COTotal.setText(valorCelda(tbl_COTabla, fila, 3));
            seleccionarComboPorId(cmb_COProveedor, valorCelda(tbl_COTabla, fila, 4));
            seleccionarComboPorId(cmb_COSucursal, valorCelda(tbl_COTabla, fila, 5));
        });

        // COTIZACIÓN -> 0:ID, 1:Número, 2:Fecha, 3:Total, 4:ID de cliente, 5:Validez, 6:Estado
        alSeleccionarFila(tbl_CTTabla, fila -> {
            txt_CTNumero.setText(valorCelda(tbl_CTTabla, fila, 1));
            txt_CTFecha.setText(valorCelda(tbl_CTTabla, fila, 2));
            txt_CTTotal.setText(valorCelda(tbl_CTTabla, fila, 3));
            seleccionarComboPorId(cmb_CTCliente, valorCelda(tbl_CTTabla, fila, 4));
            txt_CTValidez.setText(valorCelda(tbl_CTTabla, fila, 5));
        });

        // GARANTÍA -> 0:ID, 1:Código, 2:Descripción, 3:Meses, 4:Tipo, 5:ID de producto, 6:Estado
        alSeleccionarFila(tbl_GATabla, fila -> {
            txt_GACodigo.setText(valorCelda(tbl_GATabla, fila, 1));
            txt_GADescripcion.setText(valorCelda(tbl_GATabla, fila, 2));
            txt_GAMeses.setText(valorCelda(tbl_GATabla, fila, 3));
            txt_GATipo.setText(valorCelda(tbl_GATabla, fila, 4));
            seleccionarComboPorId(cmb_GAProducto, valorCelda(tbl_GATabla, fila, 5));
        });

        // MÉTODO DE ENVÍO -> 0:ID, 1:Nombre, 2:Descripción, 3:Tiempo de entrega, 4:Estado
        alSeleccionarFila(tbl_METabla, fila -> {
            txt_MENombre.setText(valorCelda(tbl_METabla, fila, 1));
            txt_MEDescripcion.setText(valorCelda(tbl_METabla, fila, 2));
            txt_METiempoEntrega.setText(valorCelda(tbl_METabla, fila, 3));
            txt_MEEstado.setText(valorCelda(tbl_METabla, fila, 4));
        });

        // PROVEEDOR
        alSeleccionarFila(tbl_PVTabla, fila -> {
            txt_PVRuc.setText(valorCelda(tbl_PVTabla, fila, 1));
            txt_PVNombre.setText(valorCelda(tbl_PVTabla, fila, 2));
            txt_PVTelefono.setText(valorCelda(tbl_PVTabla, fila, 3));
            txt_PVCorreo.setText(valorCelda(tbl_PVTabla, fila, 4));
            txt_PVDireccion.setText(valorCelda(tbl_PVTabla, fila, 5));
        });

        // ROL -> 0:ID, 1:Nombre, 2:Descripción, 3:Nivel Acceso, 4:Permisos, 5:Estado
        alSeleccionarFila(tbl_RLTabla, fila -> {
            txt_RLNombre.setText(valorCelda(tbl_RLTabla, fila, 1));
            txt_RLDescripcion.setText(valorCelda(tbl_RLTabla, fila, 2));
            txt_RLNivelAcceso.setText(valorCelda(tbl_RLTabla, fila, 3));
            txt_RLPermisos.setText(valorCelda(tbl_RLTabla, fila, 4));
            txt_RLEstado.setText(valorCelda(tbl_RLTabla, fila, 5));
        });

        // SUCURSAL
        alSeleccionarFila(tbl_SCTabla, fila -> {
            txt_SCNombre.setText(valorCelda(tbl_SCTabla, fila, 1));
            txt_SCCiudad.setText(valorCelda(tbl_SCTabla, fila, 2));
            txt_SCDireccion.setText(valorCelda(tbl_SCTabla, fila, 3));
            txt_SCTelefono.setText(valorCelda(tbl_SCTabla, fila, 4));
            txt_SCEstado.setText(valorCelda(tbl_SCTabla, fila, 5));
        });

        // USUARIO -> 0:ID, 1:Usuario, 2:Contraseña, 3:Email, 4:Rol ID, 5:Empleado ID, 6:Estado
        alSeleccionarFila(tbl_USTabla, fila -> {
            txt_USUsername.setText(valorCelda(tbl_USTabla, fila, 1));
            txt_USPassword.setText(valorCelda(tbl_USTabla, fila, 2));
            txt_USEmail.setText(valorCelda(tbl_USTabla, fila, 3));
            seleccionarComboPorId(cmb_USRol, valorCelda(tbl_USTabla, fila, 4));
            seleccionarComboPorId(cmb_USEmpleado, valorCelda(tbl_USTabla, fila, 5));
        });
    }

    private void configurarEventos() {

        // PRODUCTOS
        btn_PGuardar.addActionListener(e -> {
            Pcontrolador.Pguardar();
            recargarTodo();
        });
        btn_PActualizar.addActionListener(e -> {
            Pcontrolador.Pactualizar();
            recargarTodo();
        });
        btn_PEliminar.addActionListener(e -> {
            Pcontrolador.Peliminar();
            recargarTodo();
        });
        btn_PLimpiar.addActionListener(e -> Pcontrolador.Plimpiar());
        btn_PTodos.addActionListener(e -> Pcontrolador.ProductosTotal());
        btn_PMayorPrecio.addActionListener(e -> Pcontrolador.MaximoYMinimoPrecio());
        btn_PExistencias.addActionListener(e -> Pcontrolador.MaximoYMinimoCantidad());

        // CATEGORIA
        btn_CGuardar.addActionListener(e -> {
            Ccontrolador.Cguardar();
            recargarTodo();
        });
        btn_CActualizar.addActionListener(e -> {
            Ccontrolador.Cactualizar();
            recargarTodo();
        });
        btn_CEliminar.addActionListener(e -> {
            Ccontrolador.Celiminar();
            recargarTodo();
        });
        btn_CLimpiar.addActionListener(e -> Ccontrolador.Climpiar());
        btn_CTodas.addActionListener(e -> Ccontrolador.CategoriasTotal());
        btn_CActivas.addActionListener(e -> Ccontrolador.CategoriasActivas());
        btn_CProductos.addActionListener(e -> Ccontrolador.CategoriasConProductos());

        // FACTURA
        btn_FGuardar.addActionListener(e -> {
            Fcontrolador.Fguardar();
            recargarTodo();
        });
        btn_FActualizar.addActionListener(e -> {
            Fcontrolador.Factualizar();
            recargarTodo();
        });
        btn_FEliminar.addActionListener(e -> {
            Fcontrolador.Feliminar();
            recargarTodo();
        });
        btn_FLimpiar.addActionListener(e -> Fcontrolador.Flimpiar());
        btn_FTodas.addActionListener(e -> Fcontrolador.FacturasTotal());
        btn_FTotalVentas.addActionListener(e -> Fcontrolador.VentasTotal());
        btn_FMayorTotal.addActionListener(e -> Fcontrolador.MaximoYMinimoTotal());
        btn_FFechaConsulta.addActionListener(e -> Fcontrolador.FacturasPorFecha());
        btn_FClienteConsulta.addActionListener(e -> Fcontrolador.FacturasPorCliente());

        // CLIENTE
        btn_CLGuardar.addActionListener(e -> {
            CLcontrolador.CLguardar();
            recargarTodo();
        });
        btn_CLActualizar.addActionListener(e -> {
            CLcontrolador.CLactualizar();
            recargarTodo();
        });
        btn_CLEliminar.addActionListener(e -> {
            CLcontrolador.CLeliminar();
            recargarTodo();
        });
        btn_CLLimpiar.addActionListener(e -> CLcontrolador.CLlimpiar());
        btn_CLTodos.addActionListener(e -> CLcontrolador.ClientesTotal());
        btn_CLFacturaConsulta.addActionListener(e -> CLcontrolador.ClientesConFactura());
        btn_CLNombreConsulta.addActionListener(e -> CLcontrolador.ClientesPorNombre());
        btn_CLApellidoConsulta.addActionListener(e -> CLcontrolador.ClientesPorApellido());

        // MÉTODO DE PAGO
        btn_MPGuardar.addActionListener(e -> {
            MPcontrolador.MPguardar();
            recargarTodo();
        });
        btn_MPActualizar.addActionListener(e -> {
            MPcontrolador.MPactualizar();
            recargarTodo();
        });
        btn_MPEliminar.addActionListener(e -> {
            MPcontrolador.MPeliminar();
            recargarTodo();
        });
        btn_MPLimpiar.addActionListener(e -> MPcontrolador.MPlimpiar());
        btn_MPTodos.addActionListener(e -> MPcontrolador.MetodosPagoTotal());
        btn_MPEfectivo.addActionListener(e -> MPcontrolador.MetodosPagoPorTipo("EFECTIVO"));
        btn_MPTarjeta.addActionListener(e -> MPcontrolador.MetodosPagoPorTipo("TARJETA"));
        btn_MPTransferencia.addActionListener(e -> MPcontrolador.MetodosPagoPorTipo("TRANSFERENCIA"));

        // PROVEEDOR
        btn_PVGuardar.addActionListener(e -> PVcontrolador.PVguardar());
        btn_PVActualizar.addActionListener(e -> PVcontrolador.PVactualizar());
        btn_PVEliminar.addActionListener(e -> PVcontrolador.PVeliminar());
        btn_PVLimpiar.addActionListener(e -> PVcontrolador.Plimpiar());

        // COMPRA
        btn_COGuardar.addActionListener(e -> COcontrolador.COguardar());
        btn_COActualizar.addActionListener(e -> COcontrolador.COactualizar());
        btn_COEliminar.addActionListener(e -> COcontrolador.COeliminar());
        btn_COLimpiar.addActionListener(e -> COcontrolador.COlimpiar());

        // GARANTÍA
        btn_GAGuardar.addActionListener(e -> Gcontrolador.GAguardar());
        btn_GAActualizar.addActionListener(e -> Gcontrolador.GAactualizar());
        btn_GAEliminar.addActionListener(e -> Gcontrolador.GAeliminar());
        btn_GALimpiar.addActionListener(e -> Gcontrolador.GAlimpiar());

        // EMPLEADO
        btn_EMGuardar.addActionListener(e -> Econtrolador.EMguardar());
        btn_EMActualizar.addActionListener(e -> Econtrolador.EMactualizar());
        btn_EMEliminar.addActionListener(e -> Econtrolador.EMeliminar());
        btn_EMLimpiar.addActionListener(e -> Econtrolador.EMlimpiar());

        // ROL
        btn_RLGuardar.addActionListener(e -> RLcontrolador.RLguardar());
        btn_RLActualizar.addActionListener(e -> RLcontrolador.RLactualizar());
        btn_RLEliminar.addActionListener(e -> RLcontrolador.RLEliminar());
        btn_RLLimpiar.addActionListener(e -> RLcontrolador.RLlimpiar());

        // SUCURSAL
        btn_SCGuardar.addActionListener(e -> Scontrolador.SCguardar());
        btn_SCActualizar.addActionListener(e -> Scontrolador.SCactualizar());
        btn_SCEliminar.addActionListener(e -> Scontrolador.SCeliminar());
        btn_SCLimpiar.addActionListener(e -> Scontrolador.SClimpiar());

        // USUARIO
        btn_USGuardar.addActionListener(e -> Ucontrolador.USguardar());
        btn_USActualizar.addActionListener(e -> Ucontrolador.USactualizar());
        btn_USEliminar.addActionListener(e -> Ucontrolador.USeliminar());
        btn_USLimpiar.addActionListener(e -> Ucontrolador.USlimpiar());

        // BONO DESCUENTO
        btn_BDGuardar.addActionListener(e -> BDcontrolador.BDguardar());
        btn_BDActualizar.addActionListener(e -> BDcontrolador.BDactualizar());
        btn_BDEliminar.addActionListener(e -> BDcontrolador.BDeliminar());
        btn_BDLimpiar.addActionListener(e -> BDcontrolador.BDlimpiar());

        // COTIZACIÓN
        btn_CTGuardar.addActionListener(e -> CTcontrolador.CTguardar());
        btn_CTActualizar.addActionListener(e -> CTcontrolador.CTactualizar());
        btn_CTEliminar.addActionListener(e -> CTcontrolador.CTeliminar());
        btn_CTLimpiar.addActionListener(e -> CTcontrolador.CTlimpiar());

        // MÉTODO DE ENVÍO
        btn_MEGuardar.addActionListener(e -> MEcontrolador.MEguardar());
        btn_MEActualizar.addActionListener(e -> MEcontrolador.MEactualizar());
        btn_MEEliminar.addActionListener(e -> MEcontrolador.MEeliminar());
        btn_MELimpiar.addActionListener(e -> MEcontrolador.MElimpiar());

        // CONSULTAS JPQL NUEVAS
        btn_PVTodos.addActionListener(e -> PVcontrolador.PVTodos());
        btn_PVActivos.addActionListener(e -> PVcontrolador.PVActivos());
        btn_PVConCompras.addActionListener(e -> PVcontrolador.PVConCompras());
        btn_PVPorCiudad.addActionListener(e -> PVcontrolador.PVPorCiudad());

        btn_COTodas.addActionListener(e -> COcontrolador.COTodas());
        btn_CORecibidas.addActionListener(e -> COcontrolador.CORecibidas());
        btn_COMayorTotal.addActionListener(e -> COcontrolador.COMayorYMinimoTotal());
        btn_COPorProveedor.addActionListener(e -> COcontrolador.COPorProveedor());

        btn_GATodas.addActionListener(e -> Gcontrolador.GATodas());
        btn_GAActivas.addActionListener(e -> Gcontrolador.GAActivas());
        btn_GAFabrica.addActionListener(e -> Gcontrolador.GAFabrica());
        btn_GAMayorCobertura.addActionListener(e -> Gcontrolador.GAMayorCobertura());

        btn_EMTodos.addActionListener(e -> Econtrolador.EMTodos());
        btn_EMActivos.addActionListener(e -> Econtrolador.EMActivos());
        btn_EMPorCargo.addActionListener(e -> Econtrolador.EMPorCargo());
        btn_EMMayorSalario.addActionListener(e -> Econtrolador.EMMayorSalario());

        btn_RLTodos.addActionListener(e -> RLcontrolador.RLTodos());
        btn_RLActivos.addActionListener(e -> RLcontrolador.RLActivos());
        btn_RLConUsuarios.addActionListener(e -> RLcontrolador.RLConUsuarios());
        btn_RLAdministrativos.addActionListener(e -> RLcontrolador.RLAdministrativos());

        btn_SCTodas.addActionListener(e -> Scontrolador.SCTodas());
        btn_SCActivas.addActionListener(e -> Scontrolador.SCActivas());
        btn_SCPorCiudad.addActionListener(e -> Scontrolador.SCPorCiudad());
        btn_SCConEmpleados.addActionListener(e -> Scontrolador.SCConEmpleados());

        btn_USTodos.addActionListener(e -> Ucontrolador.USTodos());
        btn_USActivos.addActionListener(e -> Ucontrolador.USActivos());
        btn_USPorRol.addActionListener(e -> Ucontrolador.USPorRol());
        btn_USConEmpleado.addActionListener(e -> Ucontrolador.USConEmpleado());

        btn_BDTodos.addActionListener(e -> BDcontrolador.BDTodos());
        btn_BDActivos.addActionListener(e -> BDcontrolador.BDActivos());
        btn_BDMayorPorcentaje.addActionListener(e -> BDcontrolador.BDMayorYMinimoPorcentaje());
        btn_BDVigentes.addActionListener(e -> BDcontrolador.BDVigentes());

        btn_CTTodas.addActionListener(e -> CTcontrolador.CTTodas());
        btn_CTVigentes.addActionListener(e -> CTcontrolador.CTVigentes());
        btn_CTMayorTotal.addActionListener(e -> CTcontrolador.CTMayorTotal());
        btn_CTPorCliente.addActionListener(e -> CTcontrolador.CTPorCliente());

        btn_METodos.addActionListener(e -> MEcontrolador.METodos());
        btn_MEActivos.addActionListener(e -> MEcontrolador.MEActivos());
        btn_MEGratuitos.addActionListener(e -> MEcontrolador.MEGratuitos());
        btn_MEMenorCosto.addActionListener(e -> MEcontrolador.MEMenorCosto());

        // BUSCADORES
        agregarBuscador(txt_PBuscador, t -> {
            if (t.isEmpty()) Pcontrolador.Plistar();
            else Pcontrolador.PbuscarYMostrar(t);
        });
        agregarBuscador(txt_CBuscador, t -> {
            if (t.isEmpty()) Ccontrolador.Clistar();
            else Ccontrolador.CbuscarYMostrar(t);
        });
        agregarBuscador(txt_FBuscador, t -> {
            if (t.isEmpty()) Fcontrolador.Flistar();
            else Fcontrolador.FbuscarYMostrar(t);
        });
        agregarBuscador(txt_CLBuscador, t -> {
            if (t.isEmpty()) CLcontrolador.CLlistar();
            else CLcontrolador.CLbuscarYMostrar(t);
        });
        agregarBuscador(txt_MPBuscador, t -> {
            if (t.isEmpty()) MPcontrolador.MPlistar();
            else MPcontrolador.MPbuscarYMostrar(t);
        });
        agregarBuscador(txt_BDBuscador, t -> {
            if (t.isEmpty()) BDcontrolador.BDlistar();
            else BDcontrolador.BDbuscarYMostrar(t);
        });
        agregarBuscador(txt_COBuscador, t -> {
            if (t.isEmpty()) COcontrolador.COlistar();
            else COcontrolador.CObuscarYMostrar(t);
        });
        agregarBuscador(txt_CTBuscador, t -> {
            if (t.isEmpty()) CTcontrolador.CTlistar();
            else CTcontrolador.CTbuscarYMostrar(t);
        });
        agregarBuscador(txt_EMBuscador, t -> {
            if (t.isEmpty()) Econtrolador.EMlistar();
            else Econtrolador.EMbuscarYMostrar(t);
        });
        agregarBuscador(txt_GABuscador, t -> {
            if (t.isEmpty()) Gcontrolador.GAlistar();
            else Gcontrolador.GAbuscarYMostrar(t);
        });
        agregarBuscador(txt_MEBuscador, t -> {
            if (t.isEmpty()) MEcontrolador.MElistar();
            else MEcontrolador.MEbuscarYMostrar(t);
        });
        agregarBuscador(txt_PVBuscador, t -> {
            if (t.isEmpty()) PVcontrolador.PVlistar();
            else PVcontrolador.PVbuscarYMostrar(t);
        });
        agregarBuscador(txt_RLBuscador, t -> {
            if (t.isEmpty()) RLcontrolador.RLlistar();
            else RLcontrolador.RLbuscarYMostrar(t);
        });
        agregarBuscador(txt_SCBuscador, t -> {
            if (t.isEmpty()) Scontrolador.SClistar();
            else Scontrolador.SCbuscarYMostrar(t);
        });
        agregarBuscador(txt_USBuscador, t -> {
            if (t.isEmpty()) Ucontrolador.USlistar();
            else Ucontrolador.USbuscarYMostrar(t);
        });
    }
}
