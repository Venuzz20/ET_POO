package cl.duoc.herramientas.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Utilidades de formato para montos en pesos chilenos y fechas.
 */
public final class Formato {

    public static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private static final Locale CHILE = Locale.forLanguageTag("es-CL");

    private Formato() {
    }

    /** 5000 -> "$5.000" */
    public static String moneda(BigDecimal valor) {
        if (valor == null) {
            return "-";
        }
        DecimalFormat formato = new DecimalFormat("$#,##0", DecimalFormatSymbols.getInstance(CHILE));
        formato.setRoundingMode(RoundingMode.HALF_UP);
        return formato.format(valor);
    }

    public static String fecha(LocalDate fecha) {
        return fecha == null ? "" : fecha.format(FORMATO_FECHA);
    }

    /**
     * Convierte el texto de un campo en monto. Acepta "5000", "5.000" o "$5.000".
     * El punto se toma como separador de miles y la coma como decimal.
     *
     * @throws NumberFormatException si el texto no representa un número
     */
    public static BigDecimal parsearMonto(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new NumberFormatException("Monto vacío");
        }
        String limpio = texto.trim()
                .replace("$", "")
                .replace(" ", "")
                .replace(".", "")
                .replace(',', '.');
        return new BigDecimal(limpio);
    }
}
