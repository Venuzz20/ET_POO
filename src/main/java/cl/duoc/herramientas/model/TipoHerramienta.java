package cl.duoc.herramientas.model;

/**
 * Tipos posibles de herramienta. El código se guarda en la columna "tipo"
 * de la base de datos para reconstruir la subclase correcta al leer.
 */
public enum TipoHerramienta {
    MANUAL("Manual"),
    ELECTRICA("Electrica");

    private final String etiqueta;

    TipoHerramienta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /**
     * Convierte la etiqueta mostrada en pantalla en el tipo.
     * Retorna null cuando la etiqueta no corresponde a ningún tipo (por ejemplo "Todos").
     */
    public static TipoHerramienta desdeEtiqueta(String etiqueta) {
        if (etiqueta == null) {
            return null;
        }
        for (TipoHerramienta tipo : values()) {
            if (tipo.etiqueta.equalsIgnoreCase(etiqueta.trim())) {
                return tipo;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
