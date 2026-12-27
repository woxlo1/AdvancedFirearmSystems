description = "Paper platform integration for AdvancedFirearmSystems."

val paperApiVersion = providers.gradleProperty("paperApiVersion").get()

dependencies {
    api(project(":afs-api"))
    implementation(project(":afs-core"))
    compileOnly("io.papermc.paper:paper-api:$paperApiVersion")
}
