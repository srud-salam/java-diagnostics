plugins { `java-library` }

dependencies {
    api(project(":diagnostics-core"))
    api("org.springframework:spring-tx:7.0.1")
    api("org.springframework:spring-context:7.1.1")
    api("org.springframework:spring-aop:7.0.1")
}
