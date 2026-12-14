/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package proyectoprogra2.gui;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import proyectoprogra2.Cliente;
import proyectoprogra2.LineaRepuesto;
import proyectoprogra2.OrdenServicio;
import proyectoprogra2.Repuesto;
import proyectoprogra2.Servicio;
import proyectoprogra2.Tecnico;
import proyectoprogra2.Vehiculo;
import proyectoprogra2.dao.ClienteDAO;
import proyectoprogra2.dao.OrdenDAO;
import proyectoprogra2.dao.RepuestoDAO;
import proyectoprogra2.dao.ServicioDAO;
import proyectoprogra2.dao.TecnicoDAO;
import proyectoprogra2.dao.VehiculoDAO;

/**
 *
 * @author Joshua
 */
public class FrmOrden extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmOrden.class.getName());

    private final OrdenDAO dao = new OrdenDAO();
    private final ClienteDAO clienteDao = new ClienteDAO();
    private final VehiculoDAO vehiculoDao = new VehiculoDAO();
    private final TecnicoDAO tecnicoDao = new TecnicoDAO();
    private final ServicioDAO servicioDao = new ServicioDAO();
    private final RepuestoDAO repuestoDao = new RepuestoDAO();
    private final ArrayList<OrdenServicio> ordenes = new ArrayList<>();
    private final ArrayList<Cliente> clientes = new ArrayList<>();
    private final ArrayList<Vehiculo> todosVehiculos = new ArrayList<>();
    private final ArrayList<Vehiculo> vehiculosCliente = new ArrayList<>();
    private final ArrayList<Tecnico> tecnicos = new ArrayList<>();
    private final ArrayList<Servicio> servicios = new ArrayList<>();
    private final ArrayList<Repuesto> repuestos = new ArrayList<>();
    private final javax.swing.JComboBox<String> cmbServicio = new javax.swing.JComboBox<>();
    private final javax.swing.JComboBox<String> cmbRepuesto = new javax.swing.JComboBox<>();
    private final javax.swing.JTextField txtCantidad = new javax.swing.JTextField("1");
    private final javax.swing.JButton btnAgregarServicio = new javax.swing.JButton("Agregar servicio");
    private final javax.swing.JButton btnAgregarRepuesto = new javax.swing.JButton("Agregar repuesto");
    private final javax.swing.JLabel lblTotal = new javax.swing.JLabel("Total: 0.0");
    private final javax.swing.JTable tblDetalle = new javax.swing.JTable();
    private DefaultTableModel modelo;
    private DefaultTableModel modeloDetalle;
    private OrdenServicio borrador;
    private int idSeleccionado = -1;

    public FrmOrden() {
        initComponents();
        armarPanelDetalle();

        cmbEstado.removeAllItems();
        cmbEstado.addItem("Recibida");
        cmbEstado.addItem("En proceso");
        cmbEstado.addItem("Terminada");
        cmbEstado.addItem("Pagada");

        modificarTablas();
        cargarCatalogos();
        cargarVehiculos();
        cargarTabla();
        limpiarFormulario();

        cmbCliente.addActionListener(e -> cargarVehiculos());
        btnAgregarServicio.addActionListener(e -> agregarServicio());
        btnAgregarRepuesto.addActionListener(e -> agregarRepuesto());
        btnGuardar.addActionListener(e -> guardarOrden());
        btnActualizar.addActionListener(e -> actualizarOrden());
        btnEliminar.addActionListener(e -> eliminarOrden());
        btnLimpiar.addActionListener(e -> limpiarFormulario());

        tblOrdenes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionarOrden();
            }
        });
    }

    private void armarPanelDetalle() {
        javax.swing.JPanel panel = new javax.swing.JPanel();
        panel.setLayout(new javax.swing.BoxLayout(panel, javax.swing.BoxLayout.Y_AXIS));
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setPreferredSize(new java.awt.Dimension(340, 600));

        javax.swing.JLabel titulo = new javax.swing.JLabel("Detalle de la orden");
        titulo.setFont(new java.awt.Font("Arial", 1, 16));

        javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(tblDetalle);
        scroll.setPreferredSize(new java.awt.Dimension(320, 260));

        lblTotal.setFont(new java.awt.Font("Arial", 1, 16));

        javax.swing.JComponent[] controles = {
            titulo,
            new javax.swing.JLabel("Servicio"), cmbServicio, btnAgregarServicio,
            new javax.swing.JLabel("Repuesto"), cmbRepuesto,
            new javax.swing.JLabel("Cantidad"), txtCantidad, btnAgregarRepuesto,
            scroll, lblTotal
        };
        for (javax.swing.JComponent c : controles) {
            c.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
            c.setMaximumSize(new java.awt.Dimension(320, c == scroll ? 260 : c.getPreferredSize().height));
            panel.add(c);
            panel.add(javax.swing.Box.createVerticalStrut(8));
        }

        java.awt.Container contenido = getContentPane();
        javax.swing.JPanel nuevo = new javax.swing.JPanel(new java.awt.BorderLayout());
        setContentPane(nuevo);
        nuevo.add(contenido, java.awt.BorderLayout.CENTER);
        nuevo.add(panel, java.awt.BorderLayout.EAST);
        pack();
        setLocationRelativeTo(null);
    }

    private void modificarTablas() {
        modelo = new DefaultTableModel(new Object[]{
            "Codigo", "Cliente", "Placa", "Tecnico", "Fecha", "Estado", "Total"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tblOrdenes.setModel(modelo);
        tblOrdenes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        modeloDetalle = new DefaultTableModel(new Object[]{
            "Tipo", "Codigo", "Nombre", "Cantidad", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tblDetalle.setModel(modeloDetalle);
    }

    private void cargarCatalogos() {
        clientes.clear();
        todosVehiculos.clear();
        tecnicos.clear();
        servicios.clear();
        repuestos.clear();
        cmbCliente.removeAllItems();
        cmbTecnico.removeAllItems();
        cmbServicio.removeAllItems();
        cmbRepuesto.removeAllItems();
        try {
            clientes.addAll(clienteDao.listar());
            todosVehiculos.addAll(vehiculoDao.listar());
            for (Tecnico t : tecnicoDao.listar()) {
                if (t.estaActivo()) {
                    tecnicos.add(t);
                }
            }
            for (Servicio s : servicioDao.listar()) {
                if (s.isEstado()) {
                    servicios.add(s);
                }
            }
            for (Repuesto r : repuestoDao.listar()) {
                if (r.isEstado()) {
                    repuestos.add(r);
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar datos: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        for (Cliente c : clientes) {
            cmbCliente.addItem(c.getIdentificacion() + " - " + c.getNombre());
        }
        for (Tecnico t : tecnicos) {
            cmbTecnico.addItem(t.getNombre() + " (" + t.getEspecialidad() + ")");
        }
        for (Servicio s : servicios) {
            cmbServicio.addItem(s.getCodigo() + " - " + s.getNombre() + " - " + s.getPrecio());
        }
        for (Repuesto r : repuestos) {
            cmbRepuesto.addItem(r.getCodigo() + " - " + r.getNombre() + " (" + r.getExistencia() + ")");
        }
    }

    private void cargarVehiculos() {
        vehiculosCliente.clear();
        cmbVehiculo.removeAllItems();
        int indice = cmbCliente.getSelectedIndex();
        if (indice < 0) {
            return;
        }
        String identificacion = clientes.get(indice).getIdentificacion();
        for (Vehiculo v : todosVehiculos) {
            if (v.getCliente().getIdentificacion().equals(identificacion)) {
                vehiculosCliente.add(v);
                cmbVehiculo.addItem(v.getPlaca() + " - " + v.getMarca() + " " + v.getModelo());
            }
        }
    }

    private void cargarTabla() {
        modelo.setRowCount(0);
        ordenes.clear();
        try {
            ordenes.addAll(dao.listar());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar ordenes: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        for (OrdenServicio o : ordenes) {
            modelo.addRow(new Object[]{
                o.getCodigo(),
                o.getNombreCliente(),
                o.getPlaca(),
                o.getNombreTecnico(),
                o.getFechaRecepcion(),
                o.getEstado(),
                o.getTotal()
            });
        }
    }

    private void mostrarDetalle(OrdenServicio orden) {
        modeloDetalle.setRowCount(0);
        for (Servicio s : orden.getServicios()) {
            modeloDetalle.addRow(new Object[]{
                "Servicio", s.getCodigo(), s.getNombre(), 1, s.getPrecio()
            });
        }
        for (LineaRepuesto linea : orden.getRepuestos()) {
            modeloDetalle.addRow(new Object[]{
                "Repuesto", linea.getRepuesto().getCodigo(), linea.getRepuesto().getNombre(),
                linea.getCantidad(), linea.getSubtotal()
            });
        }
        lblTotal.setText("Total: " + orden.calcularTotal());
    }

    private void limpiarFormulario() {
        idSeleccionado = -1;
        tblOrdenes.clearSelection();
        borrador = new OrdenServicio(0, "", "", "", "", 0, "", LocalDate.now(), "", "Recibida", 0);
        mostrarDetalle(borrador);
        txtCodigo.setText("");
        txtFecha.setText(LocalDate.now().toString());
        txtObservaciones.setText("");
        txtCantidad.setText("1");
        if (cmbCliente.getItemCount() > 0) {
            cmbCliente.setSelectedIndex(0);
        }
        if (cmbTecnico.getItemCount() > 0) {
            cmbTecnico.setSelectedIndex(0);
        }
        cmbEstado.setSelectedIndex(0);
        txtCodigo.requestFocus();
    }

    private boolean ordenNuevaActiva() {
        if (idSeleccionado != -1) {
            JOptionPane.showMessageDialog(this,
                    "Esta orden ya esta guardada. Presione Limpiar para crear una nueva.");
            return false;
        }
        return true;
    }

    private void agregarServicio() {
        if (!ordenNuevaActiva()) {
            return;
        }
        int indice = cmbServicio.getSelectedIndex();
        if (indice < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un servicio.");
            return;
        }
        Servicio s = servicios.get(indice);
        if (borrador.tieneServicio(s.getCodigo())) {
            JOptionPane.showMessageDialog(this, "Ese servicio ya esta en la orden.");
            return;
        }
        borrador.agregarServicio(s);
        mostrarDetalle(borrador);
    }

    private void agregarRepuesto() {
        if (!ordenNuevaActiva()) {
            return;
        }
        int indice = cmbRepuesto.getSelectedIndex();
        if (indice < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un repuesto.");
            return;
        }
        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser un numero entero.");
            return;
        }
        if (cantidad <= 0) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor a cero.");
            return;
        }
        Repuesto r = repuestos.get(indice);
        int yaAgregado = 0;
        for (LineaRepuesto linea : borrador.getRepuestos()) {
            if (linea.getRepuesto().getCodigo().equals(r.getCodigo())) {
                yaAgregado = linea.getCantidad();
            }
        }
        if (yaAgregado + cantidad > r.getExistencia()) {
            JOptionPane.showMessageDialog(this,
                    "No hay existencia suficiente. Disponible: " + r.getExistencia());
            return;
        }
        borrador.agregarRepuesto(r, cantidad);
        mostrarDetalle(borrador);
    }

    private void guardarOrden() {
        if (!ordenNuevaActiva()) {
            return;
        }

        String codigo = txtCodigo.getText().trim();
        String fechaTexto = txtFecha.getText().trim();

        if (codigo.isEmpty() || fechaTexto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete el codigo y la fecha.");
            return;
        }
        if (cmbCliente.getSelectedIndex() < 0 || cmbVehiculo.getSelectedIndex() < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente que tenga vehiculos.");
            return;
        }
        if (cmbTecnico.getSelectedIndex() < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un tecnico.");
            return;
        }
        if (borrador.getServicios().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Agregue al menos un servicio.");
            return;
        }

        LocalDate fecha;
        try {
            fecha = LocalDate.parse(fechaTexto);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "La fecha debe tener formato aaaa-mm-dd (ejemplo 2026-12-20).");
            return;
        }

        Cliente cliente = clientes.get(cmbCliente.getSelectedIndex());
        Vehiculo vehiculo = vehiculosCliente.get(cmbVehiculo.getSelectedIndex());
        Tecnico tecnico = tecnicos.get(cmbTecnico.getSelectedIndex());

        OrdenServicio orden = new OrdenServicio(0, codigo, cliente.getIdentificacion(), cliente.getNombre(),
                vehiculo.getPlaca(), tecnico.getIdTecnico(), tecnico.getNombre(), fecha,
                txtObservaciones.getText().trim(), cmbEstado.getSelectedItem().toString(), 0);
        for (Servicio s : borrador.getServicios()) {
            orden.agregarServicio(s);
        }
        for (LineaRepuesto linea : borrador.getRepuestos()) {
            orden.agregarRepuesto(linea.getRepuesto(), linea.getCantidad());
        }

        try {
            if (dao.existeCodigo(codigo)) {
                JOptionPane.showMessageDialog(this, "Ya existe una orden con ese codigo.");
                return;
            }
            dao.insertar(orden);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al guardar: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        cargarCatalogos();
        cargarVehiculos();
        cargarTabla();
        limpiarFormulario();

        JOptionPane.showMessageDialog(this, "Orden guardada.");
    }

    private void seleccionarOrden() {
        int fila = tblOrdenes.getSelectedRow();
        if (fila < 0 || fila >= ordenes.size()) {
            return;
        }
        OrdenServicio o = ordenes.get(fila);
        try {
            dao.cargarDetalle(o);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar el detalle: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        idSeleccionado = o.getIdOrden();
        txtCodigo.setText(o.getCodigo());
        txtFecha.setText(o.getFechaRecepcion().toString());
        txtObservaciones.setText(o.getObservaciones() == null ? "" : o.getObservaciones());
        cmbEstado.setSelectedItem(o.getEstado());

        for (int i = 0; i < clientes.size(); i++) {
            if (clientes.get(i).getIdentificacion().equals(o.getIdentificacion())) {
                cmbCliente.setSelectedIndex(i);
            }
        }
        for (int i = 0; i < vehiculosCliente.size(); i++) {
            if (vehiculosCliente.get(i).getPlaca().equals(o.getPlaca())) {
                cmbVehiculo.setSelectedIndex(i);
            }
        }
        for (int i = 0; i < tecnicos.size(); i++) {
            if (tecnicos.get(i).getIdTecnico() == o.getIdTecnico()) {
                cmbTecnico.setSelectedIndex(i);
            }
        }
        mostrarDetalle(o);
    }

    private void actualizarOrden() {
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una orden de la tabla.");
            return;
        }
        if (cmbCliente.getSelectedIndex() < 0 || cmbVehiculo.getSelectedIndex() < 0
                || cmbTecnico.getSelectedIndex() < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione cliente, vehiculo y tecnico.");
            return;
        }

        LocalDate fecha;
        try {
            fecha = LocalDate.parse(txtFecha.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "La fecha debe tener formato aaaa-mm-dd (ejemplo 2026-12-20).");
            return;
        }

        Cliente cliente = clientes.get(cmbCliente.getSelectedIndex());
        Vehiculo vehiculo = vehiculosCliente.get(cmbVehiculo.getSelectedIndex());
        Tecnico tecnico = tecnicos.get(cmbTecnico.getSelectedIndex());

        OrdenServicio orden = new OrdenServicio(idSeleccionado, txtCodigo.getText().trim(),
                cliente.getIdentificacion(), cliente.getNombre(), vehiculo.getPlaca(),
                tecnico.getIdTecnico(), tecnico.getNombre(), fecha,
                txtObservaciones.getText().trim(), cmbEstado.getSelectedItem().toString(), 0);

        try {
            dao.actualizar(orden);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al actualizar: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        cargarTabla();
        limpiarFormulario();

        JOptionPane.showMessageDialog(this, "Orden actualizada.");
    }

    private void eliminarOrden() {
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una orden de la tabla.");
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Eliminar la orden seleccionada?",
                "Confirmacion",
                JOptionPane.YES_NO_OPTION);

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            for (OrdenServicio o : ordenes) {
                if (o.getIdOrden() == idSeleccionado) {
                    dao.eliminar(o);
                }
            }
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 547) {
                JOptionPane.showMessageDialog(this,
                        "No se puede eliminar: la orden tiene pagos registrados.");
            } else {
                JOptionPane.showMessageDialog(this,
                        "Error al eliminar: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
            return;
        }

        cargarCatalogos();
        cargarVehiculos();
        cargarTabla();
        limpiarFormulario();

        JOptionPane.showMessageDialog(this, "Orden eliminada.");
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        lblTitulo = new javax.swing.JLabel();
        lblBienvenida = new javax.swing.JLabel();
        pnlDatos = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblOrdenes = new javax.swing.JTable();
        btnGuardar = new javax.swing.JButton();
        btnActualizar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();
        txtFecha = new javax.swing.JTextField();
        txtCodigo = new javax.swing.JTextField();
        txtObservaciones = new javax.swing.JTextField();
        cmbEstado = new javax.swing.JComboBox<>();
        cmbCliente = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        cmbVehiculo = new javax.swing.JComboBox<>();
        cmbTecnico = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/proyectoprogra2/gui/Iconos/Logo Taller Mecánico.jpg"))); // NOI18N

        lblTitulo.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N
        lblTitulo.setText("Sistema de Gestion de Taller Automotriz");

        lblBienvenida.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        lblBienvenida.setText("Ordenes de servicio");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(108, 108, 108)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(33, 33, 33)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitulo)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(165, 165, 165)
                        .addComponent(lblBienvenida)))
                .addContainerGap(170, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(19, 19, 19)
                        .addComponent(lblTitulo)
                        .addGap(18, 18, 18)
                        .addComponent(lblBienvenida)))
                .addContainerGap(15, Short.MAX_VALUE))
        );

        pnlDatos.setPreferredSize(new java.awt.Dimension(800, 650));

        jLabel2.setText("Fecha (aaaa-mm-dd)");

        jLabel4.setText("Codigo");

        jLabel5.setText("Observaciones");

        jLabel6.setText("Estado");

        jLabel8.setText("Tecnico");

        tblOrdenes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tblOrdenes);

        btnGuardar.setFont(new java.awt.Font("Arial", 2, 14)); // NOI18N
        btnGuardar.setForeground(new java.awt.Color(51, 51, 255));
        btnGuardar.setText("Guardar");

        btnActualizar.setFont(new java.awt.Font("Arial", 2, 14)); // NOI18N
        btnActualizar.setForeground(new java.awt.Color(153, 0, 153));
        btnActualizar.setText("Actualizar");

        btnEliminar.setFont(new java.awt.Font("Arial", 2, 14)); // NOI18N
        btnEliminar.setForeground(new java.awt.Color(255, 102, 51));
        btnEliminar.setText("Eliminar");

        btnLimpiar.setFont(new java.awt.Font("Arial", 2, 14)); // NOI18N
        btnLimpiar.setForeground(new java.awt.Color(0, 255, 51));
        btnLimpiar.setText("Limpiar");

        btnCerrar.setFont(new java.awt.Font("Arial", 2, 14)); // NOI18N
        btnCerrar.setForeground(new java.awt.Color(255, 51, 51));
        btnCerrar.setText("Cerrar");
        btnCerrar.addActionListener(this::btnCerrarActionPerformed);

        txtObservaciones.addActionListener(this::txtObservacionesActionPerformed);

        cmbEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { " " }));
        cmbEstado.addActionListener(this::cmbEstadoActionPerformed);

        cmbCliente.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbCliente.addActionListener(this::cmbClienteActionPerformed);

        jLabel7.setText("Cliente");

        jLabel9.setText("Vehículo");

        cmbVehiculo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { " " }));
        cmbVehiculo.addActionListener(this::cmbVehiculoActionPerformed);

        cmbTecnico.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        javax.swing.GroupLayout pnlDatosLayout = new javax.swing.GroupLayout(pnlDatos);
        pnlDatos.setLayout(pnlDatosLayout);
        pnlDatosLayout.setHorizontalGroup(
            pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1)
                .addContainerGap())
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addGap(72, 72, 72)
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel7)
                    .addComponent(cmbCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5)
                    .addComponent(txtObservaciones, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(128, 128, 128))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlDatosLayout.createSequentialGroup()
                        .addGap(54, 54, 54)
                        .addComponent(btnGuardar)
                        .addGap(40, 40, 40)
                        .addComponent(btnLimpiar))
                    .addGroup(pnlDatosLayout.createSequentialGroup()
                        .addGap(128, 128, 128)
                        .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel8)
                            .addComponent(cmbTecnico, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlDatosLayout.createSequentialGroup()
                        .addGap(49, 49, 49)
                        .addComponent(btnEliminar)
                        .addGap(37, 37, 37)
                        .addComponent(btnCerrar)
                        .addGap(65, 65, 65)
                        .addComponent(btnActualizar))
                    .addGroup(pnlDatosLayout.createSequentialGroup()
                        .addGap(147, 147, 147)
                        .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel4)
                            .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(pnlDatosLayout.createSequentialGroup()
                        .addGap(117, 117, 117)
                        .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel6)
                            .addComponent(cmbEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(102, 102, 102)
                        .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbVehiculo, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel9))))
                .addContainerGap(187, Short.MAX_VALUE))
        );
        pnlDatosLayout.setVerticalGroup(
            pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jLabel4)
                    .addComponent(jLabel5)
                    .addComponent(jLabel7))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtObservaciones, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 32, Short.MAX_VALUE)
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(jLabel6)
                    .addComponent(jLabel9))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbVehiculo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbTecnico, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCerrar, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 403, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(35, 35, 35))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(pnlDatos, javax.swing.GroupLayout.DEFAULT_SIZE, 859, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(pnlDatos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarActionPerformed
        // TODO add your handling code here:
        dispose();
    }//GEN-LAST:event_btnCerrarActionPerformed

    private void cmbClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbClienteActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbClienteActionPerformed

    private void cmbEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbEstadoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbEstadoActionPerformed

    private void txtObservacionesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtObservacionesActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtObservacionesActionPerformed

    private void cmbVehiculoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbVehiculoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbVehiculoActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FrmOrden().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnCerrar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JComboBox<String> cmbCliente;
    private javax.swing.JComboBox<String> cmbEstado;
    private javax.swing.JComboBox<String> cmbTecnico;
    private javax.swing.JComboBox<String> cmbVehiculo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblBienvenida;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlDatos;
    private javax.swing.JTable tblOrdenes;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JTextField txtFecha;
    private javax.swing.JTextField txtObservaciones;
    // End of variables declaration//GEN-END:variables
}
