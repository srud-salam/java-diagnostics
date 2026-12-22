# Installation

Requires JDK 21 or newer. The revised library has also been verified on Java 26. The included Gradle Wrapper is 9.9.2.

```bash
./gradlew --version
./gradlew clean test publishToMavenLocal
```

Add the module to an ordinary application:

```kotlin
repositories { mavenLocal(); mavenCentral() }

dependencies {
    implementation("dev.javadiagnostics:diagnostics-core:0.1.0-SNAPSHOT")
    // Choose only the runtime adapters required by your code:
    implementation("dev.javadiagnostics:diagnostics-spring:0.1.0-SNAPSHOT")
    implementation("dev.javadiagnostics:diagnostics-postgresql:0.1.0-SNAPSHOT")
    implementation("dev.javadiagnostics:diagnostics-jpa:0.1.0-SNAPSHOT")
    implementation("dev.javadiagnostics:diagnostics-hikari:0.1.0-SNAPSHOT")
    implementation("dev.javadiagnostics:diagnostics-json:0.1.0-SNAPSHOT")

    // Only if your tests need execution/coordination helpers:
    testImplementation("dev.javadiagnostics:diagnostics-test-support:0.1.0-SNAPSHOT")
}
```

Do not add unused modules. Core needs only the JDK. Use `testImplementation`
instead of `implementation` if inspection will only run in test source sets.
Dependencies in an ordinary application may be enabled only in a development
profile at the consumer's discretion; the library never installs itself globally.

Maven:

```xml
<dependency>
  <groupId>dev.javadiagnostics</groupId>
  <artifactId>diagnostics-core</artifactId>
  <version>0.1.0-SNAPSHOT</version>
</dependency>
```

The coordinates are provisional, available locally only after publication. For
remote release, choose a namespace you control and review all publishing metadata.
Use `mavenLocal()` only for local development; production builds should use a
trusted, versioned remote repository.

Adapters require their matching ecosystem: Spring Framework 7, Jakarta Persistence
3.2 API plus the consumer's provider, HikariCP 7 and Jackson 3. PostgreSQL expects
the consuming service to supply a PostgreSQL JDBC driver and configure the
appropriate DataSource. See [module guides](modules/core.md).
