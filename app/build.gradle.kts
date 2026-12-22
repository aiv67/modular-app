plugins {
    id("java-common")
    application
    alias(libs.plugins.javafx)
}

// --- Общие настройки модуля и приложения ---

val appModule = "aiv.experiment.modular.application.app.module"

interface InjectedFsOps {
    @get:Inject
    val fs: FileSystemOperations
}

val fsOps: InjectedFsOps = objects.newInstance()
val logbackConfigFile: RegularFile = project(":logging").layout.projectDirectory.file("src/main/resources/logback.xml")
val devLogsDir: Directory = rootProject.layout.projectDirectory.dir("logs")

javafx {
    version = libs.versions.javafx.sdk.get()
    modules = listOf("javafx.controls", "javafx.fxml")
}

application {
    mainModule.set(appModule)
    mainClass.set("$appModule.EntryPoint")
}

tasks.named<JavaExec>("run") {
    systemProperty("logback.configurationFile", logbackConfigFile.asFile.absolutePath)
    systemProperty("app.logs.dir", devLogsDir.asFile.absolutePath)
}

// --- Зависимости ---

dependencies {
    // Основные зависимости модуля
    // implementation(project(":logging"))

    // Тестовые зависимости
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.testfx.core)
    testImplementation(libs.testfx.junit5)
    testImplementation(libs.hamcrest)
    testImplementation(libs.monocle)

    testRuntimeOnly(libs.junit.platform.launcher)
}

// --- Задачи тестирования ---

tasks.test {
    useJUnitPlatform()

    systemProperty("logback.configurationFile", logbackConfigFile.asFile.absolutePath)
    systemProperty("app.logs.dir", devLogsDir.asFile.absolutePath)

    // Включаем невидимый (headless) режим для TestFX
    systemProperty("java.awt.headless", "true")
    systemProperty("testfx.robot", "glass")
    systemProperty("testfx.headless", "true")
    systemProperty("prism.order", "sw")
    systemProperty("prism.text", "t2k")

    jvmArgs(
        "--add-opens", "javafx.graphics/com.sun.javafx.application=ALL-UNNAMED",
        "--add-opens", "javafx.graphics/com.sun.glass.ui=ALL-UNNAMED",
        "--add-exports", "javafx.graphics/com.sun.glass.ui=ALL-UNNAMED",
        "--add-exports", "javafx.graphics/com.sun.javafx.tk=ALL-UNNAMED",
        "--add-opens", "$appModule/com.example.app=ALL-UNNAMED",
        "--add-opens", "$appModule/com.example.app.controller=ALL-UNNAMED"
    )
}

// --- Задачи сборки и упаковки релиза ---

tasks.named<Delete>("clean") {
    delete(devLogsDir)
}

val prepareModules = tasks.register<Copy>("prepareModules") {
    group = "distribution"
    description = "Собирает JAR-файл приложения и все зависимости в папку build/modules."

    dependsOn(tasks.jar)

    val modulesDir = layout.buildDirectory.dir("modules")

    doFirst {
        fsOps.fs.delete { delete(modulesDir) }
    }

    from(tasks.jar.flatMap { it.archiveFile })
    from(configurations.runtimeClasspath)
    into(modulesDir)
}

val copyConfig: TaskProvider<Copy> = tasks.register<Copy>("copyConfig") {
    group = "distribution"
    description = "Копирует файл конфигурации logback.xml в директорию собранного приложения."

    mustRunAfter("packageExe")

    from(logbackConfigFile)
    into(layout.buildDirectory.dir("dist/ModularApp/config"))
}

val packageExe: TaskProvider<Exec> = tasks.register<Exec>("packageExe") {
    group = "distribution"
    description = "Упаковывает модульное приложение в образ исполняемого файла с помощью jpackage."
    dependsOn(prepareModules)
    finalizedBy(copyConfig)

    val modulesDir = layout.buildDirectory.dir("modules")
    val outputDir = layout.buildDirectory.dir("dist")
    val jpackagePath = javaToolchains.launcherFor(java.toolchain)
        .map { it.metadata.installationPath.file("bin/jpackage").asFile.absolutePath }
    val mainModuleName = application.mainModule
    val mainClassName = application.mainClass

    doFirst {
        fsOps.fs.delete { delete(outputDir) }
        commandLine(
            jpackagePath.get(),
            "--type", "app-image",
            "--name", "ModularApp",
            "--module-path", modulesDir.get().asFile.absolutePath,
            "--module", "${mainModuleName.get()}/${mainClassName.get()}",
            "--dest", outputDir.get().asFile.absolutePath,
            "--java-options", $$"-Dlogback.configurationFile=$APPDIR/../config/logback.xml",
            "--java-options", $$"-Dapp.logs.dir=$APPDIR/../logs"
        )
    }
}

val buildRelease = tasks.register("buildRelease") {
    group = "distribution"
    description = "Выполняет полную сборку релиза приложения с конфигурацией."

    dependsOn(packageExe)
}
