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
import proyectoprogra2.Repuesto;
import proyectoprogra2.bd.ConexionBD;

/**
 *
 * @author Usuario
 */
public class RepuestoDAO {

    public ArrayList<Repuesto> listar() throws SQLException {
        ArrayList<Repuesto> lista = new ArrayList<>();
        String sql = "SELECT Codigo, Nombre, Descripcion, Precio, Existencia, Estado FROM Repuestos ORDER BY Codigo";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Repuesto(
                        rs.getString("Codigo"),
                        rs.getString("Nombre"),
                        rs.getString("Descripcion"),
                        rs.getDouble("Precio"),
                        rs.getInt("Existencia"),
                        rs.getBoolean("Estado")));
            }
        }
        return lista;
    }

    public boolean existe(String codigo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Repuestos WHERE Codigo = ?";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public void insertar(Repuesto r) throws SQLException {
        String sql = "INSERT INTO Repuestos (Codigo, Nombre, Descripcion, Precio, Existencia, Estado) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, r.getCodigo());
            ps.setString(2, r.getNombre());
            ps.setString(3, r.getDescripcion());
            ps.setDouble(4, r.getPrecio());
            ps.setInt(5, r.getExistencia());
            ps.setBoolean(6, r.isEstado());
            ps.executeUpdate();
        }
    }

    public void actualizar(Repuesto r) throws SQLException {
        String sql = "UPDATE Repuestos SET Nombre = ?, Descripcion = ?, Precio = ?, Existencia = ?, Estado = ? WHERE Codigo = ?";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, r.getNombre());
            ps.setString(2, r.getDescripcion());
            ps.setDouble(3, r.getPrecio());
            ps.setInt(4, r.getExistencia());
            ps.setBoolean(5, r.isEstado());
            ps.setString(6, r.getCodigo());
            ps.executeUpdate();
        }
    }

    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM Repuestos WHERE Codigo = ?";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        }
    }
}
