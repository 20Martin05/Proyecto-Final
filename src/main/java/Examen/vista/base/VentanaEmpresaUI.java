package Examen.vista.base;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;

import javax.swing.*;
import java.awt.*;

@SuppressWarnings("unchecked")
public class VentanaEmpresaUI extends JFrame {
    public final JPanel PanelPrincipal;

    // Componentes de PRODUCTOS
    public final JTextField txt_PPrecio;
    public final JTextField txt_PCantidad;
    public final JTable tbl_PProductos;
    public final JTextField txt_PNombre;
    public final JTextPane tbl_JPQLProductos;
    public final JButton btn_PTodos;
    public final JButton btn_PMayorPrecio;
    public final JButton btn_PExistencias;
    public final JButton btn_PGuardar;
    public final JButton btn_PActualizar;
    public final JButton btn_PEliminar;
    public final JButton btn_PLimpiar;

    // Componentes de CATEGORIA
    public final JTextField txt_CDescripcion;
    public final JTable tbl_CCategorias;
    public final JComboBox cmb_CEstado;
    public final JComboBox cmb_CNombre;
    public final JComboBox cmb_PCategoria;
    public final JTextPane tbl_JPQLCategoria;
    public final JButton btn_CTodas;
    public final JButton btn_CActivas;
    public final JButton btn_CProductos;
    public final JButton btn_CGuardar;
    public final JButton btn_CActualizar;
    public final JButton btn_CEliminar;
    public final JButton btn_CLimpiar;

    // Componentes de FACTURA
    public final JComboBox cmb_FProducto;
    public final JComboBox cmb_FCliente;
    public final JTextField txt_FNumero;
    public final JTextField txt_FFecha;
    public final JTextField txt_FSubTotal;
    public final JTextField txt_FImpuesto;
    public final JTextField txt_FTotal;
    public final JTable tbl_FFacturas;
    public final JTextPane tbl_JPQLFactura;
    public final JButton btn_FTodas;
    public final JButton btn_FClienteConsulta;
    public final JButton btn_FMayorTotal;
    public final JButton btn_FFechaConsulta;
    public final JButton btn_FTotalVentas;
    public final JButton btn_FGuardar;
    public final JButton btn_FActualizar;
    public final JButton btn_FEliminar;
    public final JButton btn_FLimpiar;

    // Buscadores
    public final JTextField txt_PBuscador;
    public final JTextField txt_FBuscador;

    // Componentes de CLIENTE
    public final JTextField txt_CLNombre;
    public final JTextField txt_CLApellido;
    public final JTextField txt_CLCedula;
    public final JTextField txt_CLTelefono;
    public final JTextField txt_CLCorreo;
    public final JTable tbl_CLClientes;
    public final JTextField txt_CLBuscador;
    public final JComboBox cmb_PRFactura;
    public final JTextPane tbl_JPQLClientes;
    public final JButton btn_CLTodos;
    public final JButton btn_CLNombreConsulta;
    public final JButton btn_CLApellidoConsulta;
    public final JButton btn_CLFacturaConsulta;
    public final JButton btn_CLGuardar;
    public final JButton btn_CLActualizar;
    public final JButton btn_CLEliminar;
    public final JButton btn_CLLimpiar;

    // Componentes de MÉTODO DE PAGO
    public final JComboBox cmb_MPCliente;
    public final JTextField txt_MPDescripcion;
    public final JComboBox cmb_MPFactura;
    public final JTable tbl_MPMetodoDePago;
    public final JTextField txt_MPBuscador;
    public final JComboBox cmb_MPEstado;
    public final JComboBox cmb_MPPago;
    public final JTextPane tbl_JPQLMetodoDePago;
    public final JButton btn_MPTodos;
    public final JButton btn_MPEfectivo;
    public final JButton btn_MPTarjeta;
    public final JButton btn_MPTransferencia;
    public final JButton btn_MPGuardar;
    public final JButton btn_MPActualizar;
    public final JButton btn_MPEliminar;
    public final JButton btn_MPLimpiar;

    // Componentes de DESCUENTOS / BONOS
    public final JTextField txt_BDCodigo;
    public final JTextField txt_BDDescripcion;
    public final JTextField txt_BDPorcentaje;
    public final JTextField txt_BDMontoMinimo;
    public final JTextField txt_BDFechaVigencia;
    public final JTable tbl_BDTabla;
    public final JTextField txt_BDBuscador;
    public final JTextPane tbl_JPQLBD;
    public final JButton btn_BDTodos;
    public final JButton btn_BDActivos;
    public final JButton btn_BDMayorPorcentaje;
    public final JButton btn_BDVigentes;
    public final JButton btn_BDGuardar;
    public final JButton btn_BDActualizar;
    public final JButton btn_BDEliminar;
    public final JButton btn_BDLimpiar;

    // Componentes de COMPRA
    public final JTextField txt_CONumero;
    public final JTextField txt_COFecha;
    public final JTextField txt_COTotal;
    public final JComboBox cmb_COProveedor;
    public final JComboBox cmb_COSucursal;
    public final JTable tbl_COTabla;
    public final JTextField txt_COBuscador;
    public final JTextPane tbl_JPQLCO;
    public final JButton btn_COTodas;
    public final JButton btn_CORecibidas;
    public final JButton btn_COMayorTotal;
    public final JButton btn_COPorProveedor;
    public final JButton btn_COGuardar;
    public final JButton btn_COActualizar;
    public final JButton btn_COEliminar;
    public final JButton btn_COLimpiar;

    // Componentes de COTIZACION
    public final JTextField txt_CTNumero;
    public final JTextField txt_CTFecha;
    public final JTextField txt_CTTotal;
    public final JComboBox cmb_CTCliente;
    public final JTextField txt_CTCliente;
    public final JTextField txt_CTValidez;
    public final JTable tbl_CTTabla;
    public final JTextField txt_CTBuscador;
    public final JTextPane tbl_JPQLCT;
    public final JButton btn_CTTodas;
    public final JButton btn_CTVigentes;
    public final JButton btn_CTMayorTotal;
    public final JButton btn_CTPorCliente;
    public final JButton btn_CTGuardar;
    public final JButton btn_CTActualizar;
    public final JButton btn_CTEliminar;
    public final JButton btn_CTLimpiar;

    // Componentes de EMPLEADO
    public final JTextField txt_EMNombre;
    public final JTextField txt_EMApellido;
    public final JTextField txt_EMCedula;
    public final JTextField txt_EMCargo;
    public final JTextField txt_EMSalario;
    public final JTable tbl_EMTabla;
    public final JTextField txt_EMBuscador;
    public final JTextPane tbl_JPQLEM;
    public final JButton btn_EMTodos;
    public final JButton btn_EMActivos;
    public final JButton btn_EMPorCargo;
    public final JButton btn_EMMayorSalario;
    public final JButton btn_EMGuardar;
    public final JButton btn_EMActualizar;
    public final JButton btn_EMEliminar;
    public final JButton btn_EMLimpiar;

    // Componentes de GARANTIA
    public final JTextField txt_GACodigo;
    public final JTextField txt_GADescripcion;
    public final JTextField txt_GAMeses;
    public final JTextField txt_GATipo;
    public final JComboBox cmb_GAProducto;
    public final JComboBox cmb_EMSucursal;
    public final JTextField txt_GAProducto;
    public final JTable tbl_GATabla;
    public final JTextField txt_GABuscador;
    public final JTextPane tbl_JPQLGA;
    public final JButton btn_GATodas;
    public final JButton btn_GAActivas;
    public final JButton btn_GAFabrica;
    public final JButton btn_GAMayorCobertura;
    public final JButton btn_GAGuardar;
    public final JButton btn_GAActualizar;
    public final JButton btn_GAEliminar;
    public final JButton btn_GALimpiar;

    // Componentes de METODO DE ENVIO
    public final JTextField txt_MENombre;
    public final JTextField txt_MEDescripcion;
    public final JTextField txt_MECosto;
    public final JTextField txt_METiempoEntrega;
    public final JTextField txt_MEEstado;
    public final JTable tbl_METabla;
    public final JTextField txt_MEBuscador;
    public final JTextPane tbl_JPQLME;
    public final JButton btn_METodos;
    public final JButton btn_MEActivos;
    public final JButton btn_MEGratuitos;
    public final JButton btn_MEMenorCosto;
    public final JButton btn_MEGuardar;
    public final JButton btn_MEActualizar;
    public final JButton btn_MEEliminar;
    public final JButton btn_MELimpiar;

    // Componentes de PROVEEDOR
    public final JTextField txt_PVRuc;
    public final JTextField txt_PVNombre;
    public final JTextField txt_PVTelefono;
    public final JTextField txt_PVCorreo;
    public final JTextField txt_PVDireccion;
    public final JTable tbl_PVTabla;
    public final JTextField txt_PVBuscador;
    public final JTextPane tbl_JPQLPV;
    public final JButton btn_PVTodos;
    public final JButton btn_PVActivos;
    public final JButton btn_PVConCompras;
    public final JButton btn_PVPorCiudad;
    public final JButton btn_PVGuardar;
    public final JButton btn_PVActualizar;
    public final JButton btn_PVEliminar;
    public final JButton btn_PVLimpiar;

    // Componentes de ROL
    public final JTextField txt_RLNombre;
    public final JTextField txt_RLDescripcion;
    public final JTextField txt_RLNivelAcceso;
    public final JTextField txt_RLPermisos;
    public final JTextField txt_RLEstado;
    public final JTable tbl_RLTabla;
    public final JTextField txt_RLBuscador;
    public final JTextPane tbl_JPQLRL;
    public final JButton btn_RLTodos;
    public final JButton btn_RLActivos;
    public final JButton btn_RLConUsuarios;
    public final JButton btn_RLAdministrativos;
    public final JButton btn_RLGuardar;
    public final JButton btn_RLActualizar;
    public final JButton btn_RLEliminar;
    public final JButton btn_RLLimpiar;

    // Componentes de SUCURSAL
    public final JTextField txt_SCNombre;
    public final JTextField txt_SCCiudad;
    public final JTextField txt_SCDireccion;
    public final JTextField txt_SCTelefono;
    public final JTextField txt_SCEstado;
    public final JTable tbl_SCTabla;
    public final JTextField txt_SCBuscador;
    public final JTextPane tbl_JPQLSC;
    public final JButton btn_SCTodas;
    public final JButton btn_SCActivas;
    public final JButton btn_SCPorCiudad;
    public final JButton btn_SCConEmpleados;
    public final JButton btn_SCGuardar;
    public final JButton btn_SCActualizar;
    public final JButton btn_SCEliminar;
    public final JButton btn_SCLimpiar;

    // Componentes de USUARIO
    public final JTextField txt_USUsername;
    public final JTextField txt_USPassword;
    public final JTextField txt_USEmail;
    public final JComboBox cmb_USRol;
    public final JComboBox cmb_USEmpleado;
    public final JTextField txt_USRol;
    public final JTextField txt_USEmpleado;
    public final JTable tbl_USTabla;
    public final JTextField txt_USBuscador;
    public final JTextPane tbl_JPQLUS;
    public final JButton btn_USTodos;
    public final JButton btn_USActivos;
    public final JButton btn_USPorRol;
    public final JButton btn_USConEmpleado;
    public final JButton btn_USGuardar;
    public final JButton btn_USActualizar;
    public final JButton btn_USEliminar;
    public final JButton btn_USLimpiar;

    public VentanaEmpresaUI() {
        txt_CTCliente = new JTextField();
        txt_GAProducto = new JTextField();
        txt_USRol = new JTextField();
        txt_USEmpleado = new JTextField();

        PanelPrincipal = new JPanel();
        PanelPrincipal.setLayout(new GridLayoutManager(1, 1, new Insets(0, 0, 0, 0), -1, -1));
        final JTabbedPane tabbedPane1 = new JTabbedPane();
        PanelPrincipal.add(tabbedPane1, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));

        // 1. CLIENTE (7x5)
        final JPanel panel1 = new JPanel();
        panel1.setLayout(new GridLayoutManager(7, 5, new Insets(0, 0, 0, 0), -1, -1));
        tabbedPane1.addTab("Cliente", panel1);

        final JLabel label7 = new JLabel();
        label7.setText("Seleccionar Factura");
        panel1.add(label7, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        cmb_PRFactura = new JComboBox();
        panel1.add(cmb_PRFactura, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));

        final JLabel label1 = new JLabel();
        label1.setText("Nombre");
        panel1.add(label1, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_CLNombre = new JTextField();
        panel1.add(txt_CLNombre, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label2 = new JLabel();
        label2.setText("Apellido");
        panel1.add(label2, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_CLApellido = new JTextField();
        panel1.add(txt_CLApellido, new GridConstraints(2, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label3 = new JLabel();
        label3.setText("Cédula");
        panel1.add(label3, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_CLCedula = new JTextField();
        panel1.add(txt_CLCedula, new GridConstraints(3, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label4 = new JLabel();
        label4.setText("Teléfono");
        panel1.add(label4, new GridConstraints(4, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_CLTelefono = new JTextField();
        panel1.add(txt_CLTelefono, new GridConstraints(4, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        // Correo se mantiene expuesto y accesible para controladores
        final JLabel label5 = new JLabel();
        label5.setText("Correo");
        txt_CLCorreo = new JTextField();

        btn_CLTodos = new JButton();
        btn_CLTodos.setText("Todos los clientes");
        panel1.add(btn_CLTodos, consulta(0, 2));
        btn_CLFacturaConsulta = new JButton();
        btn_CLFacturaConsulta.setText("Clientes con factura");
        panel1.add(btn_CLFacturaConsulta, consulta(1, 2));
        btn_CLNombreConsulta = new JButton();
        btn_CLNombreConsulta.setText("Clientes por nombre");
        panel1.add(btn_CLNombreConsulta, consulta(3, 2));
        btn_CLApellidoConsulta = new JButton();
        btn_CLApellidoConsulta.setText("Clientes por apellido");
        panel1.add(btn_CLApellidoConsulta, consulta(4, 2));

        btn_CLGuardar = new JButton();
        btn_CLGuardar.setText("Guardar");
        panel1.add(btn_CLGuardar, consulta(0, 3));
        btn_CLActualizar = new JButton();
        btn_CLActualizar.setText("Actualizar");
        panel1.add(btn_CLActualizar, consulta(1, 3));
        btn_CLEliminar = new JButton();
        btn_CLEliminar.setText("Eliminar");
        panel1.add(btn_CLEliminar, consulta(3, 3));
        btn_CLLimpiar = new JButton();
        btn_CLLimpiar.setText("Limpiar");
        panel1.add(btn_CLLimpiar, consulta(4, 3));

        final JScrollPane scrollPane1 = new JScrollPane();
        panel1.add(scrollPane1, new GridConstraints(5, 0, 1, 4, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, new Dimension(452, 221), null, 0, false));
        tbl_CLClientes = new JTable();
        scrollPane1.setViewportView(tbl_CLClientes);

        final JLabel label6 = new JLabel();
        label6.setText("BUSCAR POR NOMBRE");
        panel1.add(label6, new GridConstraints(6, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_CLBuscador = new JTextField();
        panel1.add(txt_CLBuscador, new GridConstraints(6, 1, 1, 3, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JScrollPane scrollPane2 = new JScrollPane();
        panel1.add(scrollPane2, new GridConstraints(0, 4, 7, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        tbl_JPQLClientes = new JTextPane();
        scrollPane2.setViewportView(tbl_JPQLClientes);

        // 2. CATEGORIA (7x5)
        final JPanel panel2 = new JPanel();
        panel2.setLayout(new GridLayoutManager(7, 5, new Insets(0, 0, 0, 0), -1, -1));
        tabbedPane1.addTab("Categoria", panel2);

        final JLabel label10 = new JLabel();
        label10.setText("Estado");
        panel2.add(label10, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        cmb_CEstado = new JComboBox();
        cmb_CEstado.setModel(new DefaultComboBoxModel());
        panel2.add(cmb_CEstado, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));

        final JLabel label8 = new JLabel();
        label8.setText("Nombre");
        panel2.add(label8, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        cmb_CNombre = new JComboBox();
        cmb_CNombre.setModel(new DefaultComboBoxModel());
        panel2.add(cmb_CNombre, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));

        final JLabel label9 = new JLabel();
        label9.setText("Descripcion");
        panel2.add(label9, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_CDescripcion = new JTextField();
        panel2.add(txt_CDescripcion, new GridConstraints(2, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        cmb_PCategoria = new JComboBox();

        btn_CTodas = new JButton();
        btn_CTodas.setText("Todas las categorías");
        panel2.add(btn_CTodas, consulta(0, 2));
        btn_CActivas = new JButton();
        btn_CActivas.setText("Categorías activas");
        panel2.add(btn_CActivas, consulta(1, 2));
        btn_CProductos = new JButton();
        btn_CProductos.setText("Categorías con productos");
        panel2.add(btn_CProductos, consulta(3, 2));

        btn_CGuardar = new JButton();
        btn_CGuardar.setText("Guardar");
        panel2.add(btn_CGuardar, consulta(0, 3));
        btn_CActualizar = new JButton();
        btn_CActualizar.setText("Actualizar");
        panel2.add(btn_CActualizar, consulta(1, 3));
        btn_CEliminar = new JButton();
        btn_CEliminar.setText("Eliminar");
        panel2.add(btn_CEliminar, consulta(3, 3));
        btn_CLimpiar = new JButton();
        btn_CLimpiar.setText("Limpiar");
        panel2.add(btn_CLimpiar, consulta(4, 3));

        final JScrollPane scrollPane3 = new JScrollPane();
        panel2.add(scrollPane3, new GridConstraints(5, 0, 1, 4, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, new Dimension(452, 221), null, 0, false));
        tbl_CCategorias = new JTable();
        scrollPane3.setViewportView(tbl_CCategorias);

        final JLabel lblCatBuscar = new JLabel();
        lblCatBuscar.setText("Buscar Categoría");
        panel2.add(lblCatBuscar, new GridConstraints(6, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JTextField txtCatBuscar = new JTextField();
        panel2.add(txtCatBuscar, new GridConstraints(6, 1, 1, 3, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JScrollPane scrollPane4 = new JScrollPane();
        panel2.add(scrollPane4, new GridConstraints(0, 4, 7, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        tbl_JPQLCategoria = new JTextPane();
        scrollPane4.setViewportView(tbl_JPQLCategoria);

        // 3. PRODUCTOS (7x5)
        final JPanel panel3 = new JPanel();
        panel3.setLayout(new GridLayoutManager(7, 5, new Insets(0, 0, 0, 0), -1, -1));
        tabbedPane1.addTab("Productos", panel3);

        final JLabel label14 = new JLabel();
        label14.setText("Seleccionar Categoria");
        panel3.add(label14, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        panel3.add(cmb_PCategoria, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));

        final JLabel label11 = new JLabel();
        label11.setText("Nombre");
        panel3.add(label11, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_PNombre = new JTextField();
        panel3.add(txt_PNombre, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label12 = new JLabel();
        label12.setText("Precio");
        panel3.add(label12, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_PPrecio = new JTextField();
        panel3.add(txt_PPrecio, new GridConstraints(2, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label13 = new JLabel();
        label13.setText("Cantidad");
        panel3.add(label13, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_PCantidad = new JTextField();
        panel3.add(txt_PCantidad, new GridConstraints(3, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        btn_PTodos = new JButton();
        btn_PTodos.setText("Todos los productos");
        panel3.add(btn_PTodos, consulta(0, 2));
        btn_PMayorPrecio = new JButton();
        btn_PMayorPrecio.setText("Productos Menor precio y Mayor precio");
        panel3.add(btn_PMayorPrecio, consulta(1, 2));
        btn_PExistencias = new JButton();
        btn_PExistencias.setText("Mas existencias Y Menos existencias");
        panel3.add(btn_PExistencias, consulta(3, 2));

        btn_PGuardar = new JButton();
        btn_PGuardar.setText("Guardar");
        panel3.add(btn_PGuardar, consulta(0, 3));
        btn_PActualizar = new JButton();
        btn_PActualizar.setText("Actualizar");
        panel3.add(btn_PActualizar, consulta(1, 3));
        btn_PEliminar = new JButton();
        btn_PEliminar.setText("Eliminar");
        panel3.add(btn_PEliminar, consulta(3, 3));
        btn_PLimpiar = new JButton();
        btn_PLimpiar.setText("Limpiar");
        panel3.add(btn_PLimpiar, consulta(4, 3));

        final JScrollPane scrollPane5 = new JScrollPane();
        panel3.add(scrollPane5, new GridConstraints(5, 0, 1, 4, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, new Dimension(452, 221), null, 0, false));
        tbl_PProductos = new JTable();
        tbl_PProductos.setEnabled(true);
        scrollPane5.setViewportView(tbl_PProductos);

        final JLabel label15 = new JLabel();
        label15.setText("BUSCAR POR NOMBRE");
        panel3.add(label15, new GridConstraints(6, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_PBuscador = new JTextField();
        panel3.add(txt_PBuscador, new GridConstraints(6, 1, 1, 3, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JScrollPane scrollPane6 = new JScrollPane();
        panel3.add(scrollPane6, new GridConstraints(0, 4, 7, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        tbl_JPQLProductos = new JTextPane();
        scrollPane6.setViewportView(tbl_JPQLProductos);

        // 4. FACTURA (7x5)
        final JPanel panel4 = new JPanel();
        panel4.setLayout(new GridLayoutManager(7, 5, new Insets(0, 0, 0, 0), -1, -1));
        tabbedPane1.addTab("Factura", panel4);

        final JLabel label18 = new JLabel();
        label18.setText("Seleccionar Cliente");
        panel4.add(label18, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        cmb_FCliente = new JComboBox();
        panel4.add(cmb_FCliente, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));

        final JLabel label17 = new JLabel();
        label17.setText("Seleccionar Producto");
        panel4.add(label17, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        cmb_FProducto = new JComboBox();
        panel4.add(cmb_FProducto, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));

        final JLabel label19 = new JLabel();
        label19.setText("Numero");
        panel4.add(label19, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_FNumero = new JTextField();
        panel4.add(txt_FNumero, new GridConstraints(2, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label16 = new JLabel();
        label16.setText("Fecha");
        panel4.add(label16, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_FFecha = new JTextField();
        panel4.add(txt_FFecha, new GridConstraints(3, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label23 = new JLabel();
        label23.setText("Total");
        panel4.add(label23, new GridConstraints(4, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_FTotal = new JTextField();
        panel4.add(txt_FTotal, new GridConstraints(4, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label21 = new JLabel();
        label21.setText("Subtotal");
        txt_FSubTotal = new JTextField();
        final JLabel label22 = new JLabel();
        label22.setText("Impuesto");
        txt_FImpuesto = new JTextField();

        btn_FTodas = new JButton();
        btn_FTodas.setText("Todas las facturas");
        panel4.add(btn_FTodas, consulta(0, 2));
        btn_FTotalVentas = new JButton();
        btn_FTotalVentas.setText("Total de ventas");
        panel4.add(btn_FTotalVentas, consulta(1, 2));
        btn_FClienteConsulta = new JButton();
        btn_FClienteConsulta.setText("Facturas por cliente");
        panel4.add(btn_FClienteConsulta, consulta(3, 2));
        btn_FMayorTotal = new JButton();
        btn_FMayorTotal.setText("Maximo y Minimo de Ventas");
        panel4.add(btn_FMayorTotal, consulta(4, 2));
        btn_FFechaConsulta = new JButton();
        btn_FFechaConsulta.setText("Facturas por fecha");

        btn_FGuardar = new JButton();
        btn_FGuardar.setText("Guardar");
        panel4.add(btn_FGuardar, consulta(0, 3));
        btn_FActualizar = new JButton();
        btn_FActualizar.setText("Actualizar");
        panel4.add(btn_FActualizar, consulta(1, 3));
        btn_FEliminar = new JButton();
        btn_FEliminar.setText("Eliminar");
        panel4.add(btn_FEliminar, consulta(3, 3));
        btn_FLimpiar = new JButton();
        btn_FLimpiar.setText("Limpiar");
        panel4.add(btn_FLimpiar, consulta(4, 3));

        final JScrollPane scrollPane7 = new JScrollPane();
        panel4.add(scrollPane7, new GridConstraints(5, 0, 1, 4, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, new Dimension(452, 221), null, 0, false));
        tbl_FFacturas = new JTable();
        scrollPane7.setViewportView(tbl_FFacturas);

        final JLabel label20 = new JLabel();
        label20.setText("BUSCAR POR CLIENTE");
        panel4.add(label20, new GridConstraints(6, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_FBuscador = new JTextField();
        panel4.add(txt_FBuscador, new GridConstraints(6, 1, 1, 3, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JScrollPane scrollPane8 = new JScrollPane();
        panel4.add(scrollPane8, new GridConstraints(0, 4, 7, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        tbl_JPQLFactura = new JTextPane();
        scrollPane8.setViewportView(tbl_JPQLFactura);

        // 5. METODO DE PAGO (7x5)
        final JPanel panel5 = new JPanel();
        panel5.setLayout(new GridLayoutManager(7, 5, new Insets(0, 0, 0, 0), -1, -1));
        tabbedPane1.addTab("Metodo de Pago", panel5);

        final JLabel label24 = new JLabel();
        label24.setText("Seleccionar Factura");
        panel5.add(label24, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        cmb_MPFactura = new JComboBox();
        panel5.add(cmb_MPFactura, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));

        final JLabel label25 = new JLabel();
        label25.setText("Seleccionar Cliente");
        panel5.add(label25, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        cmb_MPCliente = new JComboBox();
        panel5.add(cmb_MPCliente, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));

        final JLabel label29 = new JLabel();
        label29.setText("Estado");
        panel5.add(label29, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        cmb_MPEstado = new JComboBox();
        panel5.add(cmb_MPEstado, new GridConstraints(2, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));

        final JLabel label26 = new JLabel();
        label26.setText("Pago");
        panel5.add(label26, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        cmb_MPPago = new JComboBox();
        panel5.add(cmb_MPPago, new GridConstraints(3, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));

        final JLabel label27 = new JLabel();
        label27.setText("Descripcion ");
        panel5.add(label27, new GridConstraints(4, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_MPDescripcion = new JTextField();
        panel5.add(txt_MPDescripcion, new GridConstraints(4, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        btn_MPTodos = new JButton();
        btn_MPTodos.setText("Todos los pagos");
        panel5.add(btn_MPTodos, consulta(0, 2));
        btn_MPEfectivo = new JButton();
        btn_MPEfectivo.setText("Pagos en efectivo");
        panel5.add(btn_MPEfectivo, consulta(1, 2));
        btn_MPTarjeta = new JButton();
        btn_MPTarjeta.setText("Pagos con tarjeta");
        panel5.add(btn_MPTarjeta, consulta(3, 2));
        btn_MPTransferencia = new JButton();
        btn_MPTransferencia.setText("Pagos por transferencia");
        panel5.add(btn_MPTransferencia, consulta(4, 2));

        btn_MPGuardar = new JButton();
        btn_MPGuardar.setText("Guardar");
        panel5.add(btn_MPGuardar, consulta(0, 3));
        btn_MPActualizar = new JButton();
        btn_MPActualizar.setText("Actualizar");
        panel5.add(btn_MPActualizar, consulta(1, 3));
        btn_MPEliminar = new JButton();
        btn_MPEliminar.setText("Eliminar");
        panel5.add(btn_MPEliminar, consulta(3, 3));
        btn_MPLimpiar = new JButton();
        btn_MPLimpiar.setText("Limpiar");
        panel5.add(btn_MPLimpiar, consulta(4, 3));

        final JScrollPane scrollPane9 = new JScrollPane();
        panel5.add(scrollPane9, new GridConstraints(5, 0, 1, 4, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, new Dimension(452, 221), null, 0, false));
        tbl_MPMetodoDePago = new JTable();
        scrollPane9.setViewportView(tbl_MPMetodoDePago);

        final JLabel label28 = new JLabel();
        label28.setText("Buscar por Pago");
        panel5.add(label28, new GridConstraints(6, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_MPBuscador = new JTextField();
        panel5.add(txt_MPBuscador, new GridConstraints(6, 1, 1, 3, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JScrollPane scrollPane10 = new JScrollPane();
        panel5.add(scrollPane10, new GridConstraints(0, 4, 7, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        tbl_JPQLMetodoDePago = new JTextPane();
        scrollPane10.setViewportView(tbl_JPQLMetodoDePago);

        // 6. DESCUENTOS (7x5)
        final JPanel panel6 = new JPanel();
        panel6.setLayout(new GridLayoutManager(7, 5, new Insets(0, 0, 0, 0), -1, -1));
        tabbedPane1.addTab("Descuentos", panel6);

        final JLabel label30 = new JLabel();
        label30.setText("Código");
        panel6.add(label30, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_BDCodigo = new JTextField();
        panel6.add(txt_BDCodigo, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label31 = new JLabel();
        label31.setText("Descripción");
        panel6.add(label31, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_BDDescripcion = new JTextField();
        panel6.add(txt_BDDescripcion, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label32 = new JLabel();
        label32.setText("Porcentaje");
        panel6.add(label32, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_BDPorcentaje = new JTextField();
        panel6.add(txt_BDPorcentaje, new GridConstraints(2, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label33 = new JLabel();
        label33.setText("Monto Mínimo");
        panel6.add(label33, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_BDMontoMinimo = new JTextField();
        panel6.add(txt_BDMontoMinimo, new GridConstraints(3, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label34 = new JLabel();
        label34.setText("Vigencia");
        panel6.add(label34, new GridConstraints(4, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_BDFechaVigencia = new JTextField();
        panel6.add(txt_BDFechaVigencia, new GridConstraints(4, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        btn_BDTodos = new JButton();
        btn_BDTodos.setText("Todos los descuentos");
        panel6.add(btn_BDTodos, consulta(0, 2));
        btn_BDActivos = new JButton();
        btn_BDActivos.setText("Descuentos activos");
        panel6.add(btn_BDActivos, consulta(1, 2));
        btn_BDMayorPorcentaje = new JButton();
        btn_BDMayorPorcentaje.setText("Mayor y Minimo porcentaje");
        panel6.add(btn_BDMayorPorcentaje, consulta(3, 2));
        btn_BDVigentes = new JButton();
        btn_BDVigentes.setText("Descuentos vigentes");
        panel6.add(btn_BDVigentes, consulta(4, 2));

        btn_BDGuardar = new JButton();
        btn_BDGuardar.setText("Guardar");
        panel6.add(btn_BDGuardar, consulta(0, 3));
        btn_BDActualizar = new JButton();
        btn_BDActualizar.setText("Actualizar");
        panel6.add(btn_BDActualizar, consulta(1, 3));
        btn_BDEliminar = new JButton();
        btn_BDEliminar.setText("Eliminar");
        panel6.add(btn_BDEliminar, consulta(3, 3));
        btn_BDLimpiar = new JButton();
        btn_BDLimpiar.setText("Limpiar");
        panel6.add(btn_BDLimpiar, consulta(4, 3));

        final JScrollPane scrollPane11 = new JScrollPane();
        panel6.add(scrollPane11, new GridConstraints(5, 0, 1, 4, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, new Dimension(452, 221), null, 0, false));
        tbl_BDTabla = new JTable();
        scrollPane11.setViewportView(tbl_BDTabla);

        final JLabel label35 = new JLabel();
        label35.setText("Buscar Descuento");
        panel6.add(label35, new GridConstraints(6, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_BDBuscador = new JTextField();
        panel6.add(txt_BDBuscador, new GridConstraints(6, 1, 1, 3, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JScrollPane scrollPane12 = new JScrollPane();
        panel6.add(scrollPane12, new GridConstraints(0, 4, 7, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        tbl_JPQLBD = new JTextPane();
        scrollPane12.setViewportView(tbl_JPQLBD);

        // 7. COMPRA (7x5)
        final JPanel panel7 = new JPanel();
        panel7.setLayout(new GridLayoutManager(7, 5, new Insets(0, 0, 0, 0), -1, -1));
        tabbedPane1.addTab("Compra", panel7);

        final JLabel label36 = new JLabel();
        label36.setText("Seleccionar Proveedor");
        panel7.add(label36, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        cmb_COProveedor = new JComboBox();
        panel7.add(cmb_COProveedor, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));

        final JLabel label37 = new JLabel();
        label37.setText("Seleccionar Sucursal");
        panel7.add(label37, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        cmb_COSucursal = new JComboBox();
        panel7.add(cmb_COSucursal, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));

        final JLabel label38 = new JLabel();
        label38.setText("Número");
        panel7.add(label38, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_CONumero = new JTextField();
        panel7.add(txt_CONumero, new GridConstraints(2, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label39 = new JLabel();
        label39.setText("Fecha");
        panel7.add(label39, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_COFecha = new JTextField();
        panel7.add(txt_COFecha, new GridConstraints(3, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label40 = new JLabel();
        label40.setText("Total");
        panel7.add(label40, new GridConstraints(4, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_COTotal = new JTextField();
        panel7.add(txt_COTotal, new GridConstraints(4, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        btn_COTodas = new JButton();
        btn_COTodas.setText("Todas las compras");
        panel7.add(btn_COTodas, consulta(0, 2));
        btn_CORecibidas = new JButton();
        btn_CORecibidas.setText("Compras recibidas");
        panel7.add(btn_CORecibidas, consulta(1, 2));
        btn_COMayorTotal = new JButton();
        btn_COMayorTotal.setText("Mayor y Minimo Compra");
        panel7.add(btn_COMayorTotal, consulta(3, 2));
        btn_COPorProveedor = new JButton();
        btn_COPorProveedor.setText("Por proveedor");
        panel7.add(btn_COPorProveedor, consulta(4, 2));

        btn_COGuardar = new JButton();
        btn_COGuardar.setText("Guardar");
        panel7.add(btn_COGuardar, consulta(0, 3));
        btn_COActualizar = new JButton();
        btn_COActualizar.setText("Actualizar");
        panel7.add(btn_COActualizar, consulta(1, 3));
        btn_COEliminar = new JButton();
        btn_COEliminar.setText("Eliminar");
        panel7.add(btn_COEliminar, consulta(3, 3));
        btn_COLimpiar = new JButton();
        btn_COLimpiar.setText("Limpiar");
        panel7.add(btn_COLimpiar, consulta(4, 3));

        final JScrollPane scrollPane13 = new JScrollPane();
        panel7.add(scrollPane13, new GridConstraints(5, 0, 1, 4, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, new Dimension(452, 221), null, 0, false));
        tbl_COTabla = new JTable();
        scrollPane13.setViewportView(tbl_COTabla);

        final JLabel label41 = new JLabel();
        label41.setText("Buscar Compra");
        panel7.add(label41, new GridConstraints(6, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_COBuscador = new JTextField();
        panel7.add(txt_COBuscador, new GridConstraints(6, 1, 1, 3, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JScrollPane scrollPane14 = new JScrollPane();
        panel7.add(scrollPane14, new GridConstraints(0, 4, 7, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        tbl_JPQLCO = new JTextPane();
        scrollPane14.setViewportView(tbl_JPQLCO);

        // 8. COTIZACIÓN (7x5)
        final JPanel panel8 = new JPanel();
        panel8.setLayout(new GridLayoutManager(7, 5, new Insets(0, 0, 0, 0), -1, -1));
        tabbedPane1.addTab("Cotización", panel8);

        final JLabel label42 = new JLabel();
        label42.setText("Seleccionar Cliente");
        panel8.add(label42, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        cmb_CTCliente = new JComboBox();
        panel8.add(cmb_CTCliente, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));

        final JLabel label43 = new JLabel();
        label43.setText("Número");
        panel8.add(label43, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_CTNumero = new JTextField();
        panel8.add(txt_CTNumero, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label44 = new JLabel();
        label44.setText("Fecha");
        panel8.add(label44, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_CTFecha = new JTextField();
        panel8.add(txt_CTFecha, new GridConstraints(2, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label45 = new JLabel();
        label45.setText("Total");
        panel8.add(label45, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_CTTotal = new JTextField();
        panel8.add(txt_CTTotal, new GridConstraints(3, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label46 = new JLabel();
        label46.setText("Validez (días)");
        panel8.add(label46, new GridConstraints(4, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_CTValidez = new JTextField();
        panel8.add(txt_CTValidez, new GridConstraints(4, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        btn_CTTodas = new JButton();
        btn_CTTodas.setText("Todas las cotizaciones");
        panel8.add(btn_CTTodas, consulta(0, 2));
        btn_CTVigentes = new JButton();
        btn_CTVigentes.setText("Cotizaciones vigentes");
        panel8.add(btn_CTVigentes, consulta(1, 2));
        btn_CTMayorTotal = new JButton();
        btn_CTMayorTotal.setText("Mayor cotización");
        panel8.add(btn_CTMayorTotal, consulta(3, 2));
        btn_CTPorCliente = new JButton();
        btn_CTPorCliente.setText("Por cliente");
        panel8.add(btn_CTPorCliente, consulta(4, 2));

        btn_CTGuardar = new JButton();
        btn_CTGuardar.setText("Guardar");
        panel8.add(btn_CTGuardar, consulta(0, 3));
        btn_CTActualizar = new JButton();
        btn_CTActualizar.setText("Actualizar");
        panel8.add(btn_CTActualizar, consulta(1, 3));
        btn_CTEliminar = new JButton();
        btn_CTEliminar.setText("Eliminar");
        panel8.add(btn_CTEliminar, consulta(3, 3));
        btn_CTLimpiar = new JButton();
        btn_CTLimpiar.setText("Limpiar");
        panel8.add(btn_CTLimpiar, consulta(4, 3));

        final JScrollPane scrollPane15 = new JScrollPane();
        panel8.add(scrollPane15, new GridConstraints(5, 0, 1, 4, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, new Dimension(452, 221), null, 0, false));
        tbl_CTTabla = new JTable();
        scrollPane15.setViewportView(tbl_CTTabla);

        final JLabel label47 = new JLabel();
        label47.setText("Buscar Cotización");
        panel8.add(label47, new GridConstraints(6, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_CTBuscador = new JTextField();
        panel8.add(txt_CTBuscador, new GridConstraints(6, 1, 1, 3, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JScrollPane scrollPane16 = new JScrollPane();
        panel8.add(scrollPane16, new GridConstraints(0, 4, 7, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        tbl_JPQLCT = new JTextPane();
        scrollPane16.setViewportView(tbl_JPQLCT);

        // 9. EMPLEADO (7x5)
        final JPanel panel9 = new JPanel();
        panel9.setLayout(new GridLayoutManager(7, 5, new Insets(0, 0, 0, 0), -1, -1));
        tabbedPane1.addTab("Empleado", panel9);

        final JLabel label48 = new JLabel();
        label48.setText("Seleccionar Sucursal");
        panel9.add(label48, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        cmb_EMSucursal = new JComboBox();
        panel9.add(cmb_EMSucursal, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));

        final JLabel label49 = new JLabel();
        label49.setText("Nombre");
        panel9.add(label49, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_EMNombre = new JTextField();
        panel9.add(txt_EMNombre, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label50 = new JLabel();
        label50.setText("Apellido");
        panel9.add(label50, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_EMApellido = new JTextField();
        panel9.add(txt_EMApellido, new GridConstraints(2, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label51 = new JLabel();
        label51.setText("Cédula");
        panel9.add(label51, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_EMCedula = new JTextField();
        panel9.add(txt_EMCedula, new GridConstraints(3, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label52 = new JLabel();
        label52.setText("Cargo");
        panel9.add(label52, new GridConstraints(4, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_EMCargo = new JTextField();
        panel9.add(txt_EMCargo, new GridConstraints(4, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label53 = new JLabel();
        label53.setText("Salario");
        txt_EMSalario = new JTextField();

        btn_EMTodos = new JButton();
        btn_EMTodos.setText("Todos los empleados");
        panel9.add(btn_EMTodos, consulta(0, 2));
        btn_EMActivos = new JButton();
        btn_EMActivos.setText("Empleados activos");
        panel9.add(btn_EMActivos, consulta(1, 2));
        btn_EMPorCargo = new JButton();
        btn_EMPorCargo.setText("Por cargo");
        panel9.add(btn_EMPorCargo, consulta(3, 2));
        btn_EMMayorSalario = new JButton();
        btn_EMMayorSalario.setText("Mayor salario");
        panel9.add(btn_EMMayorSalario, consulta(4, 2));

        btn_EMGuardar = new JButton();
        btn_EMGuardar.setText("Guardar");
        panel9.add(btn_EMGuardar, consulta(0, 3));
        btn_EMActualizar = new JButton();
        btn_EMActualizar.setText("Actualizar");
        panel9.add(btn_EMActualizar, consulta(1, 3));
        btn_EMEliminar = new JButton();
        btn_EMEliminar.setText("Eliminar");
        panel9.add(btn_EMEliminar, consulta(3, 3));
        btn_EMLimpiar = new JButton();
        btn_EMLimpiar.setText("Limpiar");
        panel9.add(btn_EMLimpiar, consulta(4, 3));

        final JScrollPane scrollPane17 = new JScrollPane();
        panel9.add(scrollPane17, new GridConstraints(5, 0, 1, 4, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, new Dimension(452, 221), null, 0, false));
        tbl_EMTabla = new JTable();
        scrollPane17.setViewportView(tbl_EMTabla);

        final JLabel label54 = new JLabel();
        label54.setText("Buscar Empleado");
        panel9.add(label54, new GridConstraints(6, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_EMBuscador = new JTextField();
        panel9.add(txt_EMBuscador, new GridConstraints(6, 1, 1, 3, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JScrollPane scrollPane18 = new JScrollPane();
        panel9.add(scrollPane18, new GridConstraints(0, 4, 7, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        tbl_JPQLEM = new JTextPane();
        scrollPane18.setViewportView(tbl_JPQLEM);

        // 10. GARANTIA (7x5)
        final JPanel panel10 = new JPanel();
        panel10.setLayout(new GridLayoutManager(7, 5, new Insets(0, 0, 0, 0), -1, -1));
        tabbedPane1.addTab("Garantia", panel10);

        final JLabel label55 = new JLabel();
        label55.setText("Seleccionar Producto");
        panel10.add(label55, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        cmb_GAProducto = new JComboBox();
        panel10.add(cmb_GAProducto, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));

        final JLabel label56 = new JLabel();
        label56.setText("Código");
        panel10.add(label56, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_GACodigo = new JTextField();
        panel10.add(txt_GACodigo, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label57 = new JLabel();
        label57.setText("Descripción");
        panel10.add(label57, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_GADescripcion = new JTextField();
        panel10.add(txt_GADescripcion, new GridConstraints(2, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label58 = new JLabel();
        label58.setText("Meses Cobertura");
        panel10.add(label58, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_GAMeses = new JTextField();
        panel10.add(txt_GAMeses, new GridConstraints(3, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label59 = new JLabel();
        label59.setText("Tipo");
        panel10.add(label59, new GridConstraints(4, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_GATipo = new JTextField();
        panel10.add(txt_GATipo, new GridConstraints(4, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        btn_GATodas = new JButton();
        btn_GATodas.setText("Todas las garantías");
        panel10.add(btn_GATodas, consulta(0, 2));
        btn_GAActivas = new JButton();
        btn_GAActivas.setText("Garantías activas");
        panel10.add(btn_GAActivas, consulta(1, 2));
        btn_GAFabrica = new JButton();
        btn_GAFabrica.setText("De fábrica");
        panel10.add(btn_GAFabrica, consulta(3, 2));
        btn_GAMayorCobertura = new JButton();
        btn_GAMayorCobertura.setText("Mayor cobertura");
        panel10.add(btn_GAMayorCobertura, consulta(4, 2));

        btn_GAGuardar = new JButton();
        btn_GAGuardar.setText("Guardar");
        panel10.add(btn_GAGuardar, consulta(0, 3));
        btn_GAActualizar = new JButton();
        btn_GAActualizar.setText("Actualizar");
        panel10.add(btn_GAActualizar, consulta(1, 3));
        btn_GAEliminar = new JButton();
        btn_GAEliminar.setText("Eliminar");
        panel10.add(btn_GAEliminar, consulta(3, 3));
        btn_GALimpiar = new JButton();
        btn_GALimpiar.setText("Limpiar");
        panel10.add(btn_GALimpiar, consulta(4, 3));

        final JScrollPane scrollPane19 = new JScrollPane();
        panel10.add(scrollPane19, new GridConstraints(5, 0, 1, 4, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, new Dimension(452, 221), null, 0, false));
        tbl_GATabla = new JTable();
        scrollPane19.setViewportView(tbl_GATabla);

        final JLabel label60 = new JLabel();
        label60.setText("Buscar Garantía");
        panel10.add(label60, new GridConstraints(6, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_GABuscador = new JTextField();
        panel10.add(txt_GABuscador, new GridConstraints(6, 1, 1, 3, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JScrollPane scrollPane20 = new JScrollPane();
        panel10.add(scrollPane20, new GridConstraints(0, 4, 7, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        tbl_JPQLGA = new JTextPane();
        scrollPane20.setViewportView(tbl_JPQLGA);

        // 11. METODO DE ENVIO (7x5)
        final JPanel panel11 = new JPanel();
        panel11.setLayout(new GridLayoutManager(7, 5, new Insets(0, 0, 0, 0), -1, -1));
        tabbedPane1.addTab("Metodo de Envio", panel11);

        final JLabel label61 = new JLabel();
        label61.setText("Nombre");
        panel11.add(label61, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_MENombre = new JTextField();
        panel11.add(txt_MENombre, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label62 = new JLabel();
        label62.setText("Descripción");
        panel11.add(label62, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_MEDescripcion = new JTextField();
        panel11.add(txt_MEDescripcion, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label63 = new JLabel();
        label63.setText("Costo Base");
        panel11.add(label63, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_MECosto = new JTextField();
        panel11.add(txt_MECosto, new GridConstraints(2, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label64 = new JLabel();
        label64.setText("Tiempo Entrega");
        panel11.add(label64, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_METiempoEntrega = new JTextField();
        panel11.add(txt_METiempoEntrega, new GridConstraints(3, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label65 = new JLabel();
        label65.setText("Estado");
        panel11.add(label65, new GridConstraints(4, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_MEEstado = new JTextField();
        panel11.add(txt_MEEstado, new GridConstraints(4, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        btn_METodos = new JButton();
        btn_METodos.setText("Todos los envíos");
        panel11.add(btn_METodos, consulta(0, 2));
        btn_MEActivos = new JButton();
        btn_MEActivos.setText("Envíos activos");
        panel11.add(btn_MEActivos, consulta(1, 2));
        btn_MEGratuitos = new JButton();
        btn_MEGratuitos.setText("Envíos gratuitos");
        panel11.add(btn_MEGratuitos, consulta(3, 2));
        btn_MEMenorCosto = new JButton();
        btn_MEMenorCosto.setText("Menor costo");
        panel11.add(btn_MEMenorCosto, consulta(4, 2));

        btn_MEGuardar = new JButton();
        btn_MEGuardar.setText("Guardar");
        panel11.add(btn_MEGuardar, consulta(0, 3));
        btn_MEActualizar = new JButton();
        btn_MEActualizar.setText("Actualizar");
        panel11.add(btn_MEActualizar, consulta(1, 3));
        btn_MEEliminar = new JButton();
        btn_MEEliminar.setText("Eliminar");
        panel11.add(btn_MEEliminar, consulta(3, 3));
        btn_MELimpiar = new JButton();
        btn_MELimpiar.setText("Limpiar");
        panel11.add(btn_MELimpiar, consulta(4, 3));

        final JScrollPane scrollPane21 = new JScrollPane();
        panel11.add(scrollPane21, new GridConstraints(5, 0, 1, 4, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, new Dimension(452, 221), null, 0, false));
        tbl_METabla = new JTable();
        scrollPane21.setViewportView(tbl_METabla);

        final JLabel label66 = new JLabel();
        label66.setText("Buscar Envío");
        panel11.add(label66, new GridConstraints(6, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_MEBuscador = new JTextField();
        panel11.add(txt_MEBuscador, new GridConstraints(6, 1, 1, 3, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JScrollPane scrollPane22 = new JScrollPane();
        panel11.add(scrollPane22, new GridConstraints(0, 4, 7, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        tbl_JPQLME = new JTextPane();
        scrollPane22.setViewportView(tbl_JPQLME);

        // 12. PROVEEDOR (7x5)
        final JPanel panel12 = new JPanel();
        panel12.setLayout(new GridLayoutManager(7, 5, new Insets(0, 0, 0, 0), -1, -1));
        tabbedPane1.addTab("Proveedor", panel12);

        final JLabel label67 = new JLabel();
        label67.setText("RUC");
        panel12.add(label67, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_PVRuc = new JTextField();
        panel12.add(txt_PVRuc, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label68 = new JLabel();
        label68.setText("Nombre");
        panel12.add(label68, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_PVNombre = new JTextField();
        panel12.add(txt_PVNombre, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label69 = new JLabel();
        label69.setText("Teléfono");
        panel12.add(label69, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_PVTelefono = new JTextField();
        panel12.add(txt_PVTelefono, new GridConstraints(2, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label70 = new JLabel();
        label70.setText("Correo");
        panel12.add(label70, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_PVCorreo = new JTextField();
        panel12.add(txt_PVCorreo, new GridConstraints(3, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label71 = new JLabel();
        label71.setText("Dirección");
        panel12.add(label71, new GridConstraints(4, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_PVDireccion = new JTextField();
        panel12.add(txt_PVDireccion, new GridConstraints(4, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        btn_PVTodos = new JButton();
        btn_PVTodos.setText("Todos los proveedores");
        panel12.add(btn_PVTodos, consulta(0, 2));
        btn_PVActivos = new JButton();
        btn_PVActivos.setText("Proveedores activos");
        panel12.add(btn_PVActivos, consulta(1, 2));
        btn_PVConCompras = new JButton();
        btn_PVConCompras.setText("Con compras");
        panel12.add(btn_PVConCompras, consulta(3, 2));
        btn_PVPorCiudad = new JButton();
        btn_PVPorCiudad.setText("Por ciudad");
        panel12.add(btn_PVPorCiudad, consulta(4, 2));

        btn_PVGuardar = new JButton();
        btn_PVGuardar.setText("Guardar");
        panel12.add(btn_PVGuardar, consulta(0, 3));
        btn_PVActualizar = new JButton();
        btn_PVActualizar.setText("Actualizar");
        panel12.add(btn_PVActualizar, consulta(1, 3));
        btn_PVEliminar = new JButton();
        btn_PVEliminar.setText("Eliminar");
        panel12.add(btn_PVEliminar, consulta(3, 3));
        btn_PVLimpiar = new JButton();
        btn_PVLimpiar.setText("Limpiar");
        panel12.add(btn_PVLimpiar, consulta(4, 3));

        final JScrollPane scrollPane23 = new JScrollPane();
        panel12.add(scrollPane23, new GridConstraints(5, 0, 1, 4, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, new Dimension(452, 221), null, 0, false));
        tbl_PVTabla = new JTable();
        scrollPane23.setViewportView(tbl_PVTabla);

        final JLabel label72 = new JLabel();
        label72.setText("Buscar Proveedor");
        panel12.add(label72, new GridConstraints(6, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_PVBuscador = new JTextField();
        panel12.add(txt_PVBuscador, new GridConstraints(6, 1, 1, 3, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JScrollPane scrollPane24 = new JScrollPane();
        panel12.add(scrollPane24, new GridConstraints(0, 4, 7, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        tbl_JPQLPV = new JTextPane();
        scrollPane24.setViewportView(tbl_JPQLPV);

        // 13. ROL (7x5)
        final JPanel panel13 = new JPanel();
        panel13.setLayout(new GridLayoutManager(7, 5, new Insets(0, 0, 0, 0), -1, -1));
        tabbedPane1.addTab("Rol", panel13);

        final JLabel label73 = new JLabel();
        label73.setText("Nombre");
        panel13.add(label73, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_RLNombre = new JTextField();
        panel13.add(txt_RLNombre, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label74 = new JLabel();
        label74.setText("Descripción");
        panel13.add(label74, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_RLDescripcion = new JTextField();
        panel13.add(txt_RLDescripcion, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label75 = new JLabel();
        label75.setText("Nivel Acceso");
        panel13.add(label75, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_RLNivelAcceso = new JTextField();
        panel13.add(txt_RLNivelAcceso, new GridConstraints(2, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label76 = new JLabel();
        label76.setText("Permisos");
        panel13.add(label76, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_RLPermisos = new JTextField();
        panel13.add(txt_RLPermisos, new GridConstraints(3, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label77 = new JLabel();
        label77.setText("Estado");
        panel13.add(label77, new GridConstraints(4, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_RLEstado = new JTextField();
        panel13.add(txt_RLEstado, new GridConstraints(4, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        btn_RLTodos = new JButton();
        btn_RLTodos.setText("Todos los roles");
        panel13.add(btn_RLTodos, consulta(0, 2));
        btn_RLActivos = new JButton();
        btn_RLActivos.setText("Roles activos");
        panel13.add(btn_RLActivos, consulta(1, 2));
        btn_RLConUsuarios = new JButton();
        btn_RLConUsuarios.setText("Roles con usuarios");
        panel13.add(btn_RLConUsuarios, consulta(3, 2));
        btn_RLAdministrativos = new JButton();
        btn_RLAdministrativos.setText("Administrativos");
        panel13.add(btn_RLAdministrativos, consulta(4, 2));

        btn_RLGuardar = new JButton();
        btn_RLGuardar.setText("Guardar");
        panel13.add(btn_RLGuardar, consulta(0, 3));
        btn_RLActualizar = new JButton();
        btn_RLActualizar.setText("Actualizar");
        panel13.add(btn_RLActualizar, consulta(1, 3));
        btn_RLEliminar = new JButton();
        btn_RLEliminar.setText("Eliminar");
        panel13.add(btn_RLEliminar, consulta(3, 3));
        btn_RLLimpiar = new JButton();
        btn_RLLimpiar.setText("Limpiar");
        panel13.add(btn_RLLimpiar, consulta(4, 3));

        final JScrollPane scrollPane25 = new JScrollPane();
        panel13.add(scrollPane25, new GridConstraints(5, 0, 1, 4, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, new Dimension(452, 221), null, 0, false));
        tbl_RLTabla = new JTable();
        scrollPane25.setViewportView(tbl_RLTabla);

        final JLabel label78 = new JLabel();
        label78.setText("Buscar Rol");
        panel13.add(label78, new GridConstraints(6, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_RLBuscador = new JTextField();
        panel13.add(txt_RLBuscador, new GridConstraints(6, 1, 1, 3, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JScrollPane scrollPane26 = new JScrollPane();
        panel13.add(scrollPane26, new GridConstraints(0, 4, 7, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        tbl_JPQLRL = new JTextPane();
        scrollPane26.setViewportView(tbl_JPQLRL);

        // 14. SUCURSAL (7x5)
        final JPanel panel14 = new JPanel();
        panel14.setLayout(new GridLayoutManager(7, 5, new Insets(0, 0, 0, 0), -1, -1));
        tabbedPane1.addTab("Sucursal", panel14);

        final JLabel label79 = new JLabel();
        label79.setText("Nombre");
        panel14.add(label79, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_SCNombre = new JTextField();
        panel14.add(txt_SCNombre, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label80 = new JLabel();
        label80.setText("Ciudad");
        panel14.add(label80, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_SCCiudad = new JTextField();
        panel14.add(txt_SCCiudad, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label81 = new JLabel();
        label81.setText("Dirección");
        panel14.add(label81, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_SCDireccion = new JTextField();
        panel14.add(txt_SCDireccion, new GridConstraints(2, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label82 = new JLabel();
        label82.setText("Teléfono");
        panel14.add(label82, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_SCTelefono = new JTextField();
        panel14.add(txt_SCTelefono, new GridConstraints(3, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label83 = new JLabel();
        label83.setText("Estado");
        panel14.add(label83, new GridConstraints(4, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_SCEstado = new JTextField();
        panel14.add(txt_SCEstado, new GridConstraints(4, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        btn_SCTodas = new JButton();
        btn_SCTodas.setText("Todas las sucursales");
        panel14.add(btn_SCTodas, consulta(0, 2));
        btn_SCActivas = new JButton();
        btn_SCActivas.setText("Sucursales activas");
        panel14.add(btn_SCActivas, consulta(1, 2));
        btn_SCPorCiudad = new JButton();
        btn_SCPorCiudad.setText("Por ciudad");
        panel14.add(btn_SCPorCiudad, consulta(3, 2));
        btn_SCConEmpleados = new JButton();
        btn_SCConEmpleados.setText("Con empleados");
        panel14.add(btn_SCConEmpleados, consulta(4, 2));

        btn_SCGuardar = new JButton();
        btn_SCGuardar.setText("Guardar");
        panel14.add(btn_SCGuardar, consulta(0, 3));
        btn_SCActualizar = new JButton();
        btn_SCActualizar.setText("Actualizar");
        panel14.add(btn_SCActualizar, consulta(1, 3));
        btn_SCEliminar = new JButton();
        btn_SCEliminar.setText("Eliminar");
        panel14.add(btn_SCEliminar, consulta(3, 3));
        btn_SCLimpiar = new JButton();
        btn_SCLimpiar.setText("Limpiar");
        panel14.add(btn_SCLimpiar, consulta(4, 3));

        final JScrollPane scrollPane27 = new JScrollPane();
        panel14.add(scrollPane27, new GridConstraints(5, 0, 1, 4, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, new Dimension(452, 221), null, 0, false));
        tbl_SCTabla = new JTable();
        scrollPane27.setViewportView(tbl_SCTabla);

        final JLabel label84 = new JLabel();
        label84.setText("Buscar Sucursal");
        panel14.add(label84, new GridConstraints(6, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_SCBuscador = new JTextField();
        panel14.add(txt_SCBuscador, new GridConstraints(6, 1, 1, 3, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JScrollPane scrollPane28 = new JScrollPane();
        panel14.add(scrollPane28, new GridConstraints(0, 4, 7, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        tbl_JPQLSC = new JTextPane();
        scrollPane28.setViewportView(tbl_JPQLSC);

        // 15. USUARIO (7x5)
        final JPanel panel15 = new JPanel();
        panel15.setLayout(new GridLayoutManager(7, 5, new Insets(0, 0, 0, 0), -1, -1));
        tabbedPane1.addTab("Usuario", panel15);

        final JLabel label85 = new JLabel();
        label85.setText("Seleccionar Rol");
        panel15.add(label85, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        cmb_USRol = new JComboBox();
        panel15.add(cmb_USRol, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));

        final JLabel label86 = new JLabel();
        label86.setText("Seleccionar Empleado");
        panel15.add(label86, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        cmb_USEmpleado = new JComboBox();
        panel15.add(cmb_USEmpleado, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));

        final JLabel label87 = new JLabel();
        label87.setText("Usuario");
        panel15.add(label87, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_USUsername = new JTextField();
        panel15.add(txt_USUsername, new GridConstraints(2, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label88 = new JLabel();
        label88.setText("Contraseña");
        panel15.add(label88, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_USPassword = new JTextField();
        panel15.add(txt_USPassword, new GridConstraints(3, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JLabel label89 = new JLabel();
        label89.setText("Correo");
        panel15.add(label89, new GridConstraints(4, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_USEmail = new JTextField();
        panel15.add(txt_USEmail, new GridConstraints(4, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        btn_USTodos = new JButton();
        btn_USTodos.setText("Todos los usuarios");
        panel15.add(btn_USTodos, consulta(0, 2));
        btn_USActivos = new JButton();
        btn_USActivos.setText("Usuarios activos");
        panel15.add(btn_USActivos, consulta(1, 2));
        btn_USPorRol = new JButton();
        btn_USPorRol.setText("Por rol");
        panel15.add(btn_USPorRol, consulta(3, 2));
        btn_USConEmpleado = new JButton();
        btn_USConEmpleado.setText("Con empleado");
        panel15.add(btn_USConEmpleado, consulta(4, 2));

        btn_USGuardar = new JButton();
        btn_USGuardar.setText("Guardar");
        panel15.add(btn_USGuardar, consulta(0, 3));
        btn_USActualizar = new JButton();
        btn_USActualizar.setText("Actualizar");
        panel15.add(btn_USActualizar, consulta(1, 3));
        btn_USEliminar = new JButton();
        btn_USEliminar.setText("Eliminar");
        panel15.add(btn_USEliminar, consulta(3, 3));
        btn_USLimpiar = new JButton();
        btn_USLimpiar.setText("Limpiar");
        panel15.add(btn_USLimpiar, consulta(4, 3));

        final JScrollPane scrollPane29 = new JScrollPane();
        panel15.add(scrollPane29, new GridConstraints(5, 0, 1, 4, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, new Dimension(452, 221), null, 0, false));
        tbl_USTabla = new JTable();
        scrollPane29.setViewportView(tbl_USTabla);

        final JLabel label90 = new JLabel();
        label90.setText("Buscar Usuario");
        panel15.add(label90, new GridConstraints(6, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txt_USBuscador = new JTextField();
        panel15.add(txt_USBuscador, new GridConstraints(6, 1, 1, 3, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));

        final JScrollPane scrollPane30 = new JScrollPane();
        panel15.add(scrollPane30, new GridConstraints(0, 4, 7, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        tbl_JPQLUS = new JTextPane();
        scrollPane30.setViewportView(tbl_JPQLUS);
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return PanelPrincipal;
    }

    private GridConstraints consulta(int fila, int columna) {
        return new GridConstraints(fila, columna, 1, 1, GridConstraints.ANCHOR_CENTER,
                GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK
                | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED,
                null, null, null, 0, false);
    }
}