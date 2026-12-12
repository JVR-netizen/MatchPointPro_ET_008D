package cl.matchpointpro.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Reúne los datos de conexión a la base de datos y entrega conexiones.
 * Ninguna otra clase debe contener estos datos.
 */
public class Conexion {

    // Formato de URL según el motor:
    //   MySQL  -> jdbc:mysql://<servidor>:<puerto>/<base_de_datos>
    private static final String URL = "jdbc:mysql://localhost:3306/matchpointpro";
    private static final String USUARIO = "root";
    private static final String CLAVE = "system";

    private Conexion() {
    }

    /**
     * @return una conexión abierta a la base de datos. Quien la utiliza debe cerrarla.
     * @throws SQLException si no es posible conectarse.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
