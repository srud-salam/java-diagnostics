# Security and privacy

Java Diagnostics is intended for developer-controlled runtime investigation.
It is not an always-on production service, remote agent or telemetry exporter.
No capture is enabled until explicitly called.

- Avoid secrets, credentials, customer identifiers, payment data, raw SQL
  parameter values and sensitive messages in output. Review snapshots before
  storing or sharing them. Field-name redaction is heuristic, not a data-loss guarantee.
- Read only explicitly selected permitted fields. Do not open restricted JVM
  modules or elevate privileges solely for diagnosis.
- Runtime introspection and extra SQL can affect timing, lock duration and
  connection use. Use separate observers, short durations and least-privilege grants.
- TraceSession caps event count; snapshot normalization also limits traversal, but is not a strict payload byte limit. Use small, detached data;
  never inspect arbitrary live ORM collections automatically.
- Exception messages are excluded unless requested. Labels and selected
  checkpoint values remain caller-controlled, so do not embed secrets.
- Do not run outside a controlled environment without reviewing access control,
  performance, data retention and security policies.
- Report potential vulnerabilities privately to the repository maintainer.
  No production support, security certification or SLA is implied.
