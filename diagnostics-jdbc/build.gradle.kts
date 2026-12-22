plugins { `java-library` }
dependencies {
    api(project(":diagnostics-core"))
    testRuntimeOnly("com.h2database:h2:2.3.232")
}
