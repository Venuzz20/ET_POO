package cl.duoc.herramientas.dao;

import cl.duoc.herramientas.exception.DataAccessException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Centraliza la configuración y la apertura/cierre de conexiones con Oracle.
 * Los datos de conexión deben ser los MISMOS que usan en SQL Developer.
 */
public final class ConexionBD {

    /** Controlador JDBC de Oracle. */
    private static final String DRIVER = "oracle.jdbc.OracleDriver";

    // =====================================================================
    // Datos de conexión del laboratorio (los mismos de SQL Developer).
    // Formato Oracle -> jdbc:oracle:thin:@<servidor>:<puerto>/<servicio>
    // Ninguna otra clase debe contener estos datos.
    // =====================================================================
    private static final String URL = "jdbc:oracle:thin:@localhost:1521:xe";
    private static final String USUARIO = "system";
    private static final String CLAVE = "Siocche.90";

    static {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("No se encontró el controlador JDBC " + DRIVER
                    + ". Revise la dependencia ojdbc11 en el pom.xml.");
        }
    }

    private ConexionBD() {
    }

    /**
     * @return una conexión abierta a la base de datos. Quien la pide debe cerrarla.
     * @throws SQLException si no es posible conectarse.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    /** Cierra cualquier recurso JDBC sin propagar errores de cierre. */
    public static void cerrar(AutoCloseable... recursos) {
        for (AutoCloseable recurso : recursos) {
            if (recurso != null) {
                try {
                    recurso.close();
                } catch (Exception e) {
                    System.err.println("Advertencia al cerrar recurso: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Comprueba que al iniciar la conexión se realize  y que las tablas existen
     * (se crean ejecutando sql/esquema_oracle.sql en SQL Developer)
     */
    public static void verificarConexion() {
        Connection conexion = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            conexion = getConnection();
            st = conexion.createStatement();
            rs = st.executeQuery("SELECT COUNT(*) FROM categoria");
        } catch (SQLException e) {
            if (e.getErrorCode() == 942) { // ORA-00942: la tabla o vista no existe
                throw new DataAccessException("Las tablas no existen. Ejecute sql/esquema_oracle.sql en SQL Developer "
                        + "conectado como " + USUARIO + ".", e);
            }
            throw new DataAccessException("Revise que Oracle esté encendido y que URL, usuario y clave sean "
                    + "correctos (" + URL + ", " + USUARIO + ").\nDetalle: " + e.getMessage(), e);
        } finally {
            cerrar(rs, st, conexion);
        }
    }
}