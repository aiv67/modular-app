package aiv.experiment.modular.application.app.module.controller;

import aiv.experiment.modular.application.app.module.EntryPoint;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Контроллер главного окна.
 *
 * @author Igor
 * @since 22.12.2026
 */
@Slf4j
public class MainController {
    private final Stage stage;

    @FXML
    private Menu fileMenu;

    @FXML
    private MenuItem exitItem;

    @FXML
    private Menu languageMenu;

    @FXML
    private RadioMenuItem ruLangItem;

    @FXML
    private RadioMenuItem enLangItem;

    @FXML
    private Menu helpMenu;

    @FXML
    private MenuItem aboutItem;

    @FXML
    private Label statusLabel;

    @FXML
    private ResourceBundle resources;

    public MainController(Stage stage) {
        this.stage = stage;
    }

    @FXML
    private void initialize() {
        String lang = resources.getLocale().getLanguage();
        if ("ru".equals(lang)) {
            ruLangItem.setSelected(true);
        } else {
            enLangItem.setSelected(true);
        }
        statusLabel.setText(resources.getString("status.ready"));
    }

    @FXML
    private void onSwitchToRussian() throws IOException {
        log.info("Переключение языка на русский");
        EntryPoint.loadView(stage, Locale.of("ru"));
    }

    @FXML
    private void onSwitchToEnglish() throws IOException {
        log.info("Переключение языка на английский");
        EntryPoint.loadView(stage, Locale.of("en"));
    }

    @FXML
    private void onAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(aboutItem.getText());
        alert.setHeaderText(resources.getString("app.title"));
        alert.setContentText("Java 25 + JavaFX 25");
        alert.showAndWait();
    }

    @FXML
    private void onExit() {
        log.info("Приложение ModularApp завершает работу");
        Platform.exit();
    }
}
