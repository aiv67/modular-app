package aiv.experiment.modular.application.app.module;

import aiv.experiment.modular.application.app.module.controller.MainController;
import aiv.experiment.modular.application.logging.module.AppLogger;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.URL;
import java.util.Locale;
import java.util.Objects;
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
}
