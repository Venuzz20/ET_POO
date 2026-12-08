package cl.duoc.herramientas.repository;

import cl.duoc.herramientas.dao.HerramientaDao;
import cl.duoc.herramientas.exception.DataAccessException;
import cl.duoc.herramientas.exception.ValidacionException;
import cl.duoc.herramientas.model.Herramienta;
import cl.duoc.herramientas.model.TipoHerramienta;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Centraliza las operaciones sobre la colección de herramientas.
 * Depende de la interfaz HerramientaDao: no sabe si los datos vienen de SQLite, MySQL u otra fuente.
 * El controlador solo conversa con esta clase.
 */
public class HerramientaRepository {

    private final HerramientaDao dao;
    private final List<Herramienta> herramientas = new ArrayList<>();

    public HerramientaRepository(HerramientaDao dao) {
        this.dao = dao;
    }

    /** Vuelve a leer todas las herramientas desde la base de datos. */
    public void recargar() {
        herramientas.clear();
        herramientas.addAll(dao.listarTodas());
    }

    /** Copia de solo lectura de la colección actual. */
    public List<Herramienta> listar() {
        return Collections.unmodifiableList(new ArrayList<>(herramientas));
    }

    /** Búsqueda exacta por código (consulta parametrizada en la base de datos). */
    public Optional<Herramienta> buscar(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return Optional.empty();
        }
        return dao.buscarPorCodigo(codigo.trim().toUpperCase());
    }

    /** Sobrecarga: búsqueda por texto y tipo sobre la colección (tipo null = todos). */
    public List<Herramienta> buscar(String texto, TipoHerramienta tipo) {
        List<Herramienta> resultado = new ArrayList<>();
        for (Herramienta h : herramientas) {
            if (h.coincideCon(texto, tipo)) {
                resultado.add(h);
            }
        }
        return resultado;
    }

    /**
     * Inserta (id = 0) o actualiza (id > 0) una herramienta después de validarla.
     */
    public void guardar(Herramienta herramienta) throws ValidacionException {
        validar(herramienta);
        if (herramienta.getId() == 0) {
            herramientas.add(dao.insertar(herramienta));
        } else {
            if (!dao.actualizar(herramienta)) {
                throw new DataAccessException("No se encontró la herramienta a actualizar (id "
                        + herramienta.getId() + "). Puede que otro usuario la haya eliminado.");
            }
            herramientas.replaceAll(h -> h.getId() == herramienta.getId() ? herramienta : h);
        }
    }

    public void eliminar(Herramienta herramienta) {
        if (!dao.eliminar(herramienta.getId())) {
            throw new DataAccessException("No se eliminó la herramienta " + herramienta.getCodigo()
                    + ": ya no existe en la base de datos.");
        }
        herramientas.removeIf(h -> h.getId() == herramienta.getId());
    }

    /**
     * Polimorfismo: cada elemento calcula su resultado según su subtipo
     * (Manual devuelve la garantía fija, Electrica el 20 % de reposición).
     */
    public BigDecimal calcularTotalResultados(Collection<? extends Herramienta> coleccion) {
        BigDecimal total = BigDecimal.ZERO;
        for (Herramienta h : coleccion) {
            total = total.add(h.calcularResultado());
        }
        return total;
    }

    public Map<TipoHerramienta, Integer> contarPorTipo(Collection<? extends Herramienta> coleccion) {
        Map<TipoHerramienta, Integer> conteo = new EnumMap<>(TipoHerramienta.class);
        for (TipoHerramienta tipo : TipoHerramienta.values()) {
            conteo.put(tipo, 0);
        }
        for (Herramienta h : coleccion) {
            conteo.merge(h.getTipo(), 1, Integer::sum);
        }
        return conteo;
    }

    private void validar(Herramienta herramienta) throws ValidacionException {
        herramienta.validar(); // reglas comunes + reglas del subtipo
        Optional<Herramienta> existente = buscar(herramienta.getCodigo());
        if (existente.isPresent() && existente.get().getId() != herramienta.getId()) {
            throw new ValidacionException("Ya existe una herramienta con el código "
                    + herramienta.getCodigo() + ". Use otro código.");
        }
    }
}
