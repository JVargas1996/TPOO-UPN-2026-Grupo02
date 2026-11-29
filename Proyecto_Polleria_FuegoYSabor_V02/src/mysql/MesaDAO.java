package mysql;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import modelo.Mesa;

public class MesaDAO {
    public List<Mesa> listar() {
        List<Mesa> lista = new ArrayList<>();
        String sql = "SELECT numero, capacidad, estado FROM mesa ORDER BY numero";
        try (Connection cn = ConexionMYSQL.obtener();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Mesa m = new Mesa(rs.getInt("numero"), rs.getInt("capacidad"));
                if ("OCUPADA".equalsIgnoreCase(rs.getString("estado"))) {
                    m.ocupar();   // restaura el estado guardado
                }
                lista.add(m);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar mesas", e);
        }
        return lista;
    }

    public void insertar(Mesa m) {
        String sql = "INSERT INTO mesa (numero, capacidad, estado) VALUES (?, ?, ?)";
        try (Connection cn = ConexionMYSQL.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, m.getNumero());
            ps.setInt(2, m.getCapacidad());
            ps.setString(3, m.getEstado());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar mesa", e);
        }
    }
}