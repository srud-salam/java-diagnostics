# SpringInspector

Module: diagnostics-spring. Package: dev.javadiagnostics.spring.

| Method | Behaviour |
|---|---|
| inspectProxy(Object) | Runtime class, target class, AOP/JDK/CGLIB flags, advisor types |
| inspectBeanNames(ConfigurableListableBeanFactory) | Sorted local bean definition names |
| inspectBeanDefinition(ConfigurableListableBeanFactory, String) | Bean class, scope, laziness, primary flag, factory metadata |

```java
printer.print("SERVICE PROXY", SpringInspector.inspectProxy(orderService));
printer.print("BEAN DEFINITION",
    SpringInspector.inspectBeanDefinition(applicationContext.getBeanFactory(), "orderService"));
```

The second example assumes a ConfigurableApplicationContext or equivalent factory.
These methods do not call the bean's business methods or obtain a target instance
or create a bean. They work on already supplied objects and local definitions.
A bean class name may be null for definitions using suppliers or factories. A proxy
snapshot alone does not prove whether a particular invocation traversed a given
advisor. See [transaction diagnostics](transactions.md) to inspect the actual
transaction inside a running method.
