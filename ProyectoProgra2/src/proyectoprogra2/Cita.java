/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyectoprogra2;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 *
 * @author Usuario
 */
public class Cita {

    private int idCita;
    private String identificacion;
    private String nombreCliente;
    private String placa;
    private LocalDate fecha;
    private LocalTime hora;
    private String motivo;
    private String estado;
    private String usuarioRegistra;

    public Cita(int idCita, String identificacion, String nombreCliente, String placa,
            LocalDate fecha, LocalTime hora, String motivo, String estado, String usuarioRegistra) {
        this.idCita = idCita;
        this.identificacion = identificacion;
        this.nombreCliente = nombreCliente;
        this.placa = placa;
        this.fecha = fecha;
        this.hora = hora;
        this.motivo = motivo;
        this.estado = estado;
        this.usuarioRegistra = usuarioRegistra;
    }

    public int getIdCita() {
        return idCita;
    }

    public void setIdCita(int idCita) {
        this.idCita = idCita;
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

    public LocalDate getFecha() {
        return fecha;
    }

    public LocalTime getHora() {
        return hora;
    }

    public String getMotivo() {
        return motivo;
    }

    public String getEstado() {
        return estado;
    }

    public String getUsuarioRegistra() {
        return usuarioRegistra;
    }

    public boolean estaProgramada() {
        return "Programada".equalsIgnoreCase(estado);
    }
}
