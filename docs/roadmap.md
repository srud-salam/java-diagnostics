# Product roadmap

## Implemented initial source release

Runtime object/class structure, selected fields, exception causes and stack
frames, JVM counters, concurrency, explicit nested trace sessions, timeline/
table/JSON/comparison formatting, Spring proxy/definition/transaction, JDBC,
HikariCP, JPA and PostgreSQL inspection. Optional test-support.

## Proposed next layers

1. Richer data inspection: configurable value limits, DTO projections and redaction policies, plus local JSON file export.
2. JVM diagnostics: Java Flight Recorder (JFR) analysis; CPU profiling, allocation
   and thread timelines, practical learning experiments.
3. Integration diagnostics: HTTP request/response metadata, Hibernate SQL and
   statistics, Kafka and Azure Event Hubs trace context and delivery diagnostics.
4. Optional Java agent: explicit, scoped automatic method interception and
   timing using supported instrumentation APIs; no arbitrary variable capture
   guarantee. Privacy controls, filtering, overhead measurement and consent
   are prerequisites.
5. Developer tools: local CLI, visual timeline, runtime object graph, and
   optionally IDE integration.

These are proposals, not implemented features or guaranteed release dates.
Prioritize reliable local observation and opt-in capture over indiscriminate
instrumentation.
