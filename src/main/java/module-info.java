/**
 * Descriptor de módulo de la aplicación.
 * - javafx.controls / javafx.fxml: interfaz gráfica (EA2).
 * - java.sql + org.xerial.sqlitejdbc: conectividad JDBC con SQLite (EA3).
 * - "opens" permite que FXMLLoader inyecte los atributos @FXML del controlador por reflexión.
 */
module cl.duoc.herramientas {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens cl.duoc.herramientas.controller to javafx.fxml;

    exports cl.duoc.herramientas;
    exports cl.duoc.herramientas.controller;
    exports cl.duoc.herramientas.model;
}
