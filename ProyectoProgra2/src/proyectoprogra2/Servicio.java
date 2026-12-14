/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyectoprogra2;

/**
 *
 * @author user
 */
public class Servicio implements Describible {

    private String codigo;
    private String nombre;
    private String descripcion;
    private double precio;
    private int duracionEstimada;
    private boolean estado;

    public Servicio(String codigo, String nombre, String descripcion,
            double precio, int duracionEstimada, boolean estado) {

        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.duracionEstimada = duracionEstimada;
        this.estado = estado;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public double getPrecio() {
        return precio;
    }

    public int getDuracionEstimada() {
        return duracionEstimada;
    }

    public boolean isEstado() {
        return estado;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public void setDuracionEstimada(int duracionEstimada) {
        this.duracionEstimada = duracionEstimada;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    @Override
    public String getResumen() {
        return "Servicio: " + nombre + " (" + codigo + ") - " + precio;
    }
}
