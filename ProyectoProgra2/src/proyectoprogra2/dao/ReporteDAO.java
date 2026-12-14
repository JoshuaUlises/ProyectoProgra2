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
import proyectoprogra2.bd.ConexionBD;
/**
 *
 * @author Usuario
 */
public class ReporteDAO {
        public ArrayList<Object[]> vehiculosPorCliente() throws SQLException {
        String sql = "SELECT c.Identificacion, c.Nombre, v.Placa, v.Marca, v.Modelo, v.Anio "
                + "FROM Clientes c INNER JOIN Vehiculos v ON c.Identificacion = v.Identificacion "
                + "ORDER BY c.Nombre, v.Placa";
        return consultar(sql, 6);
    }

    public ArrayList<Object[]> ordenesServicio() throws SQLException {
        String sql = "SELECT o.Codigo, c.Nombre, v.Placa, t.Nombre, o.FechaRecepcion, o.Estado, o.Total "
                + "FROM OrdenesServicio o "
                + "INNER JOIN Clientes c ON o.Identificacion = c.Identificacion "
                + "INNER JOIN Vehiculos v ON o.Placa = v.Placa "
                + "INNER JOIN Tecnicos t ON o.IdTecnico = t.IdTecnico "
                + "ORDER BY o.FechaRecepcion DESC";
        return consultar(sql, 7);
    }

    public ArrayList<Object[]> pagosRealizados() throws SQLException {
        String sql = "SELECT o.Codigo, c.Nombre, p.Fecha, p.Monto, p.MetodoPago, p.UsuarioRegistra "
                + "FROM Pagos p "
                + "INNER JOIN OrdenesServicio o ON p.IdOrden = o.IdOrden "
                + "INNER JOIN Clientes c ON o.Identificacion = c.Identificacion "
                + "ORDER BY p.Fecha DESC";
        return consultar(sql, 6);
    }

    private ArrayList<Object[]> consultar(String sql, int columnas) throws SQLException {
        ArrayList<Object[]> filas = new ArrayList<>();
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Object[] fila = new Object[columnas];
                for (int i = 0; i < columnas; i++) {
                    fila[i] = rs.getObject(i + 1);
                }
                filas.add(fila);
            }
        }
        return filas;
    }
}
