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
import java.sql.Statement;
import java.util.ArrayList;
import proyectoprogra2.LineaRepuesto;
import proyectoprogra2.OrdenServicio;
import proyectoprogra2.Repuesto;
import proyectoprogra2.Servicio;
import proyectoprogra2.bd.ConexionBD;

/**
 *
 * @author Usuario
 */
public class OrdenDAO {

    public ArrayList<OrdenServicio> listar() throws SQLException {
        ArrayList<OrdenServicio> lista = new ArrayList<>();
        String sql = "SELECT o.IdOrden, o.Codigo, o.Identificacion, cl.Nombre AS Cliente, o.Placa, "
                + "o.IdTecnico, t.Nombre AS Tecnico, o.FechaRecepcion, o.Observaciones, o.Estado, o.Total "
                + "FROM OrdenesServicio o "
                + "INNER JOIN Clientes cl ON o.Identificacion = cl.Identificacion "
                + "INNER JOIN Tecnicos t ON o.IdTecnico = t.IdTecnico "
                + "ORDER BY o.IdOrden DESC";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new OrdenServicio(
                        rs.getInt("IdOrden"),
                        rs.getString("Codigo"),
                        rs.getString("Identificacion"),
                        rs.getString("Cliente"),
                        rs.getString("Placa"),
                        rs.getInt("IdTecnico"),
                        rs.getString("Tecnico"),
                        rs.getDate("FechaRecepcion").toLocalDate(),
                        rs.getString("Observaciones"),
                        rs.getString("Estado"),
                        rs.getDouble("Total")));
            }
        }
        return lista;
    }

    public void cargarDetalle(OrdenServicio orden) throws SQLException {
        orden.getServicios().clear();
        orden.getRepuestos().clear();

        String sqlServicios = "SELECT s.Codigo, s.Nombre, s.Descripcion, os.Precio, s.DuracionEstimada, s.Estado "
                + "FROM OrdenServicios os INNER JOIN Servicios s ON os.CodigoServicio = s.Codigo "
                + "WHERE os.IdOrden = ?";
        String sqlRepuestos = "SELECT r.Codigo, r.Nombre, r.Descripcion, orp.Costo, r.Existencia, r.Estado, orp.Cantidad "
                + "FROM OrdenRepuestos orp INNER JOIN Repuestos r ON orp.CodigoRepuesto = r.Codigo "
                + "WHERE orp.IdOrden = ?";

        try (Connection cn = ConexionBD.conectar()) {
            try (PreparedStatement ps = cn.prepareStatement(sqlServicios)) {
                ps.setInt(1, orden.getIdOrden());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        orden.getServicios().add(new Servicio(
                                rs.getString("Codigo"),
                                rs.getString("Nombre"),
                                rs.getString("Descripcion"),
                                rs.getDouble("Precio"),
                                rs.getInt("DuracionEstimada"),
                                rs.getBoolean("Estado")));
                    }
                }
            }
            try (PreparedStatement ps = cn.prepareStatement(sqlRepuestos)) {
                ps.setInt(1, orden.getIdOrden());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Repuesto r = new Repuesto(
                                rs.getString("Codigo"),
                                rs.getString("Nombre"),
                                rs.getString("Descripcion"),
                                rs.getDouble("Costo"),
                                rs.getInt("Existencia"),
                                rs.getBoolean("Estado"));
                        orden.getRepuestos().add(new LineaRepuesto(r, rs.getInt("Cantidad")));
                    }
                }
            }
        }
    }

    public boolean existeCodigo(String codigo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM OrdenesServicio WHERE Codigo = ?";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public void insertar(OrdenServicio orden) throws SQLException {
        String sqlOrden = "INSERT INTO OrdenesServicio (Codigo, Identificacion, Placa, IdTecnico, FechaRecepcion, Observaciones, Estado, Total) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlServicio = "INSERT INTO OrdenServicios (IdOrden, CodigoServicio, Precio) VALUES (?, ?, ?)";
        String sqlRepuesto = "INSERT INTO OrdenRepuestos (IdOrden, CodigoRepuesto, Cantidad, Costo) VALUES (?, ?, ?, ?)";
        String sqlStock = "UPDATE Repuestos SET Existencia = Existencia - ? WHERE Codigo = ? AND Existencia >= ?";

        try (Connection cn = ConexionBD.conectar()) {
            cn.setAutoCommit(false);
            try {
                int idOrden;
                try (PreparedStatement ps = cn.prepareStatement(sqlOrden, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, orden.getCodigo());
                    ps.setString(2, orden.getIdentificacion());
                    ps.setString(3, orden.getPlaca());
                    ps.setInt(4, orden.getIdTecnico());
                    ps.setDate(5, Date.valueOf(orden.getFechaRecepcion()));
                    ps.setString(6, orden.getObservaciones());
                    ps.setString(7, orden.getEstado());
                    ps.setDouble(8, orden.calcularTotal());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        idOrden = rs.getInt(1);
                    }
                }

                for (Servicio s : orden.getServicios()) {
                    try (PreparedStatement ps = cn.prepareStatement(sqlServicio)) {
                        ps.setInt(1, idOrden);
                        ps.setString(2, s.getCodigo());
                        ps.setDouble(3, s.getPrecio());
                        ps.executeUpdate();
                    }
                }

                for (LineaRepuesto linea : orden.getRepuestos()) {
                    Repuesto r = linea.getRepuesto();
                    try (PreparedStatement ps = cn.prepareStatement(sqlRepuesto)) {
                        ps.setInt(1, idOrden);
                        ps.setString(2, r.getCodigo());
                        ps.setInt(3, linea.getCantidad());
                        ps.setDouble(4, r.getPrecio());
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = cn.prepareStatement(sqlStock)) {
                        ps.setInt(1, linea.getCantidad());
                        ps.setString(2, r.getCodigo());
                        ps.setInt(3, linea.getCantidad());
                        if (ps.executeUpdate() == 0) {
                            throw new SQLException("No hay existencia suficiente del repuesto " + r.getNombre() + ".");
                        }
                    }
                }

                cn.commit();
            } catch (SQLException ex) {
                cn.rollback();
                throw ex;
            }
        }
    }

    public void actualizar(OrdenServicio orden) throws SQLException {
        String sql = "UPDATE OrdenesServicio SET Identificacion = ?, Placa = ?, IdTecnico = ?, "
                + "FechaRecepcion = ?, Observaciones = ?, Estado = ? WHERE IdOrden = ?";
        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, orden.getIdentificacion());
            ps.setString(2, orden.getPlaca());
            ps.setInt(3, orden.getIdTecnico());
            ps.setDate(4, Date.valueOf(orden.getFechaRecepcion()));
            ps.setString(5, orden.getObservaciones());
            ps.setString(6, orden.getEstado());
            ps.setInt(7, orden.getIdOrden());
            ps.executeUpdate();
        }
    }

    public void eliminar(OrdenServicio orden) throws SQLException {
        String sqlDevolver = "UPDATE Repuestos SET Existencia = Existencia + ? WHERE Codigo = ?";
        try (Connection cn = ConexionBD.conectar()) {
            cn.setAutoCommit(false);
            try {
                for (LineaRepuesto linea : orden.getRepuestos()) {
                    try (PreparedStatement ps = cn.prepareStatement(sqlDevolver)) {
                        ps.setInt(1, linea.getCantidad());
                        ps.setString(2, linea.getRepuesto().getCodigo());
                        ps.executeUpdate();
                    }
                }
                try (PreparedStatement ps = cn.prepareStatement("DELETE FROM OrdenServicios WHERE IdOrden = ?")) {
                    ps.setInt(1, orden.getIdOrden());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = cn.prepareStatement("DELETE FROM OrdenRepuestos WHERE IdOrden = ?")) {
                    ps.setInt(1, orden.getIdOrden());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = cn.prepareStatement("DELETE FROM OrdenesServicio WHERE IdOrden = ?")) {
                    ps.setInt(1, orden.getIdOrden());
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
