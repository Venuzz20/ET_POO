-- Esquema de referencia (SQLite). La aplicación lo crea sola al iniciar (ConexionBD.inicializarEsquema).
-- Estrategia: una sola tabla para la jerarquía (campos comunes + columna "tipo" + campos específicos opcionales).

PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS categoria (
    id     INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT    NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS herramienta (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo           TEXT    NOT NULL UNIQUE,
    nombre           TEXT    NOT NULL,
    tipo             TEXT    NOT NULL CHECK (tipo IN ('MANUAL', 'ELECTRICA')),
    fecha_ingreso    TEXT    NOT NULL,              -- formato ISO aaaa-mm-dd
    categoria_id     INTEGER NOT NULL,
    garantia_fija    NUMERIC,                       -- solo MANUAL
    valor_reposicion NUMERIC,                       -- solo ELECTRICA
    FOREIGN KEY (categoria_id) REFERENCES categoria (id),
    CHECK ((tipo = 'MANUAL'    AND garantia_fija    > 0 AND valor_reposicion IS NULL) OR
           (tipo = 'ELECTRICA' AND valor_reposicion > 0 AND garantia_fija    IS NULL))
);

INSERT INTO categoria (nombre) VALUES ('Construcción'), ('Corte'), ('Jardín'), ('Medición'), ('Perforación');
