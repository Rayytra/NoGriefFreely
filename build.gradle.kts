plugins {
    java
    id("xyz.jpenilla.run-paper") version "3.0.2"
}

group = "io.github.rayytra.nogrieffreely"
version = "1.0.0"

val serverVersion = "26.3"
val oldestVersion = "26.1.2"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:${oldestVersion}.build.+")
}

tasks {
    runServer {
        minecraftVersion(serverVersion)
        runDirectory.set(file("C:/Users/Rayytra/Desktop/RayyDev/minecraft-test-server"))
    }
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.processResources {
    val props = mapOf("version" to version)
    inputs.properties(props)
    filteringCharset = "UTF-8"
    filesMatching("plugin.yml") {
        expand(props)
    }
}
