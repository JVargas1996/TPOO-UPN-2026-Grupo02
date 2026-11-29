package mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.Mesero;

public class MeseroDAO {

    public List<Mesero> listar() {
        List<Mesero> lista = new ArrayList<>();
        String sql = "SELECT codigo, nombre, turno FROM mesero ORDER BY codigo";
        try (Connection cn = ConexionMYSQL.obtener();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Mesero(rs.getString("codigo"),
                                     rs.getString("nombre"),
                                     rs.getString("turno")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar meseros", e);
        }
        return lista;
    }

    public void insertar(Mesero m) {
        String sql = "INSERT INTO mesero (codigo, nombre, turno) VALUES (?, ?, ?)";
        try (Connection cn = ConexionMYSQL.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, m.getCodigo());
            ps.setString(2, m.getNombre());
            ps.setString(3, m.getTurno());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar mesero", e);
        }
    }
}