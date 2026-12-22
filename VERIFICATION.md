# Build verification

The runtime-first revision was verified on 20 December 2026 with Gradle 9.9.2.

| Environment | Compilation | Tests | Local Maven publication | Standalone runtime example |
|---|---|---|---|---|
| JDK 21.0.13.1 | All eight modules passed | 30 passed, 1 skipped | Passed | Passed |
| JDK 26.0.2.1 | All eight modules passed | 30 passed, 1 skipped | Passed | Passed |

Both runs compiled Java sources with release 21 using the verified Gradle 9.9.2
distribution. The Gradle wrapper retains the official distribution checksum.

| Module | Passed | Skipped | Failed |
|---|---:|---:|---:|
| diagnostics-core | 23 | 0 | 0 |
| diagnostics-hikari | 1 | 0 | 0 |
| diagnostics-jdbc | 1 | 0 | 0 |
| diagnostics-jpa | 1 | 0 | 0 |
| diagnostics-json | 1 | 0 | 0 |
| diagnostics-postgresql | 0 | 1 | 0 |
| diagnostics-spring | 2 | 0 | 0 |
| diagnostics-test-support | 1 | 0 | 0 |

The ordinary Java source-file demo was executed on both JDKs: its trace showed the
successful increment followed by a validation failure; the structural diff
showed the captured value changing from 0 to 3. It used only the core JAR.

The PostgreSQL Docker integration test compiled but was skipped because Docker
is unavailable in this execution environment. Run it on a Docker-enabled machine
or via the included CI. JPA coverage is an API smoke test, not validation of all
ORM provider versions. Javadoc JARs built with missing-comment warnings;
Markdown guides document the public components.

No remote repository or Maven Central publication has been made.

```bash
./gradlew clean test publishToMavenLocal
java --class-path diagnostics-core/build/libs/diagnostics-core-0.1.0-SNAPSHOT.jar examples/runtime-demo/RuntimeDemo.java
RUN_POSTGRES_TESTS=true ./gradlew :diagnostics-postgresql:test --rerun-tasks
```
