rootProject.name = "java-diagnostics"
include("diagnostics-core", "diagnostics-json", "diagnostics-spring",
        "diagnostics-jdbc", "diagnostics-hikari", "diagnostics-jpa", "diagnostics-postgresql", "diagnostics-test-support")
dependencyResolutionManagement {
    repositories { mavenCentral() }
}
