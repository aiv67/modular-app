plugins {
    java
}

val libs = versionCatalogs.named("libs")
val testLogbackConfig = rootProject.project(":logging").layout.projectDirectory
    .file("src/test/resources/logback-test.xml")

java {
    modularity.inferModulePath.set(true)
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(libs.findVersion("java").get().requiredVersion.toInt()))
    }
}

repositories {
    mavenCentral()
}

dependencies {
    val lombok = libs.findLibrary("lombok").get()
    compileOnly(lombok)
    annotationProcessor(lombok)
    testCompileOnly(lombok)
    testAnnotationProcessor(lombok)

    // Общие тестовые зависимости для всех модулей
    testImplementation(platform(libs.findLibrary("junit-bom").get()))
    testImplementation(libs.findLibrary("junit-jupiter").get())
    testImplementation(libs.findLibrary("mockito-core").get())
    testImplementation(libs.findLibrary("mockito-junit-jupiter").get())
    testRuntimeOnly(libs.findLibrary("junit-platform-launcher").get())
}

if (name != "logging") {
    dependencies {
        implementation(project(":logging"))
    }
}

if (name != "logging" && name != "utils") {
    dependencies {
        implementation(project(":utils"))
    }
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    systemProperty("logback.configurationFile", testLogbackConfig.asFile.absolutePath)
    jvmArgs(
        "--enable-native-access=ALL-UNNAMED",
        "-XX:+EnableDynamicAgentLoading"
    )
    if (name != "logging") {
        jvmArgs(
            "--add-opens", "aiv.experiment.modular.application.utils.module/aiv.experiment.modular.application.utils.module=ALL-UNNAMED"
        )
    }
}
