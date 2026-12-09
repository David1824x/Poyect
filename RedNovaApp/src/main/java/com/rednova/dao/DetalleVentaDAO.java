package com.rednova.dao;

import com.rednova.model.DetalleVenta;
import com.rednova.model.ProductoStock;
import com.rednova.util.Conexion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DetalleVentaDAO {

    public List<DetalleVenta> listarTodos() throws SQLException {
        List<DetalleVenta> lista = new ArrayList<>();
        String sql = "SELECT idDetalle, cantidad, precioAplicado, tipoConcepto, horasRentadas, idVenta, idProducto, idEspacio "
                   + "FROM DetalleVenta ORDER BY idDetalle DESC";

        try (Connection conn = Conexion.conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Integer horas = rs.getObject("horasRentadas") != null ? rs.getInt("horasRentadas") : null;
                Integer prod = rs.getObject("idProducto") != null ? rs.getInt("idProducto") : null;
                Integer esp = rs.getObject("idEspacio") != null ? rs.getInt("idEspacio") : null;

                lista.add(new DetalleVenta(
                        rs.getInt("idDetalle"),
                        rs.getInt("cantidad"),
                        rs.getDouble("precioAplicado"),
                        rs.getString("tipoConcepto"),
                        horas,
                        rs.getInt("idVenta"),
                        prod,
                        esp
                ));
            }
        }
        return lista;
    }

    public List<ProductoStock> listarStockProductos() throws SQLException {
        List<ProductoStock> lista = new ArrayList<>();
        String sql = "SELECT claveProducto, nombreProducto, precioUnitario, stockActual, stockMinimo FROM Producto";
        try (Connection conn = Conexion.conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new ProductoStock(
                        rs.getInt("claveProducto"),
                        rs.getString("nombreProducto"),
                        rs.getDouble("precioUnitario"),
                        rs.getInt("stockActual"),
                        rs.getInt("stockMinimo")
                ));
            }
        }
        return lista;
    }

    // Devuelve los mensajes PRINT lanzados por tr_DescontarInventarioVenta
    public String insertar(DetalleVenta d) throws SQLException {
        String sql = "INSERT INTO DetalleVenta (cantidad, precioAplicado, tipoConcepto, horasRentadas, idVenta, idProducto, idEspacio) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, d.getCantidad());
            ps.setDouble(2, d.getPrecioAplicado());
            ps.setString(3, d.getTipoConcepto());

            if (d.getHorasRentadas() != null) ps.setInt(4, d.getHorasRentadas());
            else ps.setNull(4, Types.INTEGER);

            ps.setInt(5, d.getIdVenta());

            if (d.getIdProducto() != null) ps.setInt(6, d.getIdProducto());
            else ps.setNull(6, Types.INTEGER);

            if (d.getIdEspacio() != null) ps.setInt(7, d.getIdEspacio());
            else ps.setNull(7, Types.INTEGER);

            ps.executeUpdate();
            return extraerMensajesTrigger(ps.getWarnings());
        }
    }

    public void actualizar(DetalleVenta d) throws SQLException {
        String sql = "UPDATE DetalleVenta SET cantidad = ?, precioAplicado = ?, tipoConcepto = ?, "
                   + "horasRentadas = ?, idVenta = ?, idProducto = ?, idEspacio = ? WHERE idDetalle = ?";
        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, d.getCantidad());
            ps.setDouble(2, d.getPrecioAplicado());
            ps.setString(3, d.getTipoConcepto());

            if (d.getHorasRentadas() != null) ps.setInt(4, d.getHorasRentadas());
            else ps.setNull(4, Types.INTEGER);

            ps.setInt(5, d.getIdVenta());

            if (d.getIdProducto() != null) ps.setInt(6, d.getIdProducto());
            else ps.setNull(6, Types.INTEGER);

            if (d.getIdEspacio() != null) ps.setInt(7, d.getIdEspacio());
            else ps.setNull(7, Types.INTEGER);

            ps.setInt(8, d.getIdDetalle());
            ps.executeUpdate();
        }
    }

    public String eliminar(int idDetalle) throws SQLException {
        String sql = "DELETE FROM DetalleVenta WHERE idDetalle = ?";
        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idDetalle);
            ps.executeUpdate();
            return extraerMensajesTrigger(ps.getWarnings());
        }
    }

    private String extraerMensajesTrigger(SQLWarning warning) {
        StringBuilder sb = new StringBuilder();
        while (warning != null) {
            if (sb.length() > 0) sb.append("\n");
            sb.append(warning.getMessage());
            warning = warning.getNextWarning();
        }
        return sb.toString();
    }
}