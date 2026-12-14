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
import proyectoprogra2.Tecnico;
import proyectoprogra2.bd.ConexionBD;
/**
 *
 * @author Usuario
 */
public class TecnicoDAO {
        public ArrayList<Tecnico> listar() throws SQLException {
        ArrayList<Tecnico> lista = new ArrayList<>();
        String sql = "SELECT IdTecnico, Identificacion, Nombre, Especialidad, Telefono, Correo, Estado FROM Tecnicos ORDER BY IdTecnico";
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Tecnico(
                        rs.getInt("IdTecnico"),
                        rs.getString("Identificacion"),
                        rs.getString("Nombre"),
                        rs.getString("Especialidad"),
                        rs.getString("Telefono"),
                        rs.getString("Correo"),
                        rs.getString("Estado")));
            }
        }
        return lista;
    }

    public boolean existe(String identificacion, int idIgnorar) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Tecnicos WHERE Identificacion = ? AND IdTecnico <> ?";
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, identificacion);
            ps.setInt(2, idIgnorar);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public void insertar(Tecnico t) throws SQLException {
        String sql = "INSERT INTO Tecnicos (Identificacion, Nombre, Especialidad, Telefono, Correo, Estado) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, t.getIdentificacion());
            ps.setString(2, t.getNombre());
            ps.setString(3, t.getEspecialidad());
            ps.setString(4, t.getTelefono());
            ps.setString(5, t.getCorreo());
            ps.setString(6, t.getEstado());
            ps.executeUpdate();
        }
    }

    public void actualizar(Tecnico t) throws SQLException {
        String sql = "UPDATE Tecnicos SET Identificacion = ?, Nombre = ?, Especialidad = ?, Telefono = ?, Correo = ?, Estado = ? WHERE IdTecnico = ?";
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, t.getIdentificacion());
            ps.setString(2, t.getNombre());
            ps.setString(3, t.getEspecialidad());
            ps.setString(4, t.getTelefono());
            ps.setString(5, t.getCorreo());
            ps.setString(6, t.getEstado());
            ps.setInt(7, t.getIdTecnico());
            ps.executeUpdate();
        }
    }

    public void eliminar(int idTecnico) throws SQLException {
        String sql = "DELETE FROM Tecnicos WHERE IdTecnico = ?";
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idTecnico);
            ps.executeUpdate();
        }
    }
}
