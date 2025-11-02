plugins {
    kotlin("jvm") version "1.9.10"               // Kotlin JVM
    kotlin("plugin.serialization") version "1.9.10" // Habilita serialização Kotlin
    application
    id("com.github.johnrengelman.shadow") version "8.1.1" // ShadowJar
}

group = "com.example"
version = "0.0.1"

application {
    mainClass.set("com.example.powerappssistemas.ApplicationKt") // Corrigido
}

repositories {
    mavenCentral()
}

dependencies {
    // Ktor
    implementation("io.ktor:ktor-server-core-jvm:2.3.5")
    implementation("io.ktor:ktor-server-netty-jvm:2.3.5")
    implementation("io.ktor:ktor-server-config-yaml-jvm:2.3.5")

    // ContentNegotiation + JSON
    implementation("io.ktor:ktor-server-content-negotiation-jvm:2.3.5")
    implementation("io.ktor:ktor-serialization-kotlinx-json-jvm:2.3.5")

    // Logging
    implementation("ch.qos.logback:logback-classic:1.4.11")

    // Testes
    testImplementation("io.ktor:ktor-server-tests-jvm:2.3.5")
    testImplementation("io.ktor:ktor-server-test-host:2.3.5")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit:1.9.10")
}

kotlin {
    jvmToolchain(17)
}

// Configuração ShadowJar
tasks.withType<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar> {
    archiveBaseName.set("powerappssistemas")
    archiveClassifier.set("")
    archiveVersion.set("0.0.1")
    manifest {
        attributes(
            "Main-Class" to "com.example.powerappssistemas.ApplicationKt"
        )
    }
}

// Evita avisos do Gradle 8+ relacionados a distZip/distTar/startScripts
tasks.named("distZip") { dependsOn(tasks.named("shadowJar")) }
tasks.named("distTar") { dependsOn(tasks.named("shadowJar")) }
tasks.named("startScripts") { dependsOn(tasks.named("shadowJar")) }
