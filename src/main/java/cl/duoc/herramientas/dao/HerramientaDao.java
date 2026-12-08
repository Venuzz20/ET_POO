package cl.duoc.herramientas.dao;

import cl.duoc.herramientas.model.Herramienta;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos para las herramientas.
 * El Repository depende de esta interfaz, no de la implementación concreta.
 */
public interface HerramientaDao {

    List<Herramienta> listarTodas();

    Optional<Herramienta> buscarPorCodigo(String codigo);

    /** Inserta y retorna la herramienta con el id generado. */
    Herramienta insertar(Herramienta herramienta);

    /** @return true si se actualizó exactamente una fila */
    boolean actualizar(Herramienta herramienta);

    /** @return true si se eliminó exactamente una fila */
    boolean eliminar(long id);
}
