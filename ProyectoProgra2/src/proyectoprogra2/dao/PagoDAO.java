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
import proyectoprogra2.Pago;
import proyectoprogra2.bd.ConexionBD;

/**
 *
 * @author Usuario
 */
public class PagoDAO {

    public ArrayList<Pago> listar() throws SQLException {
        ArrayList<Pago> lista = new ArrayList<>();
        String sql = "SELECT p.IdPago, p.IdOrden, o.Codigo, c.Nombre, p.Fecha, p.Monto, p.MetodoPago, p.UsuarioRegistra "
                + "FROM Pagos p "
                + "INNER JOIN OrdenesServicio o ON p.IdOrden = o.IdOrden "
                + "INNER JOIN Clientes c ON o.Identificacion = c.Identificacion "
                + "ORDER BY p.IdPago DESC";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Pago(
                        rs.getInt("IdPago"),
                        rs.getInt("IdOrden"),
                        rs.getString("Codigo"),
                        rs.getString("Nombre"),
                        rs.getDate("Fecha").toLocalDate(),
                        rs.getDouble("Monto"),
                        rs.getString("MetodoPago"),
                        rs.getString("UsuarioRegistra")));
            }
        }
        return lista;
    }

    public boolean existePagoDeOrden(int idOrden) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Pagos WHERE IdOrden = ?";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idOrden);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public void insertar(Pago p) throws SQLException {
        String sqlPago = "INSERT INTO Pagos (IdOrden, Fecha, Monto, MetodoPago, UsuarioRegistra) VALUES (?, ?, ?, ?, ?)";
        String sqlOrden = "UPDATE OrdenesServicio SET Estado = 'Pagada' WHERE IdOrden = ?";
        try (Connection cn = ConexionBD.conectar()) {
            cn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = cn.prepareStatement(sqlPago)) {
                    ps.setInt(1, p.getIdOrden());
                    ps.setDate(2, Date.valueOf(p.getFecha()));
                    ps.setDouble(3, p.getMonto());
                    ps.setString(4, p.getMetodoPago());
                    ps.setString(5, p.getUsuarioRegistra());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = cn.prepareStatement(sqlOrden)) {
                    ps.setInt(1, p.getIdOrden());
                    ps.executeUpdate();
                }
                cn.commit();
            } catch (SQLException ex) {
                cn.rollback();
                throw ex;
            }
        }
    }

    public void actualizar(Pago p) throws SQLException {
        String sql = "UPDATE Pagos SET Fecha = ?, MetodoPago = ?, UsuarioRegistra = ? WHERE IdPago = ?";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(p.getFecha()));
            ps.setString(2, p.getMetodoPago());
            ps.setString(3, p.getUsuarioRegistra());
            ps.setInt(4, p.getIdPago());
            ps.executeUpdate();
        }
    }

    public void eliminar(Pago p) throws SQLException {
        String sqlPago = "DELETE FROM Pagos WHERE IdPago = ?";
        String sqlOrden = "UPDATE OrdenesServicio SET Estado = 'Terminada' WHERE IdOrden = ?";
        try (Connection cn = ConexionBD.conectar()) {
            cn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = cn.prepareStatement(sqlPago)) {
                    ps.setInt(1, p.getIdPago());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = cn.prepareStatement(sqlOrden)) {
                    ps.setInt(1, p.getIdOrden());
                    ps.executeUpdate();
                }
                cn.commit();
            } catch (SQLException ex) {
                cn.rollback();
                throw ex;
            }
        }
    }
}
