package be.kdg.sa.deliveryservice.infrastructure.persistence.assignment;

import be.kdg.sa.deliveryservice.domain.assignment.Assignment;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentId;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentRepository;
import be.kdg.sa.deliveryservice.domain.assignment.CourierId;
import be.kdg.sa.deliveryservice.infrastructure.persistence.assignment.jpa.JpaAssignmentEntity;
import be.kdg.sa.deliveryservice.infrastructure.persistence.assignment.jpa.JpaAssignmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbAssignmentRepository implements AssignmentRepository {

    private final JpaAssignmentRepository jpaAssignmentRepository;
    private static final Logger logger = LoggerFactory.getLogger(DbAssignmentRepository.class);

    public DbAssignmentRepository(final JpaAssignmentRepository jpaAssignmentRepository) {
        this.jpaAssignmentRepository = jpaAssignmentRepository;
    }

    // SELECT

    @Override
    public Optional<Assignment> findById(final AssignmentId id) {
        return jpaAssignmentRepository.findById(id.value())
                .map(JpaAssignmentEntity::toDomain);
    }

    @Override
    public List<Assignment> findAll() {
        return jpaAssignmentRepository.findAll()
                .stream()
                .map(JpaAssignmentEntity::toDomain)
                .toList();
    }

    @Override
    public List<Assignment> findAllOpenAssignments() {
        return jpaAssignmentRepository.findAllOpenAssignments()
                .stream()
                .map(JpaAssignmentEntity::toDomain)
                .toList();
    }

    @Override
    public boolean existsActiveAssignmentForCourier(final CourierId id) {
        return jpaAssignmentRepository.existsActiveAssignmentForCourier(id.value());
    }

    @Override
    public Optional<Assignment> findActiveAssignmentForCourier(final CourierId id) {
        return jpaAssignmentRepository.findActiveAssignmentsForCourier(id.value())
                .map(JpaAssignmentEntity::toDomain);
    }

    // INSERT / UPDATE

    @Override
    public void save(final Assignment assignment) {
        try {
            jpaAssignmentRepository.save(JpaAssignmentEntity.fromDomain(assignment));
            logger.info("Assignment {} saved successfully", assignment.getId());
        } catch (Exception ex) {
            logger.error("Failed to save assignment {}", assignment.getId(), ex);
            throw ex;
        }
    }

    // DELETE

    @Override
    public void delete(final Assignment assignment) {
        try {
            jpaAssignmentRepository.delete(JpaAssignmentEntity.fromDomain(assignment));
            logger.info("Assignment {} deleted successfully", assignment.getId());
        } catch (Exception ex) {
            logger.error("Failed to delete assignment {}", assignment.getId(), ex);
            throw ex;
        }
    }

}
