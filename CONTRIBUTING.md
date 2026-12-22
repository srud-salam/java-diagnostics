# Contributing

1. Open an issue explaining the runtime diagnostic problem and expected result.
2. Fork and create a feature branch.
3. Add functionality to its existing domain module, not a catch-all utility.
4. Keep generic APIs independent of application tables and business entities.
5. Return typed, public data-only records where the schema is stable.
6. Update the module/API Markdown guides and add deterministic tests.
7. Run `./gradlew clean test` and opt into the Docker PostgreSQL tests.
8. Submit a pull request describing behavior, limitations and testing.

Prefer explicit dependencies and composition. Do not add an abstraction
or dependency without a clear requirement. Do not add employer-owned code,
credentials, customer data, or production SQL traces.
