package mysql;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import modelo.Afiliado;

public class AfiliadoDAO {
    public List<Afiliado> listar() {
        List<Afiliado> lista = new ArrayList<>();
        String sql = "SELECT dni, nombre, telefono, descuento FROM afiliado ORDER BY nombre";
        try (Connection cn = ConexionMYSQL.obtener();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Afiliado(rs.getString("dni"), rs.getString("nombre"),
                        rs.getString("telefono"), rs.getDouble("descuento")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar afiliados", e);
        }
        return lista;
    }

    public void insertar(Afiliado a) {
        String sql = "INSERT INTO afiliado (dni, nombre, telefono, descuento) VALUES (?, ?, ?, ?)";
        try (Connection cn = ConexionMYSQL.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, a.getDni());
            ps.setString(2, a.getNombre());
            ps.setString(3, a.getTelefono());
            ps.setDouble(4, a.getPorcentajeDescuento());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar afiliado", e);
        }
    }
}