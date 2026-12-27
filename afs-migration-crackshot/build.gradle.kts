description = "Paper-independent CrackShot source-document inspection boundary."

dependencies {
    api(project(":afs-migration-api"))
    implementation("org.yaml:snakeyaml:2.7")
    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}
