# TransactionInspector

**Module:** `diagnostics-spring`  
**Package:** `dev.javadiagnostics.spring`

## Responsibility

Inspect current-thread Spring transactional state and bound resources.

## Usage

```java
var context = TransactionInspector.inspectTransactionContext(postgres::inspectSession);
```

Examples assume relevant objects and ordinary Java imports are available in your application or test.

## Contract and limitations

Typed transaction and resource snapshots; inspect only the worker thread owning the transaction.

See the [detailed API guide](../api/transactions.md) for method coverage and practical examples.
