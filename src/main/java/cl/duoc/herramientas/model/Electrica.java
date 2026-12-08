package cl.duoc.herramientas.model;

import cl.duoc.herramientas.exception.ValidacionException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Herramienta eléctrica: su garantía es el 20 % del valor de reposición.
 */
public class Electrica extends Herramienta {

    public static final BigDecimal PORCENTAJE_GARANTIA = new BigDecimal("0.20");

    private BigDecimal valorReposicion;

    public Electrica(String codigo, String nombre, LocalDate fechaIngreso, Categoria categoria,
                     BigDecimal valorReposicion) {
        super(codigo, nombre, fechaIngreso, categoria);
        this.valorReposicion = valorReposicion;
    }

    public Electrica(long id, String codigo, String nombre, LocalDate fechaIngreso, Categoria categoria,
                     BigDecimal valorReposicion) {
        super(id, codigo, nombre, fechaIngreso, categoria);
        this.valorReposicion = valorReposicion;
    }

    /** Regla de negocio: 20 % del valor de reposición, redondeado a pesos. */
    @Override
    public BigDecimal calcularResultado() {
        if (valorReposicion == null) {
            return BigDecimal.ZERO;
        }
        return valorReposicion.multiply(PORCENTAJE_GARANTIA).setScale(0, RoundingMode.HALF_UP);
    }

    @Override
    public String describirCalculo() {
        return "20 % del valor de reposición";
    }

    @Override
    public TipoHerramienta getTipo() {
        return TipoHerramienta.ELECTRICA;
    }

    @Override
    protected void validarDatosEspecificos() throws ValidacionException {
        if (valorReposicion == null) {
            throw new ValidacionException("El valor de reposición es obligatorio para una herramienta eléctrica.");
        }
        if (valorReposicion.signum() <= 0) {
            throw new ValidacionException("El valor de reposición debe ser un número positivo.");
        }
    }

    public BigDecimal getValorReposicion() {
        return valorReposicion;
    }

    public void setValorReposicion(BigDecimal valorReposicion) {
        this.valorReposicion = valorReposicion;
    }
}
