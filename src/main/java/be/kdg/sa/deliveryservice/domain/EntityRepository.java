package be.kdg.sa.deliveryservice.domain;

import java.util.Optional;

public interface EntityRepository<T, ID> {
    T save(T entity);
    Optional<T> findById(ID id);
    void delete(T entity);
}
