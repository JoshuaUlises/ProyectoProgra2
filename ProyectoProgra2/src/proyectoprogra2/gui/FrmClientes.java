/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package proyectoprogra2.gui;

import proyectoprogra2.Cliente;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import proyectoprogra2.dao.ClienteDAO;

/**
 *
 * @author MiranJ2
 */
  

    public class FrmClientes extends javax.swing.JFrame {

        private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmClientes.class.getName());
        private final ArrayList<Cliente> clientes = new ArrayList<>();
        private int filaseleccionada = -1;
        private final ClienteDAO dao = new ClienteDAO();

        /**
         * Creates new form FrmClientes
         */
        public FrmClientes() {
            initComponents();
            setLocationRelativeTo(null);
            configurarTabla();
            cargarTabla();
            limpiarFormulario();
        }

        private void configurarTabla() {
            DefaultTableModel modelo = new DefaultTableModel(
                    new Object[]{"Identificacion", "Nombre", "Telefono"}, 0) {
                @Override
                public boolean isCellEditable(int fila, int columna) {
                    return false;
                }
            };

            tblClientes.setModel(modelo);
            tblClientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            tblClientes.setAutoCreateRowSorter(false);
        }

        private void cargarTabla() {
            try {
                clientes.clear();
                clientes.addAll(dao.listar());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error al cargar los clientes: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }

            DefaultTableModel modelo = (DefaultTableModel) tblClientes.getModel();
            modelo.setRowCount(0);

            for (Cliente c : clientes) {
                modelo.addRow(new Object[]{
                    c.getIdentificacion(),
                    c.getNombre(),
                    c.getTelefono()
                });
            }

            filaseleccionada = -1;
        }

        private void limpiarFormulario() {
            txtIdentificacion.setText("");
            txtNombre.setText("");
            txtTelefono.setText("");
            tblClientes.clearSelection();
            filaseleccionada = -1;
            txtIdentificacion.requestFocus();
        }

        private boolean validarCampos() {

            String identificacion = txtIdentificacion.getText().trim();
            String nombre = txtNombre.getText().trim();
            String telefono = txtTelefono.getText().trim();

            if (identificacion.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Ingrese la identificacion.");
                txtIdentificacion.requestFocus();
                return false;
            }

            if (!identificacion.matches("\\d{9,12}")) {
                JOptionPane.showMessageDialog(this,
                        "La identificacion debe contener entre 9 y 12 numeros.");
                txtIdentificacion.requestFocus();
                return false;
            }

            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Ingrese el nombre del cliente.");
                txtNombre.requestFocus();
                return false;
            }

            if (!nombre.matches("[\\p{L} ]+")) {
                JOptionPane.showMessageDialog(this,
                        "El nombre solo debe contener letras.");
                txtNombre.requestFocus();
                return false;
            }

            if (!telefono.matches("\\d{8}")) {
                JOptionPane.showMessageDialog(this,
                        "El telefono debe contener 8 numeros.");
                txtTelefono.requestFocus();
                return false;
            }

            return true;
        }

        private Cliente obtenerDesdeControles() {
            return new Cliente(
                    txtIdentificacion.getText().trim(),
                    txtNombre.getText().trim(),
                    txtTelefono.getText().trim()
            );
        }

        private void guardarCliente() {

            if (!validarCampos()) {
                return;
            }

            Cliente nuevo = obtenerDesdeControles();

            try {
                if (dao.existe(nuevo.getIdentificacion())) {
                    JOptionPane.showMessageDialog(this,
                            "Ya existe un cliente con esa identificacion.");
                    return;
                }
                dao.insertar(nuevo);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error al guardar: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            cargarTabla();
            limpiarFormulario();

            JOptionPane.showMessageDialog(this, "Cliente guardado.");
        }

        private void actualizarCliente() {

            if (filaseleccionada < 0) {
                JOptionPane.showMessageDialog(this,
                        "Seleccione un cliente de la tabla.");
                return;
            }

            if (!validarCampos()) {
                return;
            }

            String idOriginal = clientes.get(filaseleccionada).getIdentificacion();
            Cliente nuevo = obtenerDesdeControles();

            try {
                if (!nuevo.getIdentificacion().equals(idOriginal)
                        && dao.existe(nuevo.getIdentificacion())) {
                    JOptionPane.showMessageDialog(this,
                            "La identificacion ya pertenece a otro cliente.");
                    return;
                }
                dao.actualizar(idOriginal, nuevo);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error al actualizar: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            cargarTabla();
            limpiarFormulario();

            JOptionPane.showMessageDialog(this, "Cliente actualizado.");
        }


    private void eliminarCliente() {

        if (filaseleccionada < 0) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione un cliente de la tabla.");
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Eliminar el cliente seleccionado?",
                "Confirmacion",
                JOptionPane.YES_NO_OPTION);

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            dao.eliminar(clientes.get(filaseleccionada).getIdentificacion());
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 547) {
                JOptionPane.showMessageDialog(this,
                        "No se puede eliminar: el cliente tiene vehiculos u ordenes asociadas.");
            } else {
                JOptionPane.showMessageDialog(this,
                        "Error al eliminar: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
            return;
        }

        cargarTabla();
        limpiarFormulario();

        JOptionPane.showMessageDialog(this, "Cliente eliminado.");
    }

    private void seleccionarCliente() {

        int vista = tblClientes.getSelectedRow();

        if (vista < 0) {
            return;
        }

        filaseleccionada = tblClientes.convertRowIndexToModel(vista);

        Cliente elegido = clientes.get(filaseleccionada);

        txtIdentificacion.setText(elegido.getIdentificacion());
        txtNombre.setText(elegido.getNombre());
        txtTelefono.setText(elegido.getTelefono());
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlDatosCliente = new javax.swing.JPanel();
        lblNombre = new javax.swing.JLabel();
        lblidentificacion = new javax.swing.JLabel();
        lblTelefono = new javax.swing.JLabel();
        txtIdentificacion = new javax.swing.JTextField();
        txtNombre = new javax.swing.JTextField();
        txtTelefono = new javax.swing.JTextField();
        pnlEncabezado = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        lblTitulo = new javax.swing.JLabel();
        lblBienvenida = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        pnlAcciones = new javax.swing.JPanel();
        btnNuevo = new javax.swing.JButton();
        btnGuardar = new javax.swing.JButton();
        btnActualizar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblClientes = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        pnlDatosCliente.setBorder(javax.swing.BorderFactory.createTitledBorder("Datos del Cliente"));
        pnlDatosCliente.setPreferredSize(new java.awt.Dimension(850, 200));

        lblNombre.setText("Nombre:");

        lblidentificacion.setText("Identificacion:");
        lblidentificacion.setToolTipText("");

        lblTelefono.setText("Telefono:");
        lblTelefono.setToolTipText("");

        txtIdentificacion.setPreferredSize(new java.awt.Dimension(260, 28));

        txtNombre.setToolTipText("");
        txtNombre.setPreferredSize(new java.awt.Dimension(420, 28));

        txtTelefono.setPreferredSize(new java.awt.Dimension(260, 28));

        javax.swing.GroupLayout pnlDatosClienteLayout = new javax.swing.GroupLayout(pnlDatosCliente);
        pnlDatosCliente.setLayout(pnlDatosClienteLayout);
        pnlDatosClienteLayout.setHorizontalGroup(
            pnlDatosClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosClienteLayout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addGroup(pnlDatosClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblidentificacion)
                    .addComponent(lblNombre)
                    .addComponent(lblTelefono))
                .addGap(18, 18, 18)
                .addGroup(pnlDatosClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtIdentificacion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlDatosClienteLayout.setVerticalGroup(
            pnlDatosClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosClienteLayout.createSequentialGroup()
                .addGap(13, 13, 13)
                .addGroup(pnlDatosClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblidentificacion)
                    .addComponent(txtIdentificacion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(pnlDatosClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNombre)
                    .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(pnlDatosClienteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTelefono)
                    .addComponent(txtTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(60, Short.MAX_VALUE))
        );

        pnlEncabezado.setPreferredSize(new java.awt.Dimension(850, 150));

        lblLogo.setText(" ");

        lblTitulo.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N
        lblTitulo.setText("Sistema de Gestion de Taller Automotriz");

        lblBienvenida.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        lblBienvenida.setText("Clientes");

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/proyectoprogra2/gui/Iconos/Logo Taller Mecánico.jpg"))); // NOI18N

        javax.swing.GroupLayout pnlEncabezadoLayout = new javax.swing.GroupLayout(pnlEncabezado);
        pnlEncabezado.setLayout(pnlEncabezadoLayout);
        pnlEncabezadoLayout.setHorizontalGroup(
            pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblLogo)
                .addGap(63, 63, 63)
                .addComponent(jLabel1)
                .addGroup(pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                        .addGap(31, 31, 31)
                        .addComponent(lblTitulo))
                    .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                        .addGap(196, 196, 196)
                        .addComponent(lblBienvenida)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlEncabezadoLayout.setVerticalGroup(
            pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(lblTitulo)
                        .addGap(18, 18, 18)
                        .addComponent(lblBienvenida))
                    .addGroup(pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(8, Short.MAX_VALUE))
        );

        pnlAcciones.setPreferredSize(new java.awt.Dimension(850, 50));

        btnNuevo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/proyectoprogra2/gui/Iconos/nuevo.png"))); // NOI18N
        btnNuevo.setText("Nuevo");
        btnNuevo.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnNuevo.setIconTextGap(8);
        btnNuevo.setPreferredSize(new java.awt.Dimension(125, 35));
        btnNuevo.addActionListener(this::btnNuevoActionPerformed);

        btnGuardar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/proyectoprogra2/gui/Iconos/guardar.png"))); // NOI18N
        btnGuardar.setText("Guardar");
        btnGuardar.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnGuardar.setIconTextGap(8);
        btnGuardar.setPreferredSize(new java.awt.Dimension(125, 35));
        btnGuardar.addActionListener(this::btnGuardarActionPerformed);

        btnActualizar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/proyectoprogra2/gui/Iconos/actualizar.png"))); // NOI18N
        btnActualizar.setText("Actualizar");
        btnActualizar.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnActualizar.setIconTextGap(8);
        btnActualizar.setPreferredSize(new java.awt.Dimension(125, 35));
        btnActualizar.addActionListener(this::btnActualizarActionPerformed);

        btnEliminar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/proyectoprogra2/gui/Iconos/eliminar.png"))); // NOI18N
        btnEliminar.setText("Eliminar");
        btnEliminar.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnEliminar.setIconTextGap(8);
        btnEliminar.setPreferredSize(new java.awt.Dimension(125, 35));
        btnEliminar.addActionListener(this::btnEliminarActionPerformed);

        btnLimpiar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/proyectoprogra2/gui/Iconos/limpiar.png"))); // NOI18N
        btnLimpiar.setText("Limpiar");
        btnLimpiar.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnLimpiar.setIconTextGap(8);
        btnLimpiar.setPreferredSize(new java.awt.Dimension(125, 35));
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);

        btnCerrar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/proyectoprogra2/gui/Iconos/cerrar.png"))); // NOI18N
        btnCerrar.setText("Cerrar");
        btnCerrar.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnCerrar.setIconTextGap(8);
        btnCerrar.setPreferredSize(new java.awt.Dimension(125, 35));
        btnCerrar.addActionListener(this::btnCerrarActionPerformed);

        javax.swing.GroupLayout pnlAccionesLayout = new javax.swing.GroupLayout(pnlAcciones);
        pnlAcciones.setLayout(pnlAccionesLayout);
        pnlAccionesLayout.setHorizontalGroup(
            pnlAccionesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAccionesLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(btnNuevo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnCerrar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25))
        );
        pnlAccionesLayout.setVerticalGroup(
            pnlAccionesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlAccionesLayout.createSequentialGroup()
                .addGap(13, 13, 13)
                .addGroup(pnlAccionesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnNuevo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCerrar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        jScrollPane1.setPreferredSize(new java.awt.Dimension(850, 250));

        tblClientes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Identificacion", "Nombre", "Telefono"
            }
        ));
        tblClientes.setPreferredSize(new java.awt.Dimension(250, 80));
        tblClientes.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblClientesMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblClientes);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(pnlEncabezado, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(pnlAcciones, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(pnlDatosCliente, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(25, 25, 25))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlEncabezado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlDatosCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(pnlAcciones, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnNuevoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoActionPerformed
        limpiarFormulario();
    }//GEN-LAST:event_btnNuevoActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        //      if(validarCampos()) return;
        //     Cliente nuevo = obtenerDesdeControles();
        //      for (Cliente c: DatosAplicacion.CLIENTES.obtenerTodos()){
        //         if(c.getIdentificacion().equals(nuevo.getIdentificacion())){
        //             JOptionPane.showConfirmDialog(this,"Ya existe un cliente con esa identificacion");
        //             txtIdentificacion.requestFocus();
        //             return;
        //         }
        //     }
        //     DatosAplicacion.CLIENTES.agregar(nuevo);
        //     cargarTabla();
        //    limpiarFormulario();
        //    JOptionPane.showMessageDialog(this,"Cliente Guardado");

        guardarCliente();
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        //      if (filaseleccionada < 0 ){
        //           JOptionPane.showMessageDialog(this, "Seleccione un cliente de la tabla");
        //          return;
        //      }
        //      if(!validarCampos())return;
        //
        //      Cliente actual = DatosAplicacion.CLIENTES.obtener(filaseleccionada);

        //      if (actual == null) {
        //         cargarTabla();
        //         limpiarFormulario();
        //         return;
        //     }
        //     String nuevoId = txtIdentificacion.getText().trim();
        //     for( Cliente otro : DatosAplicacion.CLIENTES.obtenerTodos()){
        //        if (otro != actual && otro.getIdentificacion().equals(nuevoId)) {
        //           JOptionPane.showMessageDialog(this, "La identificacion ya pertenece a otro cliente");
        //
        //        }
        //    }
        //    actual.setIdentificacion(nuevoId);
        //     actual.setNombre(txtNombre.getText(). trim());
        //     actual.setTelefono(txtTelefono.getText(). trim());
        //     cargarTabla();
        //    limpiarFormulario();
        //    JOptionPane.showMessageDialog(this, "Cliente Actualizado.");
        actualizarCliente();
    }//GEN-LAST:event_btnActualizarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        //    if (filaseleccionada < 0) {
        //       JOptionPane.showMessageDialog(this, "Seleccione un cliente de la tabla");
        //        return;
        //    }

        //   Cliente actual = DatosAplicacion.CLIENTES.obtener(filaseleccionada);
        //   for (Mascota mascota : DatosAplicacion.MASCOTAS.obtenerTodos()) {
        //      if (mascota.getDuenio() == actual) {
        //           JOptionPane.showMessageDialog(this, "No se puede eliminar: tiene mascotas asociadas.");
        //           return;
        //       }
        //   }
        //    int respuesta = JOptionPane.showConfirmDialog(this,"Eliminar el cliente seleccionado?","Confirmacion",
        //            JOptionPane.YES_NO_OPTION);
        //    if (respuesta != JOptionPane.YES_OPTION)return;
        //    DatosAplicacion.CLIENTES.eliminar(filaseleccionada);
        //    cargarTabla();
        //    limpiarFormulario();
        eliminarCliente();
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiarFormulario();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnCerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarActionPerformed
        dispose();
    }//GEN-LAST:event_btnCerrarActionPerformed

    private void tblClientesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblClientesMouseClicked
        //        int vista = tblClientes.getSelectedRow();
        //        if(vista < 0)return;
        //
        //        filaseleccionada= tblClientes.convertColumnIndexToModel(vista);
        //        Cliente elegido = DatosAplicacion.CLIENTES.obtener(filaseleccionada);
        //        if( elegido == null) return;
        //
        //        txtIdentificacion.setText(elegido.getIdentificacion());
        //        txtNombre.setText(elegido.getNombre());
        //        txtTelefono.setText(elegido.getTelefono());
        seleccionarCliente();
    }//GEN-LAST:event_tblClientesMouseClicked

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
        java.awt.EventQueue.invokeLater(() -> new FrmClientes().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnCerrar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnNuevo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblBienvenida;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblNombre;
    private javax.swing.JLabel lblTelefono;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblidentificacion;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlDatosCliente;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JTable tblClientes;
    private javax.swing.JTextField txtIdentificacion;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtTelefono;
    // End of variables declaration//GEN-END:variables
}
