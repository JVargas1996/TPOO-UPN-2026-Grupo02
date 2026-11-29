package mysql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionMYSQL {
    private static final String URL =
        "jdbc:mysql://localhost:3306/polleria?useSSL=false&serverTimezone=America/Lima&characterEncoding=UTF-8";
    private static final String USUARIO = "root";
    private static final String CLAVE = "mysql";

    private ConexionMYSQL() {}

    public static Connection obtener() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}