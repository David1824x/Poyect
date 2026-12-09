package com.rednova.dao;

import com.rednova.model.ClienteCompraRelevante;
import com.rednova.model.TicketVenta;
import com.rednova.util.Conexion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VistaProcedimientoDAO {

    // Consulta directa a la vista vistaClientesComprasRelevantes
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

    // Lista todos los tickets o filtra los de un cliente seleccionado en la vista
    public List<TicketVenta> listarTickets(String numeroControl) throws SQLException {
        List<TicketVenta> lista = new ArrayList<>();
        boolean filtrar = numeroControl != null && !numeroControl.trim().isEmpty();
        String sql = "SELECT idVenta, numeroControlCliente, CONVERT(VARCHAR(19), fechaVenta, 120) AS fechaVenta, "
                   + "subtotal, total, metodoPago FROM Venta "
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
                            rs.getString("metodoPago")
                    ));
                }
            }
        }
        return lista;
    }

    // Ejecuta el procedimiento almacenado sp_AgregarProductoVenta y captura sus PRINT
    public String ejecutarAgregarProductoVenta(int idVenta, int idProducto, int cantidad) throws SQLException {
        String sql = "{call sp_AgregarProductoVenta(?, ?, ?)}";
        List<String> mensajes = new ArrayList<>();

        try (Connection conn = Conexion.conectar();
             CallableStatement cs = conn.prepareCall(sql)) {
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
        }

        return mensajes.isEmpty() ? "Procedimiento ejecutado sin mensajes." : String.join("\n", mensajes);
    }

    private void recolectarWarnings(SQLWarning warning, List<String> mensajes) {
        while (warning != null) {
            String msg = warning.getMessage();
            if (msg != null && !msg.trim().isEmpty() && !mensajes.contains(msg)) {
                mensajes.add(msg);
            }
            warning = warning.getNextWarning();
        }
    }
}