plugins { `java-library` }

dependencies {
    api(project(":diagnostics-core"))
    api("tools.jackson.core:jackson-databind:3.0.2")
}
