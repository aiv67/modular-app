module aiv.experiment.modular.application.app.module {
    requires javafx.controls;
    requires javafx.fxml;

    // Если используете внутренние модули проекта:
    // requires aiv.experiment.modular.application.utils.module;
    requires aiv.experiment.modular.application.logging.module;
    requires static lombok;

    // Разрешаем JavaFX запускать app и загружать FXML-контроллеры
    exports aiv.experiment.modular.application.app.module to javafx.graphics;
    opens aiv.experiment.modular.application.app.module to javafx.fxml;
    opens aiv.experiment.modular.application.app.module.controller to javafx.fxml;
}
