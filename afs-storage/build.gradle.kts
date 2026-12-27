description = "Paper-independent YAML serialization for the AFS configuration model."

dependencies {
    api(project(":afs-core"))
    implementation("org.yaml:snakeyaml:2.7")
    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}
