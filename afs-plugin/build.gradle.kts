import java.util.zip.ZipFile
import org.gradle.api.tasks.bundling.Jar
import org.gradle.language.jvm.tasks.ProcessResources

description = "AFS plugin entry point and distribution assembly."

val paperApiVersion = providers.gradleProperty("paperApiVersion").get()

dependencies {
    implementation(project(":afs-api"))
    implementation(project(":afs-core"))
    implementation(project(":afs-platform-paper"))
    implementation(project(":afs-storage"))
    compileOnly("io.papermc.paper:paper-api:$paperApiVersion")
    testImplementation("io.papermc.paper:paper-api:$paperApiVersion")
    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}

val processResources = tasks.named<ProcessResources>("processResources") {
    val projectVersion = project.version.toString()
    inputs.property("projectVersion", projectVersion)

    filesMatching("plugin.yml") {
        expand("version" to projectVersion)
    }
}

val jar = tasks.named<Jar>("jar") {
    archiveBaseName.set(rootProject.name)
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
        check(archive.name == "${rootProject.name}-${expectedVersion}.jar") {
            "Expected archive ${rootProject.name}-${expectedVersion}.jar but found ${archive.name}"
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
