package mysql;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import modelo.Proveedor;

public class ProveedorDAO {
    public List<Proveedor> listar() {
        List<Proveedor> lista = new ArrayList<>();
        String sql = "SELECT ruc, razon_social, telefono FROM proveedor ORDER BY ruc";
        try (Connection cn = ConexionMYSQL.obtener();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Proveedor(rs.getString("ruc"), rs.getString("razon_social"), rs.getString("telefono")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar proveedores", e);
        }
        return lista;
    }

    public void insertar(Proveedor p) {
        String sql = "INSERT INTO proveedor (ruc, razon_social, telefono) VALUES (?, ?, ?)";
        try (Connection cn = ConexionMYSQL.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p.getRuc());
            ps.setString(2, p.getRazonSocial());
            ps.setString(3, p.getTelefono());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar proveedor", e);
        }
    }
}