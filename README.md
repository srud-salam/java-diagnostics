# Java Diagnostics

**See how your Java code works. Learn runtime behaviour. Investigate bugs with evidence.**

Java Diagnostics is an on-demand, modular toolkit for understanding code execution,
application state, JVM behaviour, Spring internals, concurrency, persistence and databases.
It is not a JUnit utility, and the core has no external runtime dependencies.

Use it from a normal application, a developer console, a debugger, a learning experiment,
a controlled incident investigation or an automated test.

> Initial source release, 0.1.0-SNAPSHOT. Not published to GitHub or Maven Central.
> The proposed namespace is `dev.javadiagnostics`; confirm ownership and licence before publishing.

## Understand a running program

```mermaid
flowchart TD
    App[Java code / debugger] --> Inspect[Inspect state]
    App --> Trace[Observe selected code execution]
    Inspect --> Snap[Diagnostic snapshots]
    Trace --> Snap
    Snap --> Print[Formatting strategies]
    Print --> Table[Tables]
    Print --> Timeline[Execution timeline]
    Print --> JSON[JSON]
    Print --> Compare[Before / after comparison]
```

Explicit inspection answers **what is happening now?** Execution timelines answer
**what happened first, how long did it take and where did it fail?** The library
does not automatically step through every instruction, discover local variables
inside arbitrary stack frames, find every bug or replace your IDE debugger.

## Quick start

Prerequisites: Java 21+, Gradle Wrapper 9.9.2.

```bash
./gradlew clean test publishToMavenLocal
```

Use the local library in an ordinary application:

```kotlin
repositories {
    mavenLocal()
    mavenCentral()
}

dependencies {
    implementation("dev.javadiagnostics:diagnostics-core:0.1.0-SNAPSHOT")
}
```

For example:

```java
import dev.javadiagnostics.DebugPrinter;
import dev.javadiagnostics.format.TableFormatter;
import dev.javadiagnostics.format.TimelineFormatter;
import dev.javadiagnostics.trace.TraceSession;
import dev.javadiagnostics.concurrent.ConcurrencyInspector;

import java.util.Map;

var trace = new TraceSession();
int total = trace.observe("calculateTotal", () -> {
    int quantity = 3;
    int price = 12;
    trace.checkpoint("input", Map.of("quantity", quantity, "price", price));
    return trace.observe("multiply", () -> quantity * price);
});

new DebugPrinter(new TimelineFormatter(), System.out)
    .print("EXECUTION FLOW", trace.snapshot());
new DebugPrinter(new TableFormatter(), System.out)
    .print("CURRENT THREAD", ConcurrencyInspector.inspectCurrentThread());
```

Illustrative timeline (elapsed time and IDs vary):

```text
SEQ           +MS EVENT       THREAD   SPAN     PARENT    DURATION MS LABEL
1           0.120 START       3        1        -                   - calculateTotal
2           0.421 CHECKPOINT  3        1        -                   - input
3           0.525 START       3        2        1                   - multiply
4           0.565 END         3        2        1               0.040 multiply
5           0.605 END         3        1        -               0.485 calculateTotal
```

Run the supplied standalone learning example:

```bash
./gradlew :diagnostics-core:jar
java --class-path diagnostics-core/build/libs/diagnostics-core-0.1.0-SNAPSHOT.jar examples/runtime-demo/RuntimeDemo.java
```

The example deliberately triggers a validation exception and captures the
class structure, object state, failure, execution timeline, checkpoint details,
before/after state and JVM runtime.

## Choose your modules

| Module | Purpose | Runtime dependencies |
|---|---|---|
| [diagnostics-core](docs/modules/core.md) | Class/object inspection, exceptions, snapshot differences, execution tracing, threads, JVM, formatting | JDK only |
| [diagnostics-spring](docs/modules/spring.md) | Spring beans, AOP proxies, transaction state | Spring TX, context, AOP |
| [diagnostics-jdbc](docs/modules/jdbc.md) | JDBC connections and DataSource | Core + JDK |
| [diagnostics-hikari](docs/modules/hikari.md) | HikariCP pool state | JDBC + HikariCP |
| [diagnostics-jpa](docs/modules/jpa.md) | JPA persistence state, entity versions and lock mode | Core + Jakarta Persistence 3.2 |
| [diagnostics-postgresql](docs/modules/postgresql.md) | DB sessions, locks, blocking and version-related investigation | Core + Spring JDBC |
| [diagnostics-json](docs/modules/json.md) | JSON output strategy | Core + Jackson 3 |
| [diagnostics-test-support](docs/modules/test-support.md) | Optional bounded awaits and concurrent transaction test execution | Core + Spring |

No framework dependency in the core. Use normal `implementation` for application
diagnostics; use `testImplementation` when only needed in tests. The optional
test-support module is deliberately separated from all runtime inspectors.

## Documentation

- [Architecture and product scope](docs/architecture.md)
- [Installation and dependency selection](docs/installation.md)
- [Class reference (one Markdown file per class)](docs/reference/README.md)
- [API guides](docs/api/README.md)
- [Learning with runtime diagnostics](docs/examples/runtime-demo.md)
- [Go deeper in the Orders Service](docs/examples/orders-service.md)
- [Using VS Code to inspect live state](docs/guides/vscode.md)
- [Diagnosing common bugs](docs/guides/diagnosing-bugs.md)
- [Testing the library](docs/guides/testing.md)
- [Build verification](VERIFICATION.md)
- [GitHub and releases](docs/guides/releasing.md)
- [Roadmap](docs/roadmap.md)
- [Security](SECURITY.md), [contributing](CONTRIBUTING.md), [changelog](CHANGELOG.md)

## Design boundaries

Inspectors collect state; trace sessions explicitly observe an invocation; formatters
render snapshots. No implicit background agent, perpetual collection, remote data
transfer or automatic logging. All examples opt in to capture. Do not capture
sensitive data or use arbitrary reflective field access on third-party live objects
in a production environment. SQL diagnostics can influence timing and availability.
Sessions and snapshot traversal have limits; checkpoint payloads should still be small, detached data. Exception messages are excluded by default. Read [security](SECURITY.md)
before use outside local development.

## Licence

[Apache License 2.0](LICENSE), proposed pending confirmation before public release.
