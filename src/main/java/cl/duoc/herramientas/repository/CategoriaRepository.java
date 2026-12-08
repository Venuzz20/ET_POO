package cl.duoc.herramientas.repository;

import cl.duoc.herramientas.dao.CategoriaDao;
import cl.duoc.herramientas.model.Categoria;

import java.util.List;

/**
 * Acceso centralizado a las categorías para el controlador.
 */
public class CategoriaRepository {

    private final CategoriaDao dao;

    public CategoriaRepository(CategoriaDao dao) {
        this.dao = dao;
    }

    public List<Categoria> listar() {
        return dao.listarTodas();
    }
}
