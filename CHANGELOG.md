# Changelog

## 0.1.0-SNAPSHOT — runtime-first redesign

- Renamed to Java Diagnostics; general application debugging, learning and runtime investigation.
- Isolated test execution and bounded awaits in optional diagnostics-test-support.
- Added class metadata, explicitly selected object fields, exception cause/stack diagnostics and JVM runtime counters.
- Added bounded explicit execution traces, nested spans, checkpoints and timeline formatting.
- Added Spring bean-definition and AOP proxy inspection.
- Retained concurrency, JDBC, HikariCP, JPA, PostgreSQL and output formatting.
- Added a standalone runtime learning demo, one Markdown reference page per class, and bug-investigation guides.
- Gradle wrapper, CI and local Maven publication retained. No public release yet.
