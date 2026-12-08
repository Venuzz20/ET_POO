package cl.duoc.herramientas.dao;

import cl.duoc.herramientas.model.Categoria;

import java.util.List;

/**
 * Contrato de acceso a datos para las categorías.
 */
public interface CategoriaDao {

    List<Categoria> listarTodas();
}
