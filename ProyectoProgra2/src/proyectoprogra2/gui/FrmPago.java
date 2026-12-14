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
import proyectoprogra2.OrdenServicio;
import proyectoprogra2.Pago;
import proyectoprogra2.dao.OrdenDAO;
import proyectoprogra2.dao.PagoDAO;

/**
 *
 * @author Joshua
 */
public class FrmPago extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmPago.class.getName());

private final PagoDAO dao = new PagoDAO();
    private final OrdenDAO ordenDao = new OrdenDAO();
    private final ArrayList<Pago> pagos = new ArrayList<>();
    private final ArrayList<OrdenServicio> ordenes = new ArrayList<>();
    private DefaultTableModel modelo;
    private int idSeleccionado = -1;

    public FrmPago() {
        initComponents();
        setLocationRelativeTo(null);

        txtMonto.setEditable(false);

        cmbMetodo.removeAllItems();
        cmbMetodo.addItem("Efectivo");
        cmbMetodo.addItem("Tarjeta");
        cmbMetodo.addItem("Transferencia");
        cmbMetodo.addItem("SINPE Movil");

        modificarTabla();
        cargarOrdenes();
        cargarTabla();
        limpiarFormulario();

        cmbOrden.addActionListener(e -> mostrarMonto());
        btnGuardar.addActionListener(e -> guardarPago());
        btnActualizar.addActionListener(e -> actualizarPago());
        btnEliminar.addActionListener(e -> eliminarPago());
        btnLimpiar.addActionListener(e -> limpiarFormulario());

        tblPagos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionarPago();
            }
        });

        limpiarFormulario();
    }

    private void modificarTabla() {
        modelo = new DefaultTableModel(new Object[]{
            "Id", "Orden", "Cliente", "Fecha", "Monto",
            "Metodo de pago", "Registrado por"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tblPagos.setModel(modelo);
        tblPagos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    private void cargarOrdenes() {
        ordenes.clear();
        cmbOrden.removeAllItems();
        try {
            ordenes.addAll(ordenDao.listar());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar ordenes: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        for (OrdenServicio o : ordenes) {
            cmbOrden.addItem(o.getCodigo() + " - " + o.getNombreCliente() + " - " + o.getTotal());
        }
    }

    private void cargarTabla() {
        modelo.setRowCount(0);
        pagos.clear();
        try {
            pagos.addAll(dao.listar());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar pagos: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        for (Pago p : pagos) {
            modelo.addRow(new Object[]{
                p.getIdPago(),
                p.getCodigoOrden(),
                p.getNombreCliente(),
                p.getFecha(),
                p.getMonto(),
                p.getMetodoPago(),
                p.getUsuarioRegistra()
            });
        }
    }

    private void mostrarMonto() {
        int indice = cmbOrden.getSelectedIndex();
        if (indice < 0) {
            txtMonto.setText("");
            return;
        }
        txtMonto.setText(String.valueOf(ordenes.get(indice).getTotal()));
    }

    private void limpiarFormulario() {
        idSeleccionado = -1;
        tblPagos.clearSelection();
        txtFecha.setText("");
        txtUsuario.setText("");
        cmbOrden.setSelectedIndex(-1);
        cmbMetodo.setSelectedIndex(-1);
        mostrarMonto();
        txtFecha.requestFocus();
    }

    private LocalDate leerFecha() {
        try {
            return LocalDate.parse(txtFecha.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "La fecha debe tener formato aaaa-mm-dd (ejemplo 2026-12-20).");
            return null;
        }
    }

    private void guardarPago() {
        int indice = cmbOrden.getSelectedIndex();
        String usuario = txtUsuario.getText().trim();

        if (indice < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una orden.");
            return;
        }
        if (cmbMetodo.getSelectedIndex() < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione el metodo de pago.");
            return;
        }
        if (txtFecha.getText().trim().isEmpty() || usuario.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete la fecha y quien registra el pago.");
            return;
        }
        LocalDate fecha = leerFecha();
        if (fecha == null) {
            return;
        }

        OrdenServicio orden = ordenes.get(indice);
        if (orden.getTotal() <= 0) {
            JOptionPane.showMessageDialog(this, "La orden no tiene un total para cobrar.");
            return;
        }

        Pago p = new Pago(0, orden.getIdOrden(), orden.getCodigo(), orden.getNombreCliente(),
                fecha, orden.getTotal(), cmbMetodo.getSelectedItem().toString(), usuario);

        try {
            if (dao.existePagoDeOrden(orden.getIdOrden())) {
                JOptionPane.showMessageDialog(this, "Esa orden ya tiene un pago registrado.");
                return;
            }
            dao.insertar(p);
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 547) {
                JOptionPane.showMessageDialog(this, "El usuario indicado no existe.");
            } else {
                JOptionPane.showMessageDialog(this,
                        "Error al guardar: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
            return;
        }

        cargarOrdenes();
        cargarTabla();
        limpiarFormulario();
        JOptionPane.showMessageDialog(this, "Pago guardado. La orden quedo como Pagada.");
    }

    private void seleccionarPago() {
        int fila = tblPagos.getSelectedRow();
        if (fila < 0 || fila >= pagos.size()) {
            return;
        }
        Pago p = pagos.get(fila);
        idSeleccionado = p.getIdPago();

        for (int i = 0; i < ordenes.size(); i++) {
            if (p.esDeOrden(ordenes.get(i))) {
                cmbOrden.setSelectedIndex(i);
                break;
            }
        }
        txtFecha.setText(p.getFecha().toString());
        txtMonto.setText(String.valueOf(p.getMonto()));
        txtUsuario.setText(p.getUsuarioRegistra());
        cmbMetodo.setSelectedItem(p.getMetodoPago());
    }

    private void actualizarPago() {
        if (idSeleccionado < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un pago de la tabla.");
            return;
        }

        Pago actual = null;
        for (Pago p : pagos) {
            if (p.getIdPago() == idSeleccionado) {
                actual = p;
            }
        }
        int indice = cmbOrden.getSelectedIndex();
        if (actual == null || indice < 0 || !actual.esDeOrden(ordenes.get(indice))) {
            JOptionPane.showMessageDialog(this, "No se puede cambiar la orden de un pago.");
            return;
        }

        String usuario = txtUsuario.getText().trim();
        if (cmbMetodo.getSelectedIndex() < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione el metodo de pago.");
            return;
        }
        if (txtFecha.getText().trim().isEmpty() || usuario.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete la fecha y quien registra el pago.");
            return;
        }
        LocalDate fecha = leerFecha();
        if (fecha == null) {
            return;
        }

        Pago nuevo = new Pago(idSeleccionado, actual.getIdOrden(), actual.getCodigoOrden(),
                actual.getNombreCliente(), fecha, actual.getMonto(),
                cmbMetodo.getSelectedItem().toString(), usuario);

        try {
            dao.actualizar(nuevo);
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 547) {
                JOptionPane.showMessageDialog(this, "El usuario indicado no existe.");
            } else {
                JOptionPane.showMessageDialog(this,
                        "Error al actualizar: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
            return;
        }

        cargarTabla();
        limpiarFormulario();
        JOptionPane.showMessageDialog(this, "Pago actualizado.");
    }

    private void eliminarPago() {
        if (idSeleccionado < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un pago de la tabla.");
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Eliminar el pago seleccionado? La orden volvera a estado Terminada.",
                "Confirmacion",
                JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            for (Pago p : pagos) {
                if (p.getIdPago() == idSeleccionado) {
                    dao.eliminar(p);
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al eliminar: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        cargarOrdenes();
        cargarTabla();
        limpiarFormulario();
        JOptionPane.showMessageDialog(this, "Pago eliminado.");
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
        jLabel6 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPagos = new javax.swing.JTable();
        btnGuardar = new javax.swing.JButton();
        btnActualizar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();
        txtFecha = new javax.swing.JTextField();
        txtMonto = new javax.swing.JTextField();
        txtUsuario = new javax.swing.JTextField();
        cmbMetodo = new javax.swing.JComboBox<>();
        cmbOrden = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/proyectoprogra2/gui/Iconos/Logo Taller Mecánico.jpg"))); // NOI18N

        lblTitulo.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N
        lblTitulo.setText("Sistema de Gestion de Taller Automotriz");

        lblBienvenida.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        lblBienvenida.setText("Pagos");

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

        jLabel4.setText("Monto");

        jLabel6.setText("Metodo de pago");

        jLabel8.setText("Registrado por");

        tblPagos.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tblPagos);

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

        txtUsuario.addActionListener(this::txtUsuarioActionPerformed);

        cmbMetodo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { " " }));
        cmbMetodo.addActionListener(this::cmbMetodoActionPerformed);

        cmbOrden.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbOrden.addActionListener(this::cmbOrdenActionPerformed);

        jLabel7.setText("Orden");

        javax.swing.GroupLayout pnlDatosLayout = new javax.swing.GroupLayout(pnlDatos);
        pnlDatos.setLayout(pnlDatosLayout);
        pnlDatosLayout.setHorizontalGroup(
            pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlDatosLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1))
                    .addGroup(pnlDatosLayout.createSequentialGroup()
                        .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlDatosLayout.createSequentialGroup()
                                .addGap(54, 54, 54)
                                .addComponent(btnGuardar)
                                .addGap(40, 40, 40)
                                .addComponent(btnLimpiar)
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
                                            .addComponent(txtMonto, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGap(75, 75, 75)
                                        .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(cmbMetodo, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel6)))))
                            .addGroup(pnlDatosLayout.createSequentialGroup()
                                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel2))
                                .addGap(72, 72, 72)
                                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel7)
                                    .addComponent(cmbOrden, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(pnlDatosLayout.createSequentialGroup()
                                .addGap(343, 343, 343)
                                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel8))))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlDatosLayout.setVerticalGroup(
            pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jLabel4)
                    .addComponent(jLabel7)
                    .addComponent(jLabel6))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtMonto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbOrden, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbMetodo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(33, 33, 33)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 17, Short.MAX_VALUE)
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

    private void cmbOrdenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbOrdenActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbOrdenActionPerformed

    private void txtUsuarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtUsuarioActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtUsuarioActionPerformed

    private void cmbMetodoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbMetodoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbMetodoActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new FrmPago().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnCerrar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JComboBox<String> cmbMetodo;
    private javax.swing.JComboBox<String> cmbOrden;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblBienvenida;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlDatos;
    private javax.swing.JTable tblPagos;
    private javax.swing.JTextField txtFecha;
    private javax.swing.JTextField txtMonto;
    private javax.swing.JTextField txtUsuario;
    // End of variables declaration//GEN-END:variables
}
