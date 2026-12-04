import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin("jvm") version "2.5.0"
    application
    alias(libs.plugins.vaadin)
    alias(libs.plugins.kover)
}

defaultTasks("clean", "build")

repositories {
    mavenCentral()
}

vaadin {
    // v-herd.app's Heroku Gradle buildpack runs `./gradlew stage`. `-Pvaadin.productionMode`
    // overrides this value, so it still works with any other task.
    productionMode = gradle.startParameter.taskNames.contains("stage")
}

tasks.withType<Test> {
    useJUnitPlatform()
    testLogging {
        exceptionFormat = TestExceptionFormat.FULL
        showCauses = true
    }
}

dependencies {
    // Vaadin-on-Kotlin dependency, includes Vaadin
    implementation(libs.vok.db) {
        exclude(module = "vaadin-core")
    }
    implementation(libs.karibu.dsl)
    implementation(libs.vaadin.simplesecurity)
    // Vaadin
    implementation(libs.vaadin.core) {
        if (vaadin.effective.productionMode.get()) {
            exclude(module = "vaadin-dev")
        }
    }
    implementation(libs.vaadin.boot)

    // logging
    // currently we are logging through the SLF4J API to SLF4J-Simple. See src/main/resources/simplelogger.properties file for the logger configuration
    implementation(libs.slf4j.simple)

    // db
    implementation(libs.hikaricp)
    implementation(libs.flyway)
    implementation(libs.h2) // remove this and replace it with a database driver of your choice.

    // testing
    testImplementation(libs.karibu.testing)
    testImplementation(libs.junit)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<KotlinCompile> {
    // Vaadin 25 requires JDK 21+
    compilerOptions.jvmTarget = JvmTarget.JVM_21
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

application {
    mainClass = "eu.vok.bookstore.MainKt"
}

// The buildpack's entry point; the Procfile starts what installDist leaves in build/install/.
tasks.register("stage") {
    group = "build"
    dependsOn("installDist")
}
