package mysql;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import modelo.Categoria;
import modelo.Producto;
import modelo.Proveedor;

public class ProductoDAO {

    // Recibe las listas ya cargadas para reutilizar las MISMAS instancias
    public List<Producto> listar(List<Categoria> categorias, List<Proveedor> proveedores) {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT codigo, nombre, precio, stock, estado, cod_categoria, ruc_proveedor FROM producto ORDER BY codigo";
        try (Connection cn = ConexionMYSQL.obtener();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Categoria cat = null;
                for (Categoria c : categorias) {
                    if (c.getCodigo().equals(rs.getString("cod_categoria"))) cat = c;
                }

                Proveedor prov = null;
                String ruc = rs.getString("ruc_proveedor");
                if (ruc != null) {
                    for (Proveedor p : proveedores) {
                        if (p.getRuc().equals(ruc)) prov = p;
                    }
                }

                Producto prod = new Producto(rs.getString("codigo"), rs.getString("nombre"),
                        rs.getDouble("precio"), rs.getInt("stock"), cat, prov);

                if ("BAJA".equalsIgnoreCase(rs.getString("estado"))) {
                    prod.darDeBaja();
                }
                lista.add(prod);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar productos", e);
        }
        return lista;
    }

    private static String estadoDe(Producto p) {
        return p.isDisponible() ? "ACTIVO" : "BAJA";
    }

    public void insertar(Producto p) {
        String sql = "INSERT INTO producto (codigo, nombre, precio, stock, estado, cod_categoria, ruc_proveedor) VALUES (?,?,?,?,?,?,?)";
        try (Connection cn = ConexionMYSQL.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setDouble(3, p.getPrecio());
            ps.setInt(4, p.getStock());
            ps.setString(5, estadoDe(p));
            ps.setString(6, p.getCategoria().getCodigo());
            if (p.getProveedor() != null) ps.setString(7, p.getProveedor().getRuc());
            else ps.setNull(7, Types.CHAR);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar producto", e);
        }
    }

    public void actualizar(Producto p) {
        String sql = "UPDATE producto SET nombre=?, precio=?, stock=?, estado=? WHERE codigo=?";
        try (Connection cn = ConexionMYSQL.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setDouble(2, p.getPrecio());
            ps.setInt(3, p.getStock());
            ps.setString(4, estadoDe(p));
            ps.setString(5, p.getCodigo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar producto", e);
        }
    }
}