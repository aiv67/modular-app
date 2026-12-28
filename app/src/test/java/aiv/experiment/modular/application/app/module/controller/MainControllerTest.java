package aiv.experiment.modular.application.app.module.controller;

import aiv.experiment.modular.application.app.module.EntryPoint;
import aiv.experiment.modular.application.utils.module.AppExitManager;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.RadioMenuItem;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import java.net.URL;
import java.util.Locale;
import java.util.ResourceBundle;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тест контроллера главного окна.
 *
 * @author Igor
 * @since 28.12.2026
 */
@ExtendWith(ApplicationExtension.class)
class MainControllerTest {

    private static final String BUNDLE_BASE_NAME = "aiv.experiment.modular.application.app.module.strings.messages";

    private Stage stage;
    private MainController controller;
    private RadioMenuItem ruLangItem;
    private RadioMenuItem enLangItem;

    @Start
    private void start(Stage stage) throws Exception {
        this.stage = stage;
        Locale locale = Locale.of("ru");
        ResourceBundle bundle = ResourceBundle.getBundle(BUNDLE_BASE_NAME, locale);

        URL fxmlUrl = EntryPoint.class.getResource("fxml/main-view.fxml");
        assertNotNull(fxmlUrl);

        FXMLLoader loader = new FXMLLoader(fxmlUrl, bundle);
        loader.setControllerFactory(param -> {
            if (param == MainController.class) {
                controller = new MainController(stage);
                return controller;
            }
            throw new IllegalArgumentException("Неизвестный контроллер: " + param);
        });

        Parent root = loader.load();
        stage.setScene(new Scene(root));
        stage.show();

        ruLangItem = (RadioMenuItem) loader.getNamespace().get("ruLangItem");
        enLangItem = (RadioMenuItem) loader.getNamespace().get("enLangItem");
    }

    @AfterEach
    void tearDown() {
        AppExitManager.notifyExit();
    }

    @Test
    void shouldIgnoreRepeatedClickOnCurrentLanguage(FxRobot robot) {
        assertTrue(ruLangItem.isSelected());
        assertTrue(controller.isClockRunning());
        Parent initialRoot = stage.getScene().getRoot();

        // Повторный клик на уже выбранный русский язык
        robot.interact(() -> ruLangItem.fire());

        // Корень сцены не должен пересоздаваться, а текущие часы должны продолжать идти
        assertSame(initialRoot, stage.getScene().getRoot(), "Сцена не должна перезагружаться при повторном клике");
        assertTrue(controller.isClockRunning(), "Таймер не должен останавливаться при повторном клике");
    }

    @Test
    void shouldSwitchLanguageAndStopOldClock(FxRobot robot) {
        Parent initialRoot = stage.getScene().getRoot();

        // Переключаемся на английский
        robot.interact(() -> enLangItem.fire());

        assertNotSame(initialRoot, stage.getScene().getRoot(), "Интерфейс должен перезагрузиться с новым корнем");
        assertEquals("en", Locale.getDefault().getLanguage(), "Локаль должна смениться на английскую");
        assertFalse(controller.isClockRunning(), "Таймер старого контроллера должен остановиться");
    }

    @Test
    void shouldStopClockWhenAppExitNotified(FxRobot robot) {
        assertTrue(controller.isClockRunning(), "При старте часы должны работать");

        // Выполняем в FX-потоке, чтобы Timeline.stop() обновил статус синхронно до assertFalse
        robot.interact(AppExitManager::notifyExit);

        assertFalse(controller.isClockRunning(), "При выходе часы должны остановиться");
    }
}
