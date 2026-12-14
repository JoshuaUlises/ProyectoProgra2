/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyectoprogra2.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import proyectoprogra2.Cita;
import proyectoprogra2.bd.ConexionBD;

/**
 *
 * @author Usuario
 */
public class CitaDAO {

    public ArrayList<Cita> listar() throws SQLException {
        ArrayList<Cita> lista = new ArrayList<>();
        String sql = "SELECT c.IdCita, c.Identificacion, cl.Nombre, c.Placa, c.Fecha, c.Hora, "
                + "c.Motivo, c.Estado, c.UsuarioRegistra "
                + "FROM Citas c INNER JOIN Clientes cl ON c.Identificacion = cl.Identificacion "
                + "ORDER BY c.Fecha, c.Hora";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Cita(
                        rs.getInt("IdCita"),
                        rs.getString("Identificacion"),
                        rs.getString("Nombre"),
                        rs.getString("Placa"),
                        rs.getDate("Fecha").toLocalDate(),
                        rs.getTime("Hora").toLocalTime(),
                        rs.getString("Motivo"),
                        rs.getString("Estado"),
                        rs.getString("UsuarioRegistra")));
            }
        }
        return lista;
    }

    public boolean existe(String placa, java.time.LocalDate fecha, java.time.LocalTime hora, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Citas WHERE Placa = ? AND Fecha = ? AND Hora = CAST(? AS TIME) AND IdCita <> ?";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, placa);
            ps.setDate(2, Date.valueOf(fecha));
            ps.setString(3, hora.toString());
            ps.setInt(4, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public void insertar(Cita c) throws SQLException {
        String sql = "INSERT INTO Citas (Identificacion, Placa, Fecha, Hora, Motivo, Estado, UsuarioRegistra) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getIdentificacion());
            ps.setString(2, c.getPlaca());
            ps.setDate(3, Date.valueOf(c.getFecha()));
            ps.setObject(4, c.getHora());
            ps.setString(5, c.getMotivo());
            ps.setString(6, c.getEstado());
            ps.setString(7, c.getUsuarioRegistra());
            ps.executeUpdate();
        }
    }

    public void actualizar(Cita c) throws SQLException {
        String sql = "UPDATE Citas SET Identificacion = ?, Placa = ?, Fecha = ?, Hora = ?, Motivo = ?, Estado = ?, UsuarioRegistra = ? WHERE IdCita = ?";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getIdentificacion());
            ps.setString(2, c.getPlaca());
            ps.setDate(3, Date.valueOf(c.getFecha()));
            ps.setObject(4, c.getHora());
            ps.setString(5, c.getMotivo());
            ps.setString(6, c.getEstado());
            ps.setString(7, c.getUsuarioRegistra());
            ps.setInt(8, c.getIdCita());
            ps.executeUpdate();
        }
    }

    public void eliminar(int idCita) throws SQLException {
        String sql = "DELETE FROM Citas WHERE IdCita = ?";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idCita);
            ps.executeUpdate();
        }
    }
}
