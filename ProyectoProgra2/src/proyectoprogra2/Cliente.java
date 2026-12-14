/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyectoprogra2;

/**
 *
 * @author Joshua
 */
public class Cliente extends Persona {

    public Cliente(String identificacion, String nombre, String telefono) {
        super(identificacion, nombre, telefono);
    }

    @Override
    public String getRol() {
        return "Cliente";
    }

}
