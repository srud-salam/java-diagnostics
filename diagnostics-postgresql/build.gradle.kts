plugins { `java-library` }

dependencies {
    api(project(":diagnostics-core"))
    api("org.springframework:spring-jdbc:7.0.1")
    testImplementation("org.testcontainers:postgresql:1.21.3")
    testRuntimeOnly("org.postgresql:postgresql:42.7.15")
}
