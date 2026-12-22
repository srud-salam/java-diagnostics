package dev.javadiagnostics.spring;

import org.junit.jupiter.api.Test;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.beans.factory.support.RootBeanDefinition;
import static org.junit.jupiter.api.Assertions.*;

class SpringInspectorTest {
    public static class Sample {
        public Sample() { throw new AssertionError("must not instantiate during definition inspection"); }
    }
    @Test void inspectsMetadataWithoutCreatingBean() {
        var factory = new DefaultListableBeanFactory();
        var definition = new RootBeanDefinition(Sample.class);
        definition.setLazyInit(true);
        factory.registerBeanDefinition("sample", definition);
        var snapshot = SpringInspector.inspectBeanDefinition(factory, "sample");
        assertTrue(snapshot.lazyInit());
        assertTrue(snapshot.singleton());
        assertTrue(SpringInspector.inspectBeanNames(factory).contains("sample"));
        assertFalse(factory.containsSingleton("sample"));
    }
    @Test void distinguishesAopProxyFromOrdinaryObject() {
        var plain = new Object();
        assertFalse(SpringInspector.inspectProxy(plain).aopProxy());
        var factory = new ProxyFactory((Runnable) () -> { throw new AssertionError("must not call target"); });
        factory.setInterfaces(Runnable.class);
        var proxy = factory.getProxy();
        assertTrue(SpringInspector.inspectProxy(proxy).aopProxy());
        assertTrue(SpringInspector.inspectProxy(proxy).jdkProxy());
    }
}
