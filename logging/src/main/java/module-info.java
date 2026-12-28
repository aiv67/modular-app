module aiv.experiment.modular.application.logging.module {
    requires ch.qos.logback.classic;
    requires ch.qos.logback.core;

    requires transitive org.slf4j;

    exports aiv.experiment.modular.application.logging.module;

    opens aiv.experiment.modular.application.logging.module to ch.qos.logback.core;
}
