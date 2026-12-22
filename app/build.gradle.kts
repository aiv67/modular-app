plugins {
    id("java-common")
    application
    alias(libs.plugins.javafx)
}

javafx {
    version = libs.versions.javafx.sdk.get()
    modules = listOf("javafx.controls", "javafx.fxml")
}

val appModule = "aiv.experiment.modular.application.app.module"

application {
    mainModule.set(appModule)
    mainClass.set("$appModule.EntryPoint")
}

tasks.jar {
    exclude("logback.xml")
}

val prepareModules = tasks.register<Copy>("prepareModules") {
    group = "distribution"
    description = "Собирает JAR-файл приложения и все зависимости в папку build/modules."

    dependsOn(tasks.jar)
    val modulesDir = layout.buildDirectory.dir("modules")

    doFirst {
        project.delete(modulesDir)
    }

    from(tasks.jar.flatMap { it.archiveFile })
    from(configurations.runtimeClasspath)
    into(modulesDir)
}

val packageExe = tasks.register<Exec>("packageExe") {
    group = "distribution"
    description = "Упаковывает модульное приложение в образ исполняемого файла с помощью jpackage."

    dependsOn(prepareModules)

    val modulesDir = layout.buildDirectory.dir("modules")
    val outputDir = layout.buildDirectory.dir("dist")
    val jpackagePath = javaToolchains.launcherFor(java.toolchain)
        .map { it.metadata.installationPath.file("bin/jpackage").asFile.absolutePath }
    val mainModuleName = application.mainModule
    val mainClassName = application.mainClass

    doFirst {
        project.delete(outputDir)
    }

    doFirst {
        commandLine(
            jpackagePath.get(),
            "--type", "app-image",
            "--name", "ModularApp",
            "--module-path", modulesDir.get().asFile.absolutePath,
            "--module", "${mainModuleName.get()}/${mainClassName.get()}",
            "--dest", outputDir.get().asFile.absolutePath,
            "--java-options", $$"-Dlogback.configurationFile=$APPDIR/../config/logback.xml"
        )
    }
}

val copyConfig = tasks.register<Copy>("copyConfig") {
    group = "distribution"
    description = "Копирует файл конфигурации logback.xml в директорию собранного приложения."

    dependsOn(packageExe)
    from("src/main/resources/logback.xml")
    into(layout.buildDirectory.dir("dist/ModularApp/config"))
}

val buildRelease = tasks.register("buildRelease") {
    group = "distribution"
    description = "Выполняет полную сборку релиза приложения с конфигурацией."

    dependsOn(copyConfig)
}
