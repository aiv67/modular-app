package aiv.experiment.modular.application.app.module;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Точка входа.
 *
 * @author Igor
 * @since 22.12.2026
 */
public class EntryPoint extends Application {
    @Override
    public void start(Stage stage) {
        Label label = new Label("JavaFX 25 + Java 25 работает!");
        Scene scene = new Scene(new StackPane(label), 640, 480);

        stage.setTitle("ModularApp");
        stage.setScene(scene);
        stage.show();
    }
}
