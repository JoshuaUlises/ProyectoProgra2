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
import proyectoprogra2.Servicio;
import proyectoprogra2.bd.ConexionBD;

/**
 *
 * @author Usuario
 */
public class ServicioDAO {

    public ArrayList<Servicio> listar() throws SQLException {
        ArrayList<Servicio> lista = new ArrayList<>();
        String sql = "SELECT Codigo, Nombre, Descripcion, Precio, DuracionEstimada, Estado FROM Servicios ORDER BY Codigo";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Servicio(
                        rs.getString("Codigo"),
                        rs.getString("Nombre"),
                        rs.getString("Descripcion"),
                        rs.getDouble("Precio"),
                        rs.getInt("DuracionEstimada"),
                        rs.getBoolean("Estado")));
            }
        }
        return lista;
    }

    public boolean existe(String codigo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Servicios WHERE Codigo = ?";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public void insertar(Servicio s) throws SQLException {
        String sql = "INSERT INTO Servicios (Codigo, Nombre, Descripcion, Precio, DuracionEstimada, Estado) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, s.getCodigo());
            ps.setString(2, s.getNombre());
            ps.setString(3, s.getDescripcion());
            ps.setDouble(4, s.getPrecio());
            ps.setInt(5, s.getDuracionEstimada());
            ps.setBoolean(6, s.isEstado());
            ps.executeUpdate();
        }
    }

    public void actualizar(Servicio s) throws SQLException {
        String sql = "UPDATE Servicios SET Nombre = ?, Descripcion = ?, Precio = ?, DuracionEstimada = ?, Estado = ? WHERE Codigo = ?";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, s.getNombre());
            ps.setString(2, s.getDescripcion());
            ps.setDouble(3, s.getPrecio());
            ps.setInt(4, s.getDuracionEstimada());
            ps.setBoolean(5, s.isEstado());
            ps.setString(6, s.getCodigo());
            ps.executeUpdate();
        }
    }

    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM Servicios WHERE Codigo = ?";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        }
    }
}
