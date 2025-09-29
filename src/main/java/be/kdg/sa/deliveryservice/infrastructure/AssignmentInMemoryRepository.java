package be.kdg.sa.deliveryservice.infrastructure;

import be.kdg.sa.deliveryservice.domain.assignment.Assignment;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentId;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class AssignmentInMemoryRepository implements AssignmentRepository {
    private final Map<AssignmentId, Assignment> assignments = new HashMap<>();

    @Override
    public Optional<Assignment> findById(AssignmentId id) {
        return Optional.ofNullable(assignments.get(id));
    }

    @Override
    public Assignment save(Assignment entity) {
        assignments.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public void delete(Assignment entity) {
        assignments.remove(entity.getId());
    }
}
