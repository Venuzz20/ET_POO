-- Alternativa para MySQL (solo si el docente pide MySQL en vez de SQLite).
-- Para usarla: cambiar la dependencia a com.mysql:mysql-connector-j, el DRIVER/URL en ConexionBD
-- (com.mysql.cj.jdbc.Driver / jdbc:mysql://localhost:3306/inventario_herramientas + usuario y clave),
-- "requires mysql.connector.j" en module-info, y quitar inicializarEsquema() o adaptar su SQL.

CREATE DATABASE IF NOT EXISTS inventario_herramientas CHARACTER SET utf8mb4;
USE inventario_herramientas;

CREATE TABLE IF NOT EXISTS categoria (
    id     BIGINT       AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(60)  NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS herramienta (
    id               BIGINT        AUTO_INCREMENT PRIMARY KEY,
    codigo           VARCHAR(15)   NOT NULL UNIQUE,
    nombre           VARCHAR(100)  NOT NULL,
    tipo             ENUM('MANUAL', 'ELECTRICA') NOT NULL,
    fecha_ingreso    DATE          NOT NULL,
    categoria_id     BIGINT        NOT NULL,
    garantia_fija    DECIMAL(12,0) NULL,
    valor_reposicion DECIMAL(12,0) NULL,
    CONSTRAINT fk_herramienta_categoria FOREIGN KEY (categoria_id) REFERENCES categoria (id),
    CONSTRAINT chk_campos_por_tipo CHECK (
        (tipo = 'MANUAL'    AND garantia_fija    > 0 AND valor_reposicion IS NULL) OR
        (tipo = 'ELECTRICA' AND valor_reposicion > 0 AND garantia_fija    IS NULL))
);

INSERT INTO categoria (nombre) VALUES ('Construcción'), ('Corte'), ('Jardín'), ('Medición'), ('Perforación');
