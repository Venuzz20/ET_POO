package cl.duoc.herramientas.model;

import cl.duoc.herramientas.exception.ValidacionException;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Herramienta manual: su garantía es un monto fijo ingresado por el usuario.
 */
public class Manual extends Herramienta {

    private BigDecimal garantiaFija;

    public Manual(String codigo, String nombre, LocalDate fechaIngreso, Categoria categoria,
                  BigDecimal garantiaFija) {
        super(codigo, nombre, fechaIngreso, categoria);
        this.garantiaFija = garantiaFija;
    }

    public Manual(long id, String codigo, String nombre, LocalDate fechaIngreso, Categoria categoria,
                  BigDecimal garantiaFija) {
        super(id, codigo, nombre, fechaIngreso, categoria);
        this.garantiaFija = garantiaFija;
    }

    /** Regla de negocio: devuelve la garantía ingresada. */
    @Override
    public BigDecimal calcularResultado() {
        return garantiaFija == null ? BigDecimal.ZERO : garantiaFija;
    }

    @Override
    public String describirCalculo() {
        return "Garantía fija ingresada";
    }

    @Override
    public TipoHerramienta getTipo() {
        return TipoHerramienta.MANUAL;
    }

    @Override
    protected void validarDatosEspecificos() throws ValidacionException {
        if (garantiaFija == null) {
            throw new ValidacionException("La garantía fija es obligatoria para una herramienta manual.");
        }
        if (garantiaFija.signum() <= 0) {
            throw new ValidacionException("La garantía fija debe ser un número positivo.");
        }
    }

    public BigDecimal getGarantiaFija() {
        return garantiaFija;
    }

    public void setGarantiaFija(BigDecimal garantiaFija) {
        this.garantiaFija = garantiaFija;
    }
}
