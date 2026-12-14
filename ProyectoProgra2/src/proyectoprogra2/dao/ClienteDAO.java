/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyectoprogra2.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import proyectoprogra2.Cliente;
import proyectoprogra2.bd.ConexionBD;

/**
 *
 * @author Usuario
 */
public class ClienteDAO {

    public ArrayList<Cliente> listar() throws SQLException {
        ArrayList<Cliente> lista = new ArrayList<>();
        String sql = "SELECT Identificacion, Nombre, Telefono FROM Clientes ORDER BY Nombre";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Cliente(
                        rs.getString("Identificacion"),
                        rs.getString("Nombre"),
                        rs.getString("Telefono")));
            }
        }
        return lista;
    }

    public boolean existe(String identificacion) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Clientes WHERE Identificacion = ?";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, identificacion);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public void insertar(Cliente c) throws SQLException {
        String sql = "INSERT INTO Clientes (Identificacion, Nombre, Telefono) VALUES (?, ?, ?)";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getIdentificacion());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getTelefono());
            ps.executeUpdate();
        }
    }

    public void actualizar(String identificacionOriginal, Cliente c) throws SQLException {
        String sql = "UPDATE Clientes SET Identificacion = ?, Nombre = ?, Telefono = ? WHERE Identificacion = ?";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getIdentificacion());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getTelefono());
            ps.setString(4, identificacionOriginal);
            ps.executeUpdate();
        }
    }

    public void eliminar(String identificacion) throws SQLException {
        String sql = "DELETE FROM Clientes WHERE Identificacion = ?";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, identificacion);
            ps.executeUpdate();
        }
    }
}
