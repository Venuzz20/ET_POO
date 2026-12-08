package cl.duoc.herramientas.dao;

import cl.duoc.herramientas.exception.DataAccessException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

/**
 * Centraliza la configuración y la apertura/cierre de conexiones con la base de datos.
 * Todos los parámetros de conexión están SOLO en esta clase.
 */
public final class ConexionBD {

    /** Controlador JDBC del sistema gestor (SQLite). */
    private static final String DRIVER = "org.sqlite.JDBC";

    /** El archivo se crea automáticamente en la carpeta desde donde se ejecuta el proyecto. */
    private static final String URL = "jdbc:sqlite:inventario_herramientas.db";

    static {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("No se encontró el controlador JDBC " + DRIVER
                    + ". Revise la dependencia sqlite-jdbc en el pom.xml.");
        }
    }

    private ConexionBD() {
    }

    /** Abre una nueva conexión. Quien la pide debe cerrarla (try-with-resources). */
    public static Connection obtenerConexion() throws SQLException {
        Connection conexion = DriverManager.getConnection(URL);
        try (Statement st = conexion.createStatement()) {
            // SQLite necesita activar las claves foráneas en cada conexión.
            st.execute("PRAGMA foreign_keys = ON");
        }
        return conexion;
    }

    /** Cierra cualquier recurso JDBC sin propagar errores de cierre. */
    public static void cerrar(AutoCloseable... recursos) {
        for (AutoCloseable recurso : recursos) {
            if (recurso != null) {
                try {
                    recurso.close();
                } catch (Exception e) {
                    System.err.println("Advertencia al cerrar recurso: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Crea las tablas si no existen y carga datos iniciales la primera vez.
     */
    public static void inicializarEsquema() {
        String sqlCategoria = """
                CREATE TABLE IF NOT EXISTS categoria (
                    id     INTEGER PRIMARY KEY AUTOINCREMENT,
                    nombre TEXT    NOT NULL UNIQUE
                )""";
        String sqlHerramienta = """
                CREATE TABLE IF NOT EXISTS herramienta (
                    id               INTEGER PRIMARY KEY AUTOINCREMENT,
                    codigo           TEXT    NOT NULL UNIQUE,
                    nombre           TEXT    NOT NULL,
                    tipo             TEXT    NOT NULL CHECK (tipo IN ('MANUAL', 'ELECTRICA')),
                    fecha_ingreso    TEXT    NOT NULL,
                    categoria_id     INTEGER NOT NULL,
                    garantia_fija    NUMERIC,
                    valor_reposicion NUMERIC,
                    FOREIGN KEY (categoria_id) REFERENCES categoria (id),
                    CHECK ((tipo = 'MANUAL'    AND garantia_fija    > 0 AND valor_reposicion IS NULL) OR
                           (tipo = 'ELECTRICA' AND valor_reposicion > 0 AND garantia_fija    IS NULL))
                )""";

        Connection conexion = null;
        Statement st = null;
        try {
            conexion = obtenerConexion();
            st = conexion.createStatement();
            st.execute(sqlCategoria);
            st.execute(sqlHerramienta);
            cargarDatosIniciales(conexion);
        } catch (SQLException e) {
            throw new DataAccessException("No se pudo inicializar la base de datos: " + e.getMessage(), e);
        } finally {
            cerrar(st, conexion);
        }
    }

    private static void cargarDatosIniciales(Connection conexion) throws SQLException {
        if (contarFilas(conexion, "categoria") == 0) {
            String[] categorias = {"Construcción", "Corte", "Jardín", "Medición", "Perforación"};
            try (PreparedStatement ps = conexion.prepareStatement("INSERT INTO categoria (nombre) VALUES (?)")) {
                for (String nombre : categorias) {
                    ps.setString(1, nombre);
                    ps.executeUpdate();
                }
            }
        }
        if (contarFilas(conexion, "herramienta") == 0) {
            String sql = """
                    INSERT INTO herramienta (codigo, nombre, tipo, fecha_ingreso, categoria_id, garantia_fija, valor_reposicion)
                    VALUES (?, ?, ?, ?, (SELECT id FROM categoria WHERE nombre = ?), ?, ?)""";
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                insertarEjemplo(ps, "A-01", "Ejemplo A", "MANUAL", "Construcción", 5000, null);
                insertarEjemplo(ps, "B-02", "Ejemplo B", "ELECTRICA", "Perforación", null, 100000);
            }
        }
    }

    private static void insertarEjemplo(PreparedStatement ps, String codigo, String nombre, String tipo,
                                        String categoria, Integer garantia, Integer reposicion) throws SQLException {
        ps.setString(1, codigo);
        ps.setString(2, nombre);
        ps.setString(3, tipo);
        ps.setString(4, LocalDate.now().toString());
        ps.setString(5, categoria);
        ps.setObject(6, garantia);
        ps.setObject(7, reposicion);
        ps.executeUpdate();
    }

    private static int contarFilas(Connection conexion, String tabla) throws SQLException {
        // El nombre de tabla es una constante interna, no un dato ingresado por el usuario.
        try (Statement st = conexion.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + tabla)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
