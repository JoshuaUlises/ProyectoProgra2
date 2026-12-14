/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyectoprogra2;
import java.time.LocalDate;
/**
 *
 * @author Usuario
 */
public class Pago {
        private int idPago;
    private int idOrden;
    private String codigoOrden;
    private String nombreCliente;
    private LocalDate fecha;
    private double monto;
    private String metodoPago;
    private String usuarioRegistra;

    public Pago(int idPago, int idOrden, String codigoOrden, String nombreCliente,
            LocalDate fecha, double monto, String metodoPago, String usuarioRegistra) {
        this.idPago = idPago;
        this.idOrden = idOrden;
        this.codigoOrden = codigoOrden;
        this.nombreCliente = nombreCliente;
        this.fecha = fecha;
        this.monto = monto;
        this.metodoPago = metodoPago;
        this.usuarioRegistra = usuarioRegistra;
    }

    public int getIdPago() {
        return idPago;
    }

    public int getIdOrden() {
        return idOrden;
    }

    public String getCodigoOrden() {
        return codigoOrden;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public double getMonto() {
        return monto;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public String getUsuarioRegistra() {
        return usuarioRegistra;
    }

    public boolean esDeOrden(OrdenServicio orden) {
        return orden.getIdOrden() == idOrden;
    }
}
