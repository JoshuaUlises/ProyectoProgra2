/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyectoprogra2;

/**
 *
 * @author Joshua
 */
public class Tecnico extends Persona {

    private int idTecnico;
    private String especialidad;
    private String correo;
    private String estado;

    public Tecnico(int idTecnico, String identificacion, String nombre, String especialidad, String telefono, String correo, String estado) {
        super(identificacion, nombre, telefono);
        this.idTecnico = idTecnico;
        this.especialidad = especialidad;
        this.correo = correo;
        this.estado = estado;
    }

    @Override
    public String getRol() {
        return "Tecnico";
    }

    @Override
    public String getResumen() {
        return super.getResumen() + " - " + especialidad;
    }

    public int getIdTecnico() {
        return idTecnico;
    }

    public void setIdTecnico(int idTecnico) {
        this.idTecnico = idTecnico;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public boolean estaActivo() {
        return estado != null && estado.equalsIgnoreCase("Activo");
    }

    public void mostrarInformacion() {
        System.out.println("Nombre: " + getNombre());
        System.out.println("Especialidad: " + especialidad);
        System.out.println("Telefono: " + getTelefono());
        System.out.println("Estado: " + estado);
    }
}