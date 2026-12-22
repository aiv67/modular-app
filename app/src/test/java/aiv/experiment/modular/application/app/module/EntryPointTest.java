package aiv.experiment.modular.application.app.module;

import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

    @Test
    void shouldStartWithRussianLocaleByDefault() {
        assertEquals("ModularApp", stage.getTitle());
        verifyThat(".placeholder-label", hasText("Рабочая область"));
        verifyThat("#statusLabel", hasText("Готово"));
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
