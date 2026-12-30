import java.util.zip.ZipFile
import org.gradle.api.file.DuplicatesStrategy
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
    dependsOn(
        project(":afs-api").tasks.named("jar"),
        project(":afs-core").tasks.named("jar"),
        project(":afs-platform-paper").tasks.named("jar"),
        project(":afs-storage").tasks.named("jar")
    )
    from({
        configurations.runtimeClasspath.get().map { file ->
            if (file.isDirectory) file else zipTree(file)
        }
    })
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA")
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
            check(zipFile.getEntry("io/github/woxloi/afs/storage/AfsConfigurationFileStore.class") != null) {
                "The distribution JAR does not include the AFS storage runtime dependency"
            }
            check(zipFile.getEntry("org/bukkit/plugin/java/JavaPlugin.class") == null) {
                "The distribution JAR must not package the Paper API"
            }
        }
    }
}
