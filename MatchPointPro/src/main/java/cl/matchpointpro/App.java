package cl.matchpointpro;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Carga la ventana principal definida en main-view.fxml y le aplica el tema de tenis (style.css).
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(App.class.getResource("view/style.css").toExternalForm());
        stage.setTitle("MatchPoint Pro — Taller de encordado y equipamiento de tenis");
        stage.setScene(scene);
        stage.show();
    }
}
