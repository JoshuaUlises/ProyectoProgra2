/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyectoprogra2.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import proyectoprogra2.bd.ConexionBD;

/**
 *
 * @author Usuario
 */
public class UsuarioDAO {

    public String validar(String usuario, String clave) throws SQLException {
        String sql = "SELECT Clave, Rol FROM Usuarios WHERE Usuario = ? AND Activo = 1";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getString("Clave").equals(clave)) {
                    return rs.getString("Rol");
                }
                return null;
            }
        }
    }
}
