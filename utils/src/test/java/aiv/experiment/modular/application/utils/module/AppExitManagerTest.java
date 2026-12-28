package aiv.experiment.modular.application.utils.module;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тест менеджера подписки на подтвержденный выход из приложения.
 *
 * @author Igor
 * @since 28.12.2026
 */
class AppExitManagerTest {

    @BeforeEach
    void setUp() {
        // Очищаем состояние менеджера перед каждым тестом
        AppExitManager.notifyExit();
    }

    @Test
    void shouldInvokeRegisteredListenersOnNotifyExit() {
        AtomicBoolean called = new AtomicBoolean(false);
        AppExitManager.registerExitListener("key1", () -> called.set(true));

        AppExitManager.notifyExit();

        assertTrue(called.get(), "Слушатель должен быть вызван при notifyExit()");
    }

    @Test
    void shouldOverwriteListenerWithSameKey() {
        AtomicInteger firstCalls = new AtomicInteger(0);
        AtomicInteger secondCalls = new AtomicInteger(0);

        AppExitManager.registerExitListener(String.class, firstCalls::incrementAndGet);
        AppExitManager.registerExitListener(String.class, secondCalls::incrementAndGet);

        AppExitManager.notifyExit();

        assertEquals(0, firstCalls.get(), "Старый слушатель с тем же ключом не должен вызываться");
        assertEquals(1, secondCalls.get(), "Новый слушатель должен перезаписать старый");
    }

    @Test
    void shouldUnregisterListenerByKey() {
        AtomicBoolean called = new AtomicBoolean(false);
        AppExitManager.registerExitListener("tempKey", () -> called.set(true));
        AppExitManager.unregisterExitListener("tempKey");

        AppExitManager.notifyExit();

        assertFalse(called.get(), "Удалённый слушатель не должен вызываться");
    }

    @Test
    void shouldIsolateExceptionsAndNotifyRemainingListeners() {
        AtomicBoolean secondCalled = new AtomicBoolean(false);

        AppExitManager.registerExitListener("broken", () -> {
            throw new RuntimeException("Сбой при закрытии модуля");
        });
        AppExitManager.registerExitListener("healthy", () -> secondCalled.set(true));

        assertDoesNotThrow(AppExitManager::notifyExit, "Исключение в слушателе не должно пробрасываться наружу");
        assertTrue(secondCalled.get(), "Остальные слушатели должны отработать несмотря на ошибку");
    }

    @Test
    void shouldClearListenersAfterNotification() {
        AtomicInteger calls = new AtomicInteger(0);
        AppExitManager.registerExitListener("key", calls::incrementAndGet);

        AppExitManager.notifyExit();
        AppExitManager.notifyExit();

        assertEquals(1, calls.get(), "После notifyExit список слушателей должен очищаться");
    }

    @Test
    void shouldThrowNullPointerExceptionForNullArguments() {
        assertThrows(NullPointerException.class, () -> AppExitManager.registerExitListener(null, () -> {
        }));
        assertThrows(NullPointerException.class, () -> AppExitManager.registerExitListener("key", null));
    }
}
