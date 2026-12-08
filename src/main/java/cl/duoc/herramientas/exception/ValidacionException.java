package cl.duoc.herramientas.exception;

/**
 * Se lanza cuando los datos de una herramienta no cumplen las reglas de negocio.
 * Es una excepción verificada: quien llama está obligado a manejarla.
 */
public class ValidacionException extends Exception {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
