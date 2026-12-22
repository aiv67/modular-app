package aiv.experiment.modular.application.app.module;

import javafx.application.Platform;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.util.WaitForAsyncUtils;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.control.LabeledMatchers.hasText;

/**
 * UI-тест окна и переключения языков
 *
 * @author Igor
 * @since 22.12.2026
 */
@ExtendWith(ApplicationExtension.class)
class EntryPointTest {

    private Stage stage;

    @Start
    void start(Stage stage) throws IOException {
        this.stage = stage;
        new EntryPoint().start(stage);
    }

    @AfterEach
    void tearDown() {
        if (stage != null) {
            stage.setOnCloseRequest(null);
        }
    }

    @Test
    void shouldStartWithRussianLocaleByDefault(FxRobot robot) {
        assertEquals("ModularApp", stage.getTitle());
        verifyThat(".placeholder-label", hasText("Рабочая область"));
        verifyThat("#statusLabel", hasText("Готово"));

        Label dateLabel = robot.lookup("#dateLabel").queryAs(Label.class);
        assertFalse(dateLabel.getText().isBlank(), "Метка даты в строке состояния не должна быть пустой");
        assertDoesNotThrow(() -> LocalDateTime.parse(dateLabel.getText(), DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")));
    }

    @Test
    void shouldUpdateClockDynamically(FxRobot robot) {
        Label dateLabel = robot.lookup("#dateLabel").queryAs(Label.class);
        String initialTime = dateLabel.getText();

        // Ждём 1.1 секунды, чтобы гарантированно прошёл хотя бы один тик Timeline (1 сек)
        WaitForAsyncUtils.sleep(1100, TimeUnit.MILLISECONDS);

        String updatedTime = dateLabel.getText();
        assertNotEquals(initialTime, updatedTime, "Время в строке состояния должно обновляться каждую секунду");
    }

    @Test
    void shouldSwitchLanguageToEnglishAndBack(FxRobot robot) {
        // 1. Находим пункт меню #enLangItem и имитируем его выбор пользователем
        robot.interact(() -> findMenuItem(robot, "enLangItem").fire());

        // Проверяем, что интерфейс переключился на английский
        verifyThat(".placeholder-label", hasText("Workspace"));
        verifyThat("#statusLabel", hasText("Ready"));

        // 2. Находим пункт меню #ruLangItem и переключаем обратно на русский
        robot.interact(() -> findMenuItem(robot, "ruLangItem").fire());

        verifyThat(".placeholder-label", hasText("Рабочая область"));
        verifyThat("#statusLabel", hasText("Готово"));
    }

    @Test
    void shouldShowExitConfirmationAndCancelClosing(FxRobot robot) {
        // Запускаем открытие диалога асинхронно, не блокируя поток теста
        Platform.runLater(() -> findMenuItem(robot, "exitItem").fire());

        // Ждём появления диалогового окна
        WaitForAsyncUtils.waitForFxEvents();

        DialogPane dialogPane = robot.lookup(".dialog-pane").queryAs(DialogPane.class);
        assertNotNull(dialogPane, "Должен появиться диалог подтверждения выхода");
        assertEquals("Вы действительно хотите выйти из приложения?", dialogPane.getHeaderText());

        // Нажимаем кнопку отмены (ButtonType.CANCEL)
        robot.clickOn(dialogPane.lookupButton(ButtonType.CANCEL));

        // Убеждаемся, что диалог закрылся, а главное окно осталось открытым
        assertTrue(robot.lookup(".dialog-pane").tryQuery().isEmpty());
        assertTrue(stage.isShowing(), "Главное окно должно остаться открытым после отмены выхода");
    }

    private MenuItem findMenuItem(FxRobot robot, String fxId) {
        MenuBar menuBar = robot.lookup(".menu-bar").queryAs(MenuBar.class);
        for (Menu menu : menuBar.getMenus()) {
            for (MenuItem item : menu.getItems()) {
                if (fxId.equals(item.getId())) {
                    return item;
                }
            }
        }

        throw new AssertionError("Пункт меню с id '" + fxId + "' не найден");
    }
}
