package cl.duoc.microfix.microfix_eft;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class MainApp extends Application {

    // Configura y despliega la ventana principal (Stage).
    // Qué hace: construye la escena con la vista FXML, asigna el título y muestra la ventana.
    // Cómo lo hace: obtiene la ruta "/cl/duoc/microfix/microfix_eft/view/microfix-view.fxml" con
    // getClass().getResource(...), la carga con FXMLLoader y llama a stage.show().
    @Override
    public void start(Stage stage) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/microfix/microfix_eft/view/microfix-view.fxml")
            );
            Scene scene = new Scene(loader.load());
            stage.setTitle("MicroFix - Sistema de Gestión de Servicio Técnico");
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            System.err.println("Error al cargar microfix-view.fxml: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Punto de entrada estándar de Java.
    // Qué hace: inicia el ciclo de vida de la aplicación JavaFX.
    // Cómo lo hace: llama al método estático launch(args) heredado de Application.
    public static void main(String[] args) {
        launch(args);
    }
}
