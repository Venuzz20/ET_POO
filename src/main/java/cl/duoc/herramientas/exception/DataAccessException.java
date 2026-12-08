package cl.duoc.herramientas.exception;

/**
 * Envuelve los errores de la base de datos (SQLException) para que las capas
 * superiores no dependan de JDBC.
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String mensaje) {
        super(mensaje);
    }

    public DataAccessException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
