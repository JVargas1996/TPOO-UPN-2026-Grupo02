package mysql;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import modelo.MetodoPago;

public class MetodoPagoDAO {
    public List<MetodoPago> listar() {
        List<MetodoPago> lista = new ArrayList<>();
        String sql = "SELECT codigo, nombre, activo FROM metodo_pago ORDER BY codigo";
        try (Connection cn = ConexionMYSQL.obtener();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                MetodoPago mp = new MetodoPago(rs.getString("codigo"), rs.getString("nombre"));
                mp.setActivo(rs.getBoolean("activo"));
                lista.add(mp);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar métodos de pago", e);
        }
        return lista;
    }

    public void insertar(MetodoPago mp) {
        String sql = "INSERT INTO metodo_pago (codigo, nombre, activo) VALUES (?, ?, ?)";
        try (Connection cn = ConexionMYSQL.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, mp.getCodigo());
            ps.setString(2, mp.getNombre());
            ps.setBoolean(3, mp.isActivo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar método de pago", e);
        }
    }
}