package cl.duoc.herramientas.dao;

import cl.duoc.herramientas.exception.DataAccessException;
import cl.duoc.herramientas.model.Categoria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC del DAO de categorías.
 */
public class CategoriaDaoJdbc implements CategoriaDao {

    private static final String SQL_LISTAR = "SELECT id, nombre FROM categoria ORDER BY nombre";

    @Override
    public List<Categoria> listarTodas() {
        List<Categoria> categorias = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                categorias.add(new Categoria(rs.getLong("id"), rs.getString("nombre")));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al listar categorías: " + e.getMessage(), e);
        }
        return categorias;
    }
}
