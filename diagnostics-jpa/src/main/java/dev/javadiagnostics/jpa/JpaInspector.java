package dev.javadiagnostics.jpa;

import jakarta.persistence.EntityManager;
import jakarta.persistence.FlushModeType;
import jakarta.persistence.LockModeType;
import java.util.Objects;

/** Use the caller's EntityManager; never flush, refresh, or lock an entity. */
public final class JpaInspector {
    private final EntityManager entityManager;
    public JpaInspector(EntityManager entityManager) {
        this.entityManager = Objects.requireNonNull(entityManager);
    }
    public record EntityManagerSnapshot(String type, int identity, boolean open, Boolean joinedToTransaction,
            FlushModeType flushMode) {}
    public record EntitySnapshot(String type, int identity, Object id, Object version, boolean loaded,
            boolean managed, LockModeType lockMode) {}
    public EntityManagerSnapshot inspectEntityManager() {
        boolean open = entityManager.isOpen();
        return new EntityManagerSnapshot(entityManager.getClass().getName(), System.identityHashCode(entityManager),
                open, open ? entityManager.isJoinedToTransaction() : null,
                open ? entityManager.getFlushMode() : null);
    }
    public EntitySnapshot inspectEntity(Object entity) {
        Objects.requireNonNull(entity);
        var util = entityManager.getEntityManagerFactory().getPersistenceUnitUtil();
        boolean managed = entityManager.contains(entity);
        boolean loaded = util.isLoaded(entity);
        return new EntitySnapshot(entity.getClass().getName(), System.identityHashCode(entity), util.getIdentifier(entity),
                loaded ? util.getVersion(entity) : null, loaded, managed,
                managed && entityManager.isJoinedToTransaction() ? entityManager.getLockMode(entity) : null);
    }
}
