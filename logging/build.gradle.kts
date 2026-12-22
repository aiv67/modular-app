plugins {
    id("java-common")
    `java-library`
}

// --- Зависимости ---

dependencies {
    api(libs.slf4j.api)
    implementation(libs.logback.classic)

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)

    testRuntimeOnly(libs.junit.platform.launcher)
}

// --- Задачи сборки ---

tasks.jar {
    exclude("logback.xml")
}
