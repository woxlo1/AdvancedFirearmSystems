import java.util.zip.ZipFile
import org.gradle.api.tasks.bundling.Jar
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.language.jvm.tasks.ProcessResources

plugins {
    java
}

group = providers.gradleProperty("projectGroup").get()
version = providers.gradleProperty("projectVersion").get()

val configuredJavaVersion = providers.gradleProperty("javaVersion").get().toInt()
val paperApiVersion = providers.gradleProperty("paperApiVersion").get()

repositories {
    mavenCentral()
    maven {
        name = "papermc"
        url = uri("https://repo.papermc.io/repository/maven-public/")
    }
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:$paperApiVersion")

    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(configuredJavaVersion))
    }
    withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(configuredJavaVersion)
    options.encoding = "UTF-8"
}

tasks.test {
    useJUnitPlatform()
    systemProperty("afs.projectVersion", project.version.toString())
}

val processResources = tasks.named<ProcessResources>("processResources") {
    val projectVersion = project.version.toString()
    inputs.property("projectVersion", projectVersion)

    filesMatching("plugin.yml") {
        expand("version" to projectVersion)
    }
}

val jar = tasks.named<Jar>("jar") {
    archiveBaseName.set(project.name)
    manifest {
        attributes["Implementation-Version"] = project.version.toString()
    }
}

val verifyVersionConsistency = tasks.register("verifyVersionConsistency") {
    group = "verification"
    description = "Checks the archive name and plugin descriptor use the project version."
    dependsOn(processResources, jar)

    doLast {
        val expectedVersion = project.version.toString()
        val archive = jar.get().archiveFile.get().asFile
        check(archive.name == "${project.name}-${expectedVersion}.jar") {
            "Expected archive ${project.name}-${expectedVersion}.jar but found ${archive.name}"
        }

        ZipFile(archive).use { zipFile ->
            val descriptorEntry = zipFile.getEntry("plugin.yml")
                ?: error("The distribution JAR does not contain plugin.yml")
            val descriptor = zipFile.getInputStream(descriptorEntry)
                .bufferedReader()
                .use { it.readText() }
            val version = Regex("(?m)^version:\\s*['\"]?([^'\"]+)['\"]?\\s*$")
                .find(descriptor)
                ?.groupValues
                ?.get(1)
            check(version == expectedVersion) {
                "plugin.yml version ${version ?: "<missing>"} does not match ${expectedVersion}"
            }
        }
    }
}

tasks.check {
    dependsOn(verifyVersionConsistency)
}
