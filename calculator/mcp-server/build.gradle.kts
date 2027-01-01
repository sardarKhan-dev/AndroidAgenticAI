import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm") version "2.4.21"
    application
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("io.modelcontextprotocol:kotlin-sdk-server:0.17.1")
    runtimeOnly("org.slf4j:slf4j-simple:2.0.20")
}

// Runs on Java 17 or newer, whichever Java builds it.
java {
    targetCompatibility = JavaVersion.VERSION_17
}
kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
        freeCompilerArgs.add("-Xjdk-release=17")
    }
}

application {
    mainClass = "calculator.MainKt"
}

testing {
    suites.withType<JvmTestSuite> {
        useJUnitJupiter()
    }
}

tasks.test {
    // The tests are the tables in these files, so run them again when a table changes.
    inputs.files("../evals.md", "../specs/001-core-operations.md")
}
