# JpaInspector

Module: `diagnostics-jpa`. Package: `dev.javadiagnostics.jpa`.

Use the active EntityManager provided by the consuming application.
No JPA implementation is bundled. Jakarta Persistence 3.2 is required for
PersistenceUnitUtil.getVersion.

| Method | Snapshot |
|---|---|
| `inspectEntityManager()` | type, identity, open, transaction membership, flush mode |
| `inspectEntity(Object)` | identifier, version if loaded, managed state, loaded flag, lock mode when managed and joined |

```java
var jpa = new JpaInspector(entityManager);
var order = orderRepository.findByIdForUpdate(orderId).orElseThrow();
printer.print("JPA ORDER", jpa.inspectEntity(order));
```

Call within the relevant transaction. A null lock mode means not inspected;
it is not proof of absence of a physical database lock. An optimistic version
may not change until the ORM flushes. A pessimistic read can hold a database
lock without changing the version. Provider metadata calls can have side
effects; the inspector deliberately does not flush, refresh or request locks.
Avoid invoking this against an EntityManager owned by another thread, or
serializing a raw managed entity. For composite IDs, use a known-safe diagnostic
record or extract primitive ID parts if needed.
