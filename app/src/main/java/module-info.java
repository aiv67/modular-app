module aiv.experiment.modular.application.app.module {
    requires javafx.controls;
    requires javafx.fxml;

    // Если используете внутренние модули проекта:
    // requires com.example.utils;
    // requires com.example.logging;

    // Разрешаем JavaFX запускать app и загружать FXML-контроллеры
    opens aiv.experiment.modular.application.app.module to javafx.graphics, javafx.fxml;
    exports aiv.experiment.modular.application.app.module;
}
