package cl.duoc.excursiones.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * ÚNICA clase que conoce los datos de conexión del laboratorio.
 * Cada llamada a getConnection() abre una conexión NUEVA; quien la pide
 * la cierra (con try-with-resources).
 */
public final class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/excursiones";
    private static final String USUARIO = "root";
    private static final String CLAVE = "1234";   // <- clave del laboratorio

    private ConexionBD() {
        // Clase de utilidad: no se instancia.
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
