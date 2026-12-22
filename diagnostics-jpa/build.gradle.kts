plugins { `java-library` }

dependencies {
    api(project(":diagnostics-core"))
    api("jakarta.persistence:jakarta.persistence-api:3.2.0")
}
