plugins {
    id("java-common")
    `java-library`
}

dependencies {
    api(libs.slf4j.api)
    implementation(libs.logback.classic)
}

tasks.jar {
    exclude("logback.xml")
}
