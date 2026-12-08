package cl.duoc.herramientas.model;

import cl.duoc.herramientas.exception.ValidacionException;
import cl.duoc.herramientas.util.Formato;

import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Clase abstracta con los atributos comunes de toda herramienta arrendable.
 * No se puede instanciar: siempre se crea un Manual o una Electrica.
 */
public abstract class Herramienta implements Calculable {

    private static final Pattern PATRON_CODIGO = Pattern.compile("^[A-Z0-9-]{3,15}$");

    private long id;
    private String codigo;
    private String nombre;
    private LocalDate fechaIngreso;
    private Categoria categoria;

    /** Constructor para herramientas nuevas (aún sin id de la base de datos). */
    protected Herramienta(String codigo, String nombre, LocalDate fechaIngreso, Categoria categoria) {
        this(0L, codigo, nombre, fechaIngreso, categoria);
    }

    /** Constructor para herramientas leídas desde la base de datos. */
    protected Herramienta(long id, String codigo, String nombre, LocalDate fechaIngreso, Categoria categoria) {
        this.id = id;
        setCodigo(codigo);
        this.nombre = nombre;
        this.fechaIngreso = fechaIngreso;
        this.categoria = categoria;
    }

    // ---------- Comportamiento que cada subclase redefine ----------

    public abstract TipoHerramienta getTipo();

    /** Validaciones propias de cada subtipo (se llama desde validar()). */
    protected abstract void validarDatosEspecificos() throws ValidacionException;

    // ---------- Reglas comunes ----------

    /**
     * Valida los datos comunes y luego delega en la subclase (patrón plantilla).
     * Lanza ValidacionException con un mensaje que indica qué corregir.
     */
    public final void validar() throws ValidacionException {
        if (codigo == null || codigo.isBlank()) {
            throw new ValidacionException("El código es obligatorio.");
        }
        if (!esCodigoValido(codigo)) {
            throw new ValidacionException("El código solo admite letras, números y guion (3 a 15 caracteres). Ej: A-01.");
        }
        if (nombre == null || nombre.trim().length() < 3) {
            throw new ValidacionException("El nombre es obligatorio y debe tener al menos 3 caracteres.");
        }
        if (categoria == null) {
            throw new ValidacionException("Debe seleccionar una categoría.");
        }
        if (fechaIngreso == null) {
            throw new ValidacionException("La fecha de ingreso es obligatoria.");
        }
        if (fechaIngreso.isAfter(LocalDate.now())) {
            throw new ValidacionException("La fecha de ingreso no puede ser futura.");
        }
        validarDatosEspecificos();
    }

    public static boolean esCodigoValido(String codigo) {
        return codigo != null && PATRON_CODIGO.matcher(codigo.trim().toUpperCase()).matches();
    }

    /** Búsqueda por texto en código, nombre o categoría. */
    public boolean coincideCon(String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String buscado = texto.trim().toLowerCase();
        return codigo.toLowerCase().contains(buscado)
                || nombre.toLowerCase().contains(buscado)
                || (categoria != null && categoria.getNombre().toLowerCase().contains(buscado));
    }

    /** Sobrecarga: misma búsqueda, pero además filtrando por tipo (null = todos). */
    public boolean coincideCon(String texto, TipoHerramienta tipo) {
        boolean tipoCoincide = (tipo == null) || getTipo() == tipo;
        return tipoCoincide && coincideCon(texto);
    }

    public String getResultadoFormateado() {
        return Formato.moneda(calcularResultado());
    }

    // ---------- Métodos de acceso ----------

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    /** El código se normaliza siempre en mayúsculas y sin espacios en los extremos. */
    public void setCodigo(String codigo) {
        this.codigo = (codigo == null) ? null : codigo.trim().toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = (nombre == null) ? null : nombre.trim();
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    @Override
    public String toString() {
        return String.format("%s - %s (%s) -> %s", codigo, nombre, getTipo(), getResultadoFormateado());
    }
}
