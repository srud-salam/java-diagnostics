# Java Diagnostics — architecture

## Objective

Enable developers to understand Java execution and diagnose problems in any Java
application. The library should be equally valuable for learning, debugging,
investigating performance, developing enterprise services and testing.
A test is only one consumer.

## Five capabilities

| Capability | Questions |
|---|---|
| Structural inspection | What fields, methods, types and interfaces does this class expose? |
| State inspection | What is the current value, identity, transaction, lock or resource state? |
| Execution observation | Which operation ran, when, in which order, and for how long? |
| Failure analysis | Which exception occurred, what caused it, and where did it originate? |
| Presentation | How do I compare snapshots, view a timeline or display a readable table? |

```mermaid
flowchart TD
    Application[Java application / IDE debugger / test]
    Application --> Structural[Class and object inspectors]
    Application --> Runtime[Runtime, JVM, concurrency inspectors]
    Application --> Trace[Explicit TraceSession scopes]
    Application --> Adapters[Optional Spring, JDBC, JPA, PostgreSQL inspectors]
    Structural --> Data[Diagnostic snapshots]
    Runtime --> Data
    Trace --> Data
    Adapters --> Data
    Data --> Formatter[DebugFormatter strategy]
    Formatter --> Printer[DebugPrinter]
    Formatter --> Return[Formatted String in debugger]
    Printer --> Console[Console or injected PrintStream]
```

## Module dependencies

```mermaid
flowchart BT
    spring[diagnostics-spring] --> core[diagnostics-core]
    jdbc[diagnostics-jdbc] --> core
    hikari[diagnostics-hikari] --> jdbc
    jpa[diagnostics-jpa] --> core
    pg[diagnostics-postgresql] --> core
    json[diagnostics-json] --> core
    test[diagnostics-test-support] --> spring
    test --> core
```

Core is a Java 21+ library. All production inspections work without JUnit. Optional
adapters have their own infrastructure dependencies; PostgreSQL intentionally uses
Spring JDBC so queries can participate in an existing Spring-bound transaction.
The test-support module alone owns bounded awaits and concurrent transaction helpers.

## Patterns

- **Single responsibility:** domain inspectors collect state; TraceSession collects
  explicit execution events; formatters render; DebugPrinter writes to a supplied stream.
- **Strategy:** table, JSON and timeline formatters implement DebugFormatter. A
  two-snapshot comparison is a distinct operation.
- **Composition:** a caller can combine snapshots and checkpoints, selecting only
  domain modules required. No broad facade or globally accessible singleton.
- **Dependency injection:** JdbcTemplate, EntityManager, JsonMapper, PrintStream
  and Clock are supplied explicitly where applicable.
- **Typed snapshots:** Java records provide stable schemas and accessible fields;
  generic SQL returns maps. Raw values are not guaranteed deeply immutable;
  trace checkpoints normalize detached data when captured.
- **Opt-in reflection:** class metadata reads declared type structure; object
  inspection reads only explicitly named instance fields. It does not call getters,
  invoke methods or bypass JPMS access checks.
- **Bounded tracing:** per-session event capacity; nested spans per thread;
  original return/exception preserved under ordinary operation; no automatic
  invocation interception. Dropped events are reported.

## Runtime workflow

```mermaid
sequenceDiagram
    participant U as Developer / code
    participant T as TraceSession
    participant I as Inspector
    participant F as Formatter
    U->>T: observe("operation", supplier)
    T->>T: START, span and thread ID
    U->>I: inspectFields / inspectSession
    I-->>U: snapshot
    U->>T: checkpoint("before", snapshot)
    U->>U: Execute application logic
    U->>T: checkpoint("after", snapshot)
    T->>T: END or ERROR, duration
    T-->>U: Original return value or exception
    U->>F: format(trace.snapshot())
    F-->>U: Timeline / table / JSON
```

This is a developer-controlled diagnostic tool, not an always-on telemetry system.
Timers include instrumentation overhead; concurrent observations are point-in-time.
Virtual threads are inspectable directly, while JVM management enumeration does not
enumerate every virtual thread. Live bug investigation must account for sampling,
resources, timing and observer effects. Neither an observed lock nor an exception
automatically proves root cause.

## Future layers

The initial library is embedded and debugger-friendly. A JDK Flight Recorder
adapter, local CLI, explicitly authorised Java agent and interactive visualisation
are later options, not features of this release. Design the capture format and
privacy policies before introducing automatic instrumentation.
