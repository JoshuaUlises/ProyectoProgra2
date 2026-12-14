/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyectoprogra2;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 *
 * @author Usuario
 */
public class OrdenServicio {

    private int idOrden;
    private String codigo;
    private String identificacion;
    private String nombreCliente;
    private String placa;
    private int idTecnico;
    private String nombreTecnico;
    private LocalDate fechaRecepcion;
    private String observaciones;
    private String estado;
    private double total;
    private final ArrayList<Servicio> servicios = new ArrayList<>();
    private final ArrayList<LineaRepuesto> repuestos = new ArrayList<>();

    public OrdenServicio(int idOrden, String codigo, String identificacion, String nombreCliente,
            String placa, int idTecnico, String nombreTecnico, LocalDate fechaRecepcion,
            String observaciones, String estado, double total) {
        this.idOrden = idOrden;
        this.codigo = codigo;
        this.identificacion = identificacion;
        this.nombreCliente = nombreCliente;
        this.placa = placa;
        this.idTecnico = idTecnico;
        this.nombreTecnico = nombreTecnico;
        this.fechaRecepcion = fechaRecepcion;
        this.observaciones = observaciones;
        this.estado = estado;
        this.total = total;
    }

    public int getIdOrden() {
        return idOrden;
    }

    public void setIdOrden(int idOrden) {
        this.idOrden = idOrden;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getIdentificacion() {
        return identificacion;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public String getPlaca() {
        return placa;
    }

    public int getIdTecnico() {
        return idTecnico;
    }

    public String getNombreTecnico() {
        return nombreTecnico;
    }

    public LocalDate getFechaRecepcion() {
        return fechaRecepcion;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public double getTotal() {
        return total;
    }

    public ArrayList<Servicio> getServicios() {
        return servicios;
    }

    public ArrayList<LineaRepuesto> getRepuestos() {
        return repuestos;
    }

    public void agregarServicio(Servicio servicio) {
        servicios.add(servicio);
        calcularTotal();
    }

    public void agregarRepuesto(Repuesto repuesto, int cantidad) {
        for (LineaRepuesto linea : repuestos) {
            if (linea.getRepuesto().getCodigo().equals(repuesto.getCodigo())) {
                linea.setCantidad(linea.getCantidad() + cantidad);
                calcularTotal();
                return;
            }
        }
        repuestos.add(new LineaRepuesto(repuesto, cantidad));
        calcularTotal();
    }

    public boolean tieneServicio(String codigoServicio) {
        for (Servicio s : servicios) {
            if (s.getCodigo().equals(codigoServicio)) {
                return true;
            }
        }
        return false;
    }

    public double calcularTotal() {
        double suma = 0;
        for (Servicio s : servicios) {
            suma += s.getPrecio();
        }
        for (LineaRepuesto linea : repuestos) {
            suma += linea.getSubtotal();
        }
        total = suma;
        return total;
    }
}
