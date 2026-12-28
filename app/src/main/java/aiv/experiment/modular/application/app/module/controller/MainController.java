package aiv.experiment.modular.application.app.module.controller;

import aiv.experiment.modular.application.app.module.EntryPoint;
import aiv.experiment.modular.application.utils.module.AppExitManager;
import aiv.experiment.modular.application.utils.module.DateUtils;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import javafx.util.Duration;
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
    private Timeline clockTimeline;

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
    private Label dateLabel;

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
        startClock();

        AppExitManager.registerExitListener(getClass(), this::stopClock);
    }

    private void startClock() {
        dateLabel.setText(DateUtils.getCurrentFormattedDate());

        clockTimeline = new Timeline(
            new KeyFrame(Duration.seconds(1), _ -> dateLabel.setText(DateUtils.getCurrentFormattedDate()))
        );
        clockTimeline.setCycleCount(Animation.INDEFINITE);
        clockTimeline.play();
    }

    private void stopClock() {
        if (clockTimeline != null) {
            log.info("Останавливается таймер отображения времени {}...", clockTimeline);
            clockTimeline.stop();
        }
    }

    // Для проверки состояния таймера в тестах
    boolean isClockRunning() {
        return clockTimeline != null && clockTimeline.getStatus() == Animation.Status.RUNNING;
    }

    @FXML
    private void onSwitchToRussian() throws IOException {
        if ("ru".equals(resources.getLocale().getLanguage())) {
            return;
        }

        log.info("Переключение языка на русский");
        stopClock();
        EntryPoint.loadView(stage, Locale.of("ru"));
    }

    @FXML
    private void onSwitchToEnglish() throws IOException {
        if ("en".equals(resources.getLocale().getLanguage())) {
            return;
        }

        log.info("Переключение языка на английский");
        stopClock();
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
        Platform.runLater(() -> stage.fireEvent(new WindowEvent(stage, WindowEvent.WINDOW_CLOSE_REQUEST)));
    }
}
