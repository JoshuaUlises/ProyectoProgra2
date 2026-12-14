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
import proyectoprogra2.Vehiculo;
import proyectoprogra2.bd.ConexionBD;

/**
 *
 * @author Usuario
 */
public class VehiculoDAO {

    public ArrayList<Vehiculo> listar() throws SQLException {
        ArrayList<Vehiculo> lista = new ArrayList<>();
        String sql = "SELECT v.Placa, v.Marca, v.Modelo, v.Anio, v.Tipo, v.Kilometraje, "
                + "v.Referencia, v.Estado, c.Identificacion, c.Nombre, c.Telefono "
                + "FROM Vehiculos v INNER JOIN Clientes c ON v.Identificacion = c.Identificacion "
                + "ORDER BY v.Placa";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("Identificacion"),
                        rs.getString("Nombre"),
                        rs.getString("Telefono"));
                lista.add(new Vehiculo(
                        rs.getString("Placa"),
                        cliente,
                        rs.getString("Marca"),
                        rs.getString("Modelo"),
                        rs.getInt("Anio"),
                        rs.getString("Tipo"),
                        rs.getInt("Kilometraje"),
                        rs.getString("Referencia"),
                        rs.getString("Estado")));
            }
        }
        return lista;
    }

    public boolean existe(String placa) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Vehiculos WHERE Placa = ?";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, placa);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public void insertar(Vehiculo v) throws SQLException {
        String sql = "INSERT INTO Vehiculos (Placa, Identificacion, Marca, Modelo, Anio, Tipo, Kilometraje, Referencia, Estado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, v.getPlaca());
            ps.setString(2, v.getCliente().getIdentificacion());
            ps.setString(3, v.getMarca());
            ps.setString(4, v.getModelo());
            ps.setInt(5, v.getAnio());
            ps.setString(6, v.getTipo());
            ps.setInt(7, v.getKilometraje());
            ps.setString(8, v.getReferencia());
            ps.setString(9, v.getEstado());
            ps.executeUpdate();
        }
    }

    public void actualizar(Vehiculo v) throws SQLException {
        String sql = "UPDATE Vehiculos SET Identificacion = ?, Marca = ?, Modelo = ?, Anio = ?, "
                + "Tipo = ?, Kilometraje = ?, Referencia = ?, Estado = ? WHERE Placa = ?";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, v.getCliente().getIdentificacion());
            ps.setString(2, v.getMarca());
            ps.setString(3, v.getModelo());
            ps.setInt(4, v.getAnio());
            ps.setString(5, v.getTipo());
            ps.setInt(6, v.getKilometraje());
            ps.setString(7, v.getReferencia());
            ps.setString(8, v.getEstado());
            ps.setString(9, v.getPlaca());
            ps.executeUpdate();
        }
    }

    public void eliminar(String placa) throws SQLException {
        String sql = "DELETE FROM Vehiculos WHERE Placa = ?";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, placa);
            ps.executeUpdate();
        }
    }
}
