package aiv.experiment.modular.application.app.module;

import aiv.experiment.modular.application.app.module.controller.MainController;
import aiv.experiment.modular.application.logging.module.AppLogger;
import aiv.experiment.modular.application.utils.module.AppExitManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.URL;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Точка входа.
 *
 * @author Igor
 * @since 22.12.2026
 */
@Slf4j
public class EntryPoint extends Application {
    private static final String BUNDLE_BASE_NAME = "aiv.experiment.modular.application.app.module.strings.messages";

    @Override
    public void start(Stage stage) throws IOException {
        AppLogger.setupUncaughtExceptionHandler();
        log.info("Запуск модульного приложения ModularApp...");

        loadView(stage, Locale.of("ru"));
        stage.setOnCloseRequest(event -> handleCloseRequest(stage, event));
        stage.show();
    }

    public static void loadView(Stage stage, Locale locale) throws IOException {
        Locale.setDefault(locale);
        ResourceBundle bundle = ResourceBundle.getBundle(BUNDLE_BASE_NAME, locale);

        URL fxmlUrl = Objects.requireNonNull(
            EntryPoint.class.getResource("fxml/main-view.fxml"),
            "Не найден файл fxml/main-view.fxml"
        );

        FXMLLoader loader = new FXMLLoader(fxmlUrl, bundle);
        loader.setControllerFactory(param -> {
            if (param == MainController.class) {
                return new MainController(stage);
            }

            try {
                return param.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        Parent root = loader.load();

        stage.setTitle(bundle.getString("app.title"));
        if (stage.getScene() == null) {
            stage.setScene(new Scene(root));
        } else {
            stage.getScene().setRoot(root);
        }
    }

    private void handleCloseRequest(Stage stage, WindowEvent event) {
        ResourceBundle bundle = ResourceBundle.getBundle(BUNDLE_BASE_NAME, Locale.getDefault());

        Alert alert = createExitConfirmationAlert(stage, bundle);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            log.info("Завершение работы приложения...");
            AppExitManager.notifyExit();
            exitApplication();
        } else {
            // Отменяем закрытие окна, если пользователь передумал
            event.consume();
        }
    }

    void exitApplication() {
        Platform.exit();
    }

    private Alert createExitConfirmationAlert(Stage stage, ResourceBundle bundle) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.initOwner(stage);
        alert.setTitle(bundle.getString("dialog.exit.title"));
        alert.setHeaderText(bundle.getString("dialog.exit.header"));
        alert.setContentText(bundle.getString("dialog.exit.content"));
        return alert;
    }
}
