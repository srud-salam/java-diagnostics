package dev.javadiagnostics.jpa;

import jakarta.persistence.EntityManager;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JpaInspectorTest {
    @Test void closedManagerDoesNotQueryFlushModeOrTransaction() {
        var manager = (EntityManager) Proxy.newProxyInstance(EntityManager.class.getClassLoader(),
                new Class<?>[]{EntityManager.class}, (proxy, method, args) -> {
                    if (method.getName().equals("isOpen")) return false;
                    throw new AssertionError("Unexpected call: " + method.getName());
                });
        var result = new JpaInspector(manager).inspectEntityManager();
        assertFalse(result.open());
        assertNull(result.joinedToTransaction());
        assertNull(result.flushMode());
    }
}
