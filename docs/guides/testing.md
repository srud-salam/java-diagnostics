# Testing and verification

From repository root:

```bash
./gradlew clean test
./gradlew check
./gradlew publishToMavenLocal
```

The tests cover class/object/exception/runtime inspection, nested trace scopes, timelines, Spring proxy/bean definitions, core record snapshots, virtual-thread work, synchronization
observation, lock and pool inspection, formatting, JSON, transaction
commit/rollback and context cleanup with H2, JDBC connection ownership, and
closed JPA manager behavior. The JPA API smoke test is not a replacement
for provider-specific integration tests.

The PostgreSQL integration test is opted in via Docker:

```bash
RUN_POSTGRES_TESTS=true ./gradlew :diagnostics-postgresql:test --rerun-tasks
```

It provisions a PostgreSQL 16 container, installs pgrowlocks into its test
database, proves row-lock observation and independent session IDs and
checks an independent SELECT FOR UPDATE NOWAIT error (55P03) while the owner
holds a conflicting lock, and observes a real blocked session from a third connection. It verifies release after commit. Docker capability
and image pull access are required.

CI runs the build on Java 21 and Java 26, with the PostgreSQL integration test
enabled. The workflow is included, but CI results are only available after
pushing to GitHub and letting it run. Test results are written under each
module's build/reports/tests/test directory.

## Testing rules

1. Arrange committed fixture data. A worker transaction cannot see uncommitted
   fixture writes from the main test transaction.
2. Use bounded awaits and JUnit timeouts; avoid relying on sleeps for assertions.
3. Use try/finally to release latches; await task results before teardown.
4. Assert behavior, including rollback, lock contention and release, rather than
   comparing transient thread snapshots to an assumed scheduler state.
5. Make monitoring connections independent. Verify a sufficient pool capacity.
6. Keep test credentials, local database names and company data out of public examples.

References: [Gradle testing](https://docs.gradle.org/current/userguide/java_testing.html),
[Testcontainers PostgreSQL](https://java.testcontainers.org/modules/databases/postgres/).
