package com.rednova.dao;

import com.rednova.model.BitacoraLog;
import com.rednova.model.CategoriaItem;
import com.rednova.model.Producto;
import com.rednova.util.Conexion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {

    public List<Producto> listarTodos() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT p.claveProducto, p.nombreProducto, p.idCategoria, c.nombreCategoria, "
                   + "p.precioUnitario, p.costoUnitario, p.stockMinimo, p.stockActual "
                   + "FROM Producto p "
                   + "INNER JOIN Categoria c ON p.idCategoria = c.idCategoria "
                   + "ORDER BY p.claveProducto ASC";

        try (Connection conn = Conexion.conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Producto(
                        rs.getInt("claveProducto"),
                        rs.getString("nombreProducto"),
                        rs.getInt("idCategoria"),
                        rs.getString("nombreCategoria"),
                        rs.getDouble("precioUnitario"),
                        rs.getDouble("costoUnitario"),
                        rs.getInt("stockMinimo"),
                        rs.getInt("stockActual")
                ));
            }
        }
        return lista;
    }

    public List<CategoriaItem> listarCategorias() throws SQLException {
        List<CategoriaItem> lista = new ArrayList<>();
        String sql = "SELECT idCategoria, nombreCategoria FROM Categoria ORDER BY idCategoria ASC";

        try (Connection conn = Conexion.conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new CategoriaItem(
                        rs.getInt("idCategoria"),
                        rs.getString("nombreCategoria")
                ));
            }
        }
        return lista;
    }

    public List<BitacoraLog> listarBitacoraProducto() throws SQLException {
        List<BitacoraLog> lista = new ArrayList<>();
        String sql = "SELECT TOP 20 idLog, accion, tablaAfectada, descripcionDetallada, "
                   + "CONVERT(VARCHAR(19), fechaHora, 120) AS fechaHora "
                   + "FROM BitacoraSistema "
                   + "WHERE tablaAfectada = 'Producto' "
                   + "ORDER BY idLog DESC";

        try (Connection conn = Conexion.conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new BitacoraLog(
                        rs.getInt("idLog"),
                        rs.getString("accion"),
                        rs.getString("tablaAfectada"),
                        rs.getString("descripcionDetallada"),
                        rs.getString("fechaHora")
                ));
            }
        }
        return lista;
    }

    public String insertar(Producto p) throws SQLException {
        String sql = "INSERT INTO Producto (nombreProducto, idCategoria, precioUnitario, costoUnitario, stockMinimo, stockActual) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNombreProducto());
            ps.setInt(2, p.getIdCategoria());
            ps.setDouble(3, p.getPrecioUnitario());
            ps.setDouble(4, p.getCostoUnitario());
            ps.setInt(5, p.getStockMinimo());
            ps.setInt(6, p.getStockActual());

            ps.executeUpdate();
            return extraerMensajes(ps.getWarnings(), conn.getWarnings());
        }
    }

    public String actualizar(Producto p) throws SQLException {
        String sql = "UPDATE Producto SET nombreProducto = ?, idCategoria = ?, precioUnitario = ?, "
                   + "costoUnitario = ?, stockMinimo = ?, stockActual = ? WHERE claveProducto = ?";
        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNombreProducto());
            ps.setInt(2, p.getIdCategoria());
            ps.setDouble(3, p.getPrecioUnitario());
            ps.setDouble(4, p.getCostoUnitario());
            ps.setInt(5, p.getStockMinimo());
            ps.setInt(6, p.getStockActual());
            ps.setInt(7, p.getClaveProducto());

            ps.executeUpdate();
            return extraerMensajes(ps.getWarnings(), conn.getWarnings());
        }
    }

    public String eliminar(int claveProducto) throws SQLException {
        String sql = "DELETE FROM Producto WHERE claveProducto = ?";
        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, claveProducto);
            ps.executeUpdate();
            return extraerMensajes(ps.getWarnings(), conn.getWarnings());
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 547) {
                throw new SQLException("No se puede eliminar el producto #" + claveProducto
                        + " porque ya tiene ventas o movimientos de inventario registrados.");
            }
            throw ex;
        }
    }

    private String extraerMensajes(SQLWarning... warnings) {
        List<String> mensajes = new ArrayList<>();
        for (SQLWarning w : warnings) {
            while (w != null) {
                String msg = w.getMessage();
                if (msg != null && !msg.trim().isEmpty() && !mensajes.contains(msg.trim())) {
                    mensajes.add(msg.trim());
                }
                w = w.getNextWarning();
            }
        }
        return String.join("\n", mensajes);
    }
}