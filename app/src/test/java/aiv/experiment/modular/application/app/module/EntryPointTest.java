package aiv.experiment.modular.application.app.module;

import aiv.experiment.modular.application.utils.module.AppExitManager;
import javafx.application.Platform;
import javafx.scene.Parent;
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
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;
import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.control.LabeledMatchers.hasText;

/**
 * UI-тест окна, переключения языков и жизненного цикла приложения.
 *
 * @author Igor
 * @since 22.12.2026
 */
@ExtendWith(ApplicationExtension.class)
class EntryPointTest {

    private Stage stage;
    private final AtomicBoolean platformExitCalled = new AtomicBoolean(false);

    @Start
    void start(Stage stage) throws IOException {
        this.stage = stage;
        platformExitCalled.set(false);

        EntryPoint entryPoint = new EntryPoint() {
            @Override
            void exitApplication() {
                // Перехватываем Platform.exit(), чтобы не останавливать JavaFX-поток для остальных тестов
                platformExitCalled.set(true);
            }
        };
        entryPoint.start(stage);
    }

    @AfterEach
    void tearDown() {
        if (stage != null) {
            stage.setOnCloseRequest(null);
        }
        AppExitManager.notifyExit();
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
    void shouldSwitchLanguageAndIgnoreRepeatedClick(FxRobot robot) {
        Parent initialRoot = stage.getScene().getRoot();

        // 1. Повторное нажатие на уже активный русский язык не должно перезагружать сцену
        robot.interact(() -> findMenuItem(robot, "ruLangItem").fire());
        assertSame(initialRoot, stage.getScene().getRoot(), "Сцена не должна перезагружаться при повторном клике");

        // 2. Переключаемся на английский
        robot.interact(() -> findMenuItem(robot, "enLangItem").fire());
        Parent englishRoot = stage.getScene().getRoot();
        assertNotSame(initialRoot, englishRoot, "При смене языка интерфейс должен перезагрузиться");
        verifyThat(".placeholder-label", hasText("Workspace"));
        verifyThat("#statusLabel", hasText("Ready"));

        // 3. Повторное нажатие на уже активный английский язык не должно перезагружать сцену
        robot.interact(() -> findMenuItem(robot, "enLangItem").fire());
        assertSame(englishRoot, stage.getScene().getRoot(), "Сцена не должна перезагружаться при повторном клике на английский");

        // 4. Переключаем обратно на русский
        robot.interact(() -> findMenuItem(robot, "ruLangItem").fire());
        verifyThat(".placeholder-label", hasText("Рабочая область"));
        verifyThat("#statusLabel", hasText("Готово"));
    }

    @Test
    void shouldShowExitConfirmationAndCancelClosing(FxRobot robot) {
        AtomicBoolean exitNotified = new AtomicBoolean(false);
        AppExitManager.registerExitListener("testCancelListener", () -> exitNotified.set(true));

        Label dateLabel = robot.lookup("#dateLabel").queryAs(Label.class);
        String timeBeforeDialog = dateLabel.getText();

        // Запускаем открытие диалога асинхронно, не блокируя поток теста
        Platform.runLater(() -> findMenuItem(robot, "exitItem").fire());
        WaitForAsyncUtils.waitForFxEvents();

        DialogPane dialogPane = robot.lookup(".dialog-pane").queryAs(DialogPane.class);
        assertNotNull(dialogPane, "Должен появиться диалог подтверждения выхода");
        assertEquals("Вы действительно хотите выйти из приложения?", dialogPane.getHeaderText());

        // Нажимаем кнопку отмены (ButtonType.CANCEL)
        robot.clickOn(dialogPane.lookupButton(ButtonType.CANCEL));

        // Убеждаемся, что диалог закрылся, главное окно осталось открытым, а слушатели не сработали
        assertTrue(robot.lookup(".dialog-pane").tryQuery().isEmpty());
        assertTrue(stage.isShowing(), "Главное окно должно остаться открытым после отмены выхода");
        assertFalse(exitNotified.get(), "Слушатели выхода не должны вызываться при отмене");
        assertFalse(platformExitCalled.get(), "Выход из приложения не должен выполняться при отмене");

        // Проверяем, что часы продолжают идти
        WaitForAsyncUtils.sleep(1100, TimeUnit.MILLISECONDS);
        assertNotEquals(timeBeforeDialog, dateLabel.getText(), "Часы должны продолжать идти после отмены выхода");
    }

    @Test
    void shouldNotifyListenersAndStopClockWhenExitConfirmed(FxRobot robot) {
        AtomicBoolean customListenerNotified = new AtomicBoolean(false);
        AppExitManager.registerExitListener("testConfirmListener", () -> customListenerNotified.set(true));

        // Получаем ссылку на метку времени ДО закрытия окна
        Label dateLabel = robot.lookup("#dateLabel").queryAs(Label.class);

        // Запускаем открытие диалога асинхронно
        Platform.runLater(() -> findMenuItem(robot, "exitItem").fire());
        WaitForAsyncUtils.waitForFxEvents();

        DialogPane dialogPane = robot.lookup(".dialog-pane").queryAs(DialogPane.class);
        assertNotNull(dialogPane, "Должен появиться диалог подтверждения выхода");

        // Нажимаем кнопку подтверждения (ButtonType.OK)
        robot.clickOn(dialogPane.lookupButton(ButtonType.OK));
        WaitForAsyncUtils.waitForFxEvents();

        // Проверяем, что сработали слушатели выхода, окно закрылось и вызвалось завершение приложения
        assertTrue(customListenerNotified.get(), "При нажатии OK должны оповещаться слушатели AppExitManager");
        assertTrue(platformExitCalled.get(), "При нажатии OK должен вызываться exitApplication()");
        assertFalse(stage.isShowing(), "После подтверждения выхода главное окно должно закрыться");

        // Убеждаемся, что часы остановились (текст метки больше не меняется)
        String stoppedTime = dateLabel.getText();
        WaitForAsyncUtils.sleep(1100, TimeUnit.MILLISECONDS);
        assertEquals(stoppedTime, dateLabel.getText(), "После подтверждения выхода часы должны остановиться");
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
