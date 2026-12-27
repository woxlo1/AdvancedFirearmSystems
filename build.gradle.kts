import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.api.tasks.testing.Test

plugins {
    base
}

group = providers.gradleProperty("projectGroup").get()
version = providers.gradleProperty("projectVersion").get()

val configuredJavaVersion = providers.gradleProperty("javaVersion").get().toInt()

allprojects {
    group = rootProject.group
    version = rootProject.version

    repositories {
        mavenCentral()
        maven {
            name = "papermc"
            url = uri("https://repo.papermc.io/repository/maven-public/")
        }
    }
}

subprojects {
    apply(plugin = "java-library")

    plugins.withId("java") {
        extensions.configure<JavaPluginExtension> {
            toolchain {
                languageVersion.set(JavaLanguageVersion.of(configuredJavaVersion))
            }
            withSourcesJar()
        }

        tasks.withType<JavaCompile>().configureEach {
            options.release.set(configuredJavaVersion)
            options.encoding = "UTF-8"
        }

        tasks.withType<Test>().configureEach {
            useJUnitPlatform()
        }
    }
}

tasks.named("build") {
    dependsOn(subprojects.map { "${it.path}:build" })
}

tasks.register("test") {
    group = "verification"
    description = "Runs tests for all AFS modules."
    dependsOn(subprojects.map { "${it.path}:test" })
}

tasks.named("check") {
    dependsOn(subprojects.map { "${it.path}:check" })
    dependsOn("verifyVersionConsistency")
}

tasks.register("verifyVersionConsistency") {
    group = "verification"
    description = "Checks the final plugin JAR and descriptor use the project version."
    dependsOn(":afs-plugin:verifyVersionConsistency")
}
