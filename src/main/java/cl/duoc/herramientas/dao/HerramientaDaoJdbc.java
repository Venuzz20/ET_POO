package cl.duoc.herramientas.dao;

import cl.duoc.herramientas.exception.DataAccessException;
import cl.duoc.herramientas.model.Categoria;
import cl.duoc.herramientas.model.Electrica;
import cl.duoc.herramientas.model.Herramienta;
import cl.duoc.herramientas.model.Manual;
import cl.duoc.herramientas.model.TipoHerramienta;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación concreta del DAO con JDBC.
 * Todas las sentencias son parametrizadas (?) y las escrituras verifican las filas afectadas.
 * Usa una sola tabla: campos comunes + columna "tipo" + campos específicos opcionales.
 */
public class HerramientaDaoJdbc implements HerramientaDao {

    private static final String SELECT_BASE = """
            SELECT h.id, h.codigo, h.nombre, h.tipo, h.fecha_ingreso, h.garantia_fija, h.valor_reposicion,
                   c.id AS categoria_id, c.nombre AS categoria_nombre
            FROM herramienta h
            JOIN categoria c ON c.id = h.categoria_id""";

    private static final String SQL_LISTAR = SELECT_BASE + " ORDER BY h.codigo";
    private static final String SQL_BUSCAR_CODIGO = SELECT_BASE + " WHERE h.codigo = ?";
    private static final String SQL_INSERTAR = """
            INSERT INTO herramienta (codigo, nombre, tipo, fecha_ingreso, categoria_id, garantia_fija, valor_reposicion)
            VALUES (?, ?, ?, ?, ?, ?, ?)""";
    private static final String SQL_ACTUALIZAR = """
            UPDATE herramienta
            SET codigo = ?, nombre = ?, tipo = ?, fecha_ingreso = ?, categoria_id = ?, garantia_fija = ?, valor_reposicion = ?
            WHERE id = ?""";
    private static final String SQL_ELIMINAR = "DELETE FROM herramienta WHERE id = ?";

    @Override
    public List<Herramienta> listarTodas() {
        List<Herramienta> lista = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al listar herramientas: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public Optional<Herramienta> buscarPorCodigo(String codigo) {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_BUSCAR_CODIGO)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al buscar la herramienta " + codigo + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Herramienta insertar(Herramienta herramienta) {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            asignarParametros(ps, herramienta);
            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new DataAccessException("No se insertó la herramienta (filas afectadas: " + filas + ").");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    herramienta.setId(claves.getLong(1));
                }
            }
            return herramienta;
        } catch (SQLException e) {
            throw new DataAccessException("Error al insertar la herramienta: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean actualizar(Herramienta herramienta) {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR)) {
            asignarParametros(ps, herramienta);
            ps.setLong(8, herramienta.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("Error al actualizar la herramienta: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean eliminar(long id) {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("Error al eliminar la herramienta: " + e.getMessage(), e);
        }
    }

    /** Parámetros 1 a 7, comunes a INSERT y UPDATE. */
    private void asignarParametros(PreparedStatement ps, Herramienta h) throws SQLException {
        ps.setString(1, h.getCodigo());
        ps.setString(2, h.getNombre());
        ps.setString(3, h.getTipo().name());
        ps.setString(4, h.getFechaIngreso().toString());
        ps.setLong(5, h.getCategoria().getId());

        BigDecimal garantia = null;
        BigDecimal reposicion = null;
        if (h instanceof Manual manual) {
            garantia = manual.getGarantiaFija();
        } else if (h instanceof Electrica electrica) {
            reposicion = electrica.getValorReposicion();
        }
        asignarMonto(ps, 6, garantia);
        asignarMonto(ps, 7, reposicion);
    }

    private void asignarMonto(PreparedStatement ps, int indice, BigDecimal valor) throws SQLException {
        if (valor == null) {
            ps.setNull(indice, Types.NUMERIC);
        } else {
            ps.setBigDecimal(indice, valor);
        }
    }

    /** Reconstruye la subclase correcta según la columna "tipo". */
    private Herramienta mapear(ResultSet rs) throws SQLException {
        long id = rs.getLong("id");
        String codigo = rs.getString("codigo");
        String nombre = rs.getString("nombre");
        LocalDate fecha = LocalDate.parse(rs.getString("fecha_ingreso"));
        Categoria categoria = new Categoria(rs.getLong("categoria_id"), rs.getString("categoria_nombre"));
        TipoHerramienta tipo = TipoHerramienta.valueOf(rs.getString("tipo"));

        return switch (tipo) {
            case MANUAL -> new Manual(id, codigo, nombre, fecha, categoria, leerMonto(rs, "garantia_fija"));
            case ELECTRICA -> new Electrica(id, codigo, nombre, fecha, categoria, leerMonto(rs, "valor_reposicion"));
        };
    }

    private BigDecimal leerMonto(ResultSet rs, String columna) throws SQLException {
        String valor = rs.getString(columna);
        return valor == null ? null : new BigDecimal(valor);
    }
}
