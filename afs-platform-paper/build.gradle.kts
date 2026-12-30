description = "Paper platform integration for AdvancedFirearmSystems."

val paperApiVersion = providers.gradleProperty("paperApiVersion").get()

dependencies {
    api(project(":afs-api"))
    implementation(project(":afs-core"))
    compileOnly("io.papermc.paper:paper-api:$paperApiVersion")
    testImplementation("io.papermc.paper:paper-api:$paperApiVersion")
    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}
