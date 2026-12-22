plugins { `java-library` }
dependencies {
    api(project(":diagnostics-core"))
    api(project(":diagnostics-spring"))
    testImplementation("org.springframework:spring-jdbc:7.0.1")
    testRuntimeOnly("com.h2database:h2:2.3.232")
}
