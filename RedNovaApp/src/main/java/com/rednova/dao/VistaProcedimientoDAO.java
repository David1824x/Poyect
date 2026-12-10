package com.rednova.dao;

import com.rednova.model.ClienteCompraRelevante;
import com.rednova.model.TicketVenta;
import com.rednova.util.Conexion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VistaProcedimientoDAO {

    public List<ClienteCompraRelevante> consultarVistaClientes() throws SQLException {
        List<ClienteCompraRelevante> lista = new ArrayList<>();
        String sql = "SELECT numeroControl, NombreCompleto, TipoUsuario, TotalVisitasOVentas, DineroTotalGastado "
                   + "FROM vistaClientesComprasRelevantes ORDER BY DineroTotalGastado DESC";

        try (Connection conn = Conexion.conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new ClienteCompraRelevante(
                        rs.getString("numeroControl"),
                        rs.getString("NombreCompleto"),
                        rs.getString("TipoUsuario"),
                        rs.getInt("TotalVisitasOVentas"),
                        rs.getDouble("DineroTotalGastado")
                ));
            }
        }
        return lista;
    }

    public List<TicketVenta> listarTickets(String numeroControl) throws SQLException {
        List<TicketVenta> lista = new ArrayList<>();
        boolean filtrar = numeroControl != null && !numeroControl.trim().isEmpty();

        // Calcula el ID de venta máximo por cada cliente sin importar si está filtrado o no
        String sql = "SELECT idVenta, numeroControlCliente, CONVERT(VARCHAR(19), fechaVenta, 120) AS fechaVenta, "
                   + "subtotal, total, metodoPago, "
                   + "MAX(idVenta) OVER (PARTITION BY numeroControlCliente) AS maxIdVentaCliente "
                   + "FROM Venta "
                   + (filtrar ? "WHERE numeroControlCliente = ? " : "")
                   + "ORDER BY idVenta DESC";

        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (filtrar) {
                ps.setString(1, numeroControl.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new TicketVenta(
                            rs.getInt("idVenta"),
                            rs.getString("numeroControlCliente"),
                            rs.getString("fechaVenta"),
                            rs.getDouble("subtotal"),
                            rs.getDouble("total"),
                            rs.getString("metodoPago"),
                            rs.getInt("maxIdVentaCliente")
                    ));
                }
            }
        }
        return lista;
    }

    public String ejecutarAgregarProductoVenta(int idVenta, int idProducto, int cantidad) throws SQLException {
        try (Connection conn = Conexion.conectar()) {
            // Respaldo de seguridad en DAO: valida que idVenta sea el máximo del cliente
            String sqlValidar = "SELECT v1.numeroControlCliente, "
                              + "(SELECT MAX(v2.idVenta) FROM Venta v2 WHERE v2.numeroControlCliente = v1.numeroControlCliente) AS maxVenta "
                              + "FROM Venta v1 WHERE v1.idVenta = ?";
            try (PreparedStatement psVal = conn.prepareStatement(sqlValidar)) {
                psVal.setInt(1, idVenta);
                try (ResultSet rs = psVal.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("El ticket #" + idVenta + " no existe.");
                    }
                    String cliente = rs.getString("numeroControlCliente");
                    int maxVenta = rs.getInt("maxVenta");
                    if (idVenta != maxVenta) {
                        throw new SQLException("No se puede modificar el ticket #" + idVenta
                                + " porque no es la última venta de " + cliente
                                + " (último ticket: #" + maxVenta + ").");
                    }
                }
            }

            String sql = "{call sp_AgregarProductoVenta(?, ?, ?)}";
            List<String> mensajes = new ArrayList<>();

            try (CallableStatement cs = conn.prepareCall(sql)) {
                cs.setInt(1, idVenta);
                cs.setInt(2, idProducto);
                cs.setInt(3, cantidad);

                boolean tieneResultados = cs.execute();
                while (true) {
                    recolectarWarnings(cs.getWarnings(), mensajes);
                    cs.clearWarnings();
                    if (!tieneResultados && cs.getUpdateCount() == -1) {
                        break;
                    }
                    tieneResultados = cs.getMoreResults();
                }
                recolectarWarnings(cs.getWarnings(), mensajes);
                recolectarWarnings(conn.getWarnings(), mensajes);
            }

            return mensajes.isEmpty() ? "Procedimiento ejecutado sin mensajes." : String.join("\n", mensajes);
        }
    }

    private void recolectarWarnings(SQLWarning warning, List<String> mensajes) {
        while (warning != null) {
            String msg = warning.getMessage();
            if (msg != null && !msg.trim().isEmpty() && !mensajes.contains(msg.trim())) {
                mensajes.add(msg.trim());
            }
            warning = warning.getNextWarning();
        }
    }
}