package Conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {

    private static final String URL = "jdbc:mysql://localhost:3306/registro";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    protected Connection con;

    // Quien abre la conexion debe llamar a cerrarConexion() en un finally
    protected void abrirConexion() throws SQLException {
        cerrarConexion();
        con = DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    protected void cerrarConexion() {

        if (con == null) {
            return;
        }
        try {
            con.close();
        } catch (SQLException e) {
            System.err.println("No se pudo cerrar la conexion: " + e.getMessage());
        } finally {
            con = null;
        }
    }
}
