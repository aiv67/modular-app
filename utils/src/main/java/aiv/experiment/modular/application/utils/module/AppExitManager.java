package aiv.experiment.modular.application.utils.module;

import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Менеджер подписки на подтвержденный выход из приложения.
 *
 * @author Igor
 * @since 28.12.2026
 */
@Slf4j
public final class AppExitManager {
    private static final Map<Object, Runnable> listeners = new ConcurrentHashMap<>();

    private AppExitManager() {
    }

    /**
     * Регистрирует слушатель по ключу.
     * Если слушатель с таким ключом уже существует, он будет перезаписан новым.
     *
     * @param key      уникальный ключ владельца подписки (например, класс контроллера)
     * @param listener действие, выполняемое при подтвержденном выходе
     */
    public static void registerExitListener(Object key, Runnable listener) {
        Objects.requireNonNull(key, "Ключ слушателя не может быть null");
        Objects.requireNonNull(listener, "Слушатель не может быть null");
        listeners.put(key, listener);
    }

    /**
     * Удаляет слушатель по ключу (например, при закрытии временного окна или вкладки).
     *
     * @param key уникальный ключ владельца подписки
     */
    public static void unregisterExitListener(Object key) {
        if (key != null) {
            listeners.remove(key);
        }
    }

    /**
     * Уведомляет всех зарегистрированных слушателей о выходе и очищает список.
     * Исключения в отдельных слушателях перехватываются, чтобы не прерывать закрытие остальных модулей.
     */
    public static void notifyExit() {
        listeners.forEach((key, listener) -> {
            try {
                listener.run();
            } catch (Exception e) {
                log.error("Ошибка при выполнении слушателя выхода для ключа: {}", key, e);
            }
        });

        listeners.clear();
    }
}
