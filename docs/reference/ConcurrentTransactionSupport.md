# ConcurrentTransactionSupport

**Module:** `diagnostics-test-support`  
**Package:** `dev.javadiagnostics.testsupport`

## Responsibility

Own virtual-thread executor and create independent Spring transactions.

## Usage

```java
try (var support = new ConcurrentTransactionSupport(transactionManager)) {
    var result = Await.result(support.submitInTransaction(TransactionInspector::inspectTransaction), Duration.ofSeconds(5));
}
```

Examples assume relevant objects and ordinary Java imports are available in your application or test.

## Contract and limitations

AutoCloseable; returns Future on submissions; explicit isolation supported; caller awaits before bounded teardown.

See the [detailed API guide](../api/test-support.md) for method coverage and practical examples.
