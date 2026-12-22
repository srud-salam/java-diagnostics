plugins { `java-library` }

dependencies {
    api(project(":diagnostics-jdbc"))
    api("com.zaxxer:HikariCP:7.0.2")
}
