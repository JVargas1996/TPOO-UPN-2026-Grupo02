package mysql;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import modelo.Afiliado;
import modelo.DetallePedido;
import modelo.Mesa;
import modelo.Mesero;
import modelo.Pedido;
import modelo.Producto;

public class PedidoDAO {

    public void guardar(Pedido p, List<Producto> productos) {
        try (Connection cn = ConexionMYSQL.obtener()) {
            cn.setAutoCommit(false);
            try {
                // 1. Pedido (inserta o actualiza)
                String sql = "INSERT INTO pedido (codigo, fecha_hora, num_mesa, cod_mesero, dni_afiliado, estado) "
                           + "VALUES (?,?,?,?,?,?) "
                           + "ON DUPLICATE KEY UPDATE num_mesa=VALUES(num_mesa), "
                           + "dni_afiliado=VALUES(dni_afiliado), estado=VALUES(estado)";
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setString(1, p.getCodigo());
                    ps.setTimestamp(2, Timestamp.valueOf(p.getFechaHora()));
                    ps.setInt(3, p.getMesa().getNumero());
                    ps.setString(4, p.getMesero().getCodigo());
                    if (p.getAfiliado() != null) ps.setString(5, p.getAfiliado().getDni());
                    else ps.setNull(5, Types.CHAR);
                    ps.setString(6, p.getEstado());
                    ps.executeUpdate();
                }

                // 2. Detalles: se borran y se vuelven a insertar
                try (PreparedStatement del = cn.prepareStatement("DELETE FROM detalle_pedido WHERE cod_pedido=?")) {
                    del.setString(1, p.getCodigo());
                    del.executeUpdate();
                }
                String sqlDet = "INSERT INTO detalle_pedido (cod_pedido, cod_producto, cantidad, precio_unitario) VALUES (?,?,?,?)";
                try (PreparedStatement ps = cn.prepareStatement(sqlDet)) {
                    for (DetallePedido d : p.getDetalles()) {
                        ps.setString(1, p.getCodigo());
                        ps.setString(2, d.getProducto().getCodigo());
                        ps.setInt(3, d.getCantidad());
                        ps.setDouble(4, d.getPrecioUnitario());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                // 3. Stock de TODOS los productos (cubre también los que se quitaron del pedido)
                try (PreparedStatement ps = cn.prepareStatement("UPDATE producto SET stock=? WHERE codigo=?")) {
                    for (Producto pr : productos) {
                        ps.setInt(1, pr.getStock());
                        ps.setString(2, pr.getCodigo());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                // 4. Estado de la mesa
                try (PreparedStatement ps = cn.prepareStatement("UPDATE mesa SET estado=? WHERE numero=?")) {
                    ps.setString(1, p.getMesa().getEstado());
                    ps.setInt(2, p.getMesa().getNumero());
                    ps.executeUpdate();
                }

                cn.commit();
            } catch (SQLException ex) {
                cn.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar el pedido " + p.getCodigo(), e);
        }
    }

    // Reconstruye los pedidos usando las MISMAS instancias de mesas, meseros, afiliados y productos
    public List<Pedido> listar(List<Mesa> mesas, List<Mesero> meseros,
                               List<Afiliado> afiliados, List<Producto> productos) {
        Map<String, Pedido> mapa = new LinkedHashMap<>();
        try (Connection cn = ConexionMYSQL.obtener()) {

            String sql = "SELECT codigo, fecha_hora, num_mesa, cod_mesero, dni_afiliado, estado FROM pedido ORDER BY fecha_hora, codigo";
            try (PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Mesa mesa = null;
                    for (Mesa m : mesas) if (m.getNumero() == rs.getInt("num_mesa")) mesa = m;

                    Mesero mesero = null;
                    for (Mesero m : meseros) if (m.getCodigo().equals(rs.getString("cod_mesero"))) mesero = m;

                    Afiliado af = null;
                    String dni = rs.getString("dni_afiliado");
                    if (dni != null) for (Afiliado a : afiliados) if (a.getDni().equals(dni)) af = a;

                    LocalDateTime fecha = rs.getTimestamp("fecha_hora").toLocalDateTime();
                    mapa.put(rs.getString("codigo"),
                            Pedido.restaurar(rs.getString("codigo"), fecha, rs.getString("estado"), mesa, mesero, af));
                }
            }

            String sqlDet = "SELECT cod_pedido, cod_producto, cantidad, precio_unitario FROM detalle_pedido ORDER BY cod_pedido";
            try (PreparedStatement ps = cn.prepareStatement(sqlDet); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pedido ped = mapa.get(rs.getString("cod_pedido"));
                    Producto prod = null;
                    for (Producto p : productos) if (p.getCodigo().equals(rs.getString("cod_producto"))) prod = p;
                    if (ped != null && prod != null) {
                        ped.restaurarDetalle(prod, rs.getInt("cantidad"), rs.getDouble("precio_unitario"));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar pedidos", e);
        }
        return new ArrayList<>(mapa.values());
    }
}