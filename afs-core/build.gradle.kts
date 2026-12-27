description = "Paper-independent AFS domain and validation types."

dependencies {
    api(project(":afs-api"))
}

dependencies {
    api(project(":afs-api"))
    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}
