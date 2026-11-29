package mysql;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import modelo.Comprobante;
import modelo.MetodoPago;
import modelo.Pedido;

public class ComprobanteDAO {

    public void insertar(Comprobante c) {
        String sql = "INSERT INTO comprobante (numero, tipo, fecha_emision, cod_pedido, cod_metodo, subtotal, descuento, igv, total) "
                   + "VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection cn = ConexionMYSQL.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getNumero());
            ps.setString(2, c.getTipo());
            ps.setTimestamp(3, Timestamp.valueOf(c.getFechaEmision()));
            ps.setString(4, c.getPedido().getCodigo());
            ps.setString(5, c.getMetodoPago().getCodigo());
            ps.setDouble(6, c.getSubtotal());
            ps.setDouble(7, c.getDescuento());
            ps.setDouble(8, c.getIgv());
            ps.setDouble(9, c.getTotal());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar comprobante", e);
        }
    }

    public List<Comprobante> listar(List<Pedido> pedidos, List<MetodoPago> metodos) {
        List<Comprobante> lista = new ArrayList<>();
        String sql = "SELECT numero, tipo, fecha_emision, cod_pedido, cod_metodo, subtotal, descuento, igv, total "
                   + "FROM comprobante ORDER BY fecha_emision, numero";
        try (Connection cn = ConexionMYSQL.obtener();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Pedido ped = null;
                for (Pedido p : pedidos) if (p.getCodigo().equals(rs.getString("cod_pedido"))) ped = p;

                MetodoPago mp = null;
                for (MetodoPago m : metodos) if (m.getCodigo().equals(rs.getString("cod_metodo"))) mp = m;

                lista.add(Comprobante.restaurar(rs.getString("numero"), rs.getString("tipo"),
                        rs.getTimestamp("fecha_emision").toLocalDateTime(), ped, mp,
                        rs.getDouble("subtotal"), rs.getDouble("descuento"),
                        rs.getDouble("igv"), rs.getDouble("total")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar comprobantes", e);
        }
        return lista;
    }
}