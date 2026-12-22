package dev.javadiagnostics.spring;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import org.springframework.aop.framework.Advised;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;

/** Spring proxy and bean definition metadata; never calls a target method or obtains a bean by name. */
public final class SpringInspector {
    private SpringInspector() {}
    public record ProxySnapshot(String runtimeClass, String targetClass, boolean aopProxy,
            boolean jdkProxy, boolean cglibProxy, List<String> advisorTypes) {
        public ProxySnapshot { advisorTypes = List.copyOf(advisorTypes); }
    }
    public record BeanDefinitionSnapshot(String name, String beanClassName, String scope,
            boolean singleton, boolean prototype, boolean lazyInit, boolean primary,
            String factoryBeanName, String factoryMethodName, int role) {}
    public static ProxySnapshot inspectProxy(Object bean) {
        Objects.requireNonNull(bean, "bean");
        var advisors = bean instanceof Advised advised
                ? Arrays.stream(advised.getAdvisors()).map(a -> a.getClass().getName()).toList() : List.<String>of();
        return new ProxySnapshot(bean.getClass().getName(), AopUtils.getTargetClass(bean).getName(),
                AopUtils.isAopProxy(bean), AopUtils.isJdkDynamicProxy(bean), AopUtils.isCglibProxy(bean), advisors);
    }
    public static List<String> inspectBeanNames(ConfigurableListableBeanFactory factory) {
        return Arrays.stream(factory.getBeanDefinitionNames()).sorted().toList();
    }
    public static BeanDefinitionSnapshot inspectBeanDefinition(ConfigurableListableBeanFactory factory, String name) {
        var bean = factory.getBeanDefinition(name);
        return new BeanDefinitionSnapshot(name, bean.getBeanClassName(), bean.getScope(),
                bean.isSingleton(), bean.isPrototype(), bean.isLazyInit(), bean.isPrimary(),
                bean.getFactoryBeanName(), bean.getFactoryMethodName(), bean.getRole());
    }
}
