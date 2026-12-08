package cl.duoc.herramientas.model;

import java.math.BigDecimal;

/**
 * Interfaz de comportamiento: todo objeto calculable sabe obtener
 * el resultado visible en el listado (la garantía que se informa al cliente).
 */
public interface Calculable {

    BigDecimal calcularResultado();

    /** Explica en palabras cómo se obtuvo el resultado. */
    String describirCalculo();
}
