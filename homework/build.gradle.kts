import org.gradle.api.plugins.antlr.AntlrTask

plugins {
    kotlin("jvm") version "2.4.10"
    application
    antlr
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    antlr("org.antlr:antlr4:4.13.2")
    implementation("org.antlr:antlr4-runtime:4.13.2")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(21)
}

tasks.test {
    useJUnitPlatform()
}


val antlrRoot = layout.buildDirectory.dir("generated-src/antlr/main")

tasks.named<AntlrTask>("generateGrammarSource") {
    arguments = arguments + listOf(
        "-visitor",
        "-package", "org.example.parser"
    )

    outputDirectory = antlrRoot.get()
        .dir("org/example/parser")
        .asFile
}

sourceSets {
    main {
        java.srcDir(antlrRoot)
    }
}

tasks.named("compileKotlin") {
    dependsOn(tasks.named("generateGrammarSource"))
}

application {
    mainClass.set("org.example.MainKt")
}