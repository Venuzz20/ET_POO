package cl.duoc.herramientas;

import cl.duoc.herramientas.controller.MainController;
import cl.duoc.herramientas.dao.CategoriaDaoJdbc;
import cl.duoc.herramientas.dao.ConexionBD;
import cl.duoc.herramientas.dao.HerramientaDaoJdbc;
import cl.duoc.herramientas.exception.DataAccessException;
import cl.duoc.herramientas.repository.CategoriaRepository;
import cl.duoc.herramientas.repository.HerramientaRepository;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Clase de inicio de JavaFX. Arma las capas (DAO -> Repository -> Controlador)
 * y carga la única vista FXML de la aplicación.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        try {
            ConexionBD.inicializarEsquema();
        } catch (DataAccessException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR,
                    "No fue posible conectar con la base de datos.\n\n" + e.getMessage());
            alerta.setHeaderText("Error de conexión");
            alerta.showAndWait();
            Platform.exit();
            return;
        }

        // Los repositorios dependen de la INTERFAZ DAO; aquí se elige la implementación concreta.
        HerramientaRepository herramientaRepository = new HerramientaRepository(new HerramientaDaoJdbc());
        CategoriaRepository categoriaRepository = new CategoriaRepository(new CategoriaDaoJdbc());

        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        // El controlador recibe solo los repositorios (nunca el DAO).
        loader.setControllerFactory(tipo -> new MainController(herramientaRepository, categoriaRepository));

        Scene scene = new Scene(loader.load(), 1180, 680);
        scene.getStylesheets().add(App.class.getResource("view/styles.css").toExternalForm());

        stage.setTitle("Inventario de herramientas arrendables");
        stage.setMinWidth(980);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
