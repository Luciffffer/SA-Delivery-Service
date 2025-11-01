package be.kdg.sa.deliveryservice.infrastructure.persistence.assignment;

import be.kdg.sa.deliveryservice.domain.assignment.Assignment;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentId;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentRepository;
import be.kdg.sa.deliveryservice.domain.courier.CourierId;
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
        logger.debug("Retrieving Assignment with id: {}", id.value());
        try {
            return jpaAssignmentRepository.findById(id.value())
                    .map(JpaAssignmentEntity::toDomain);
        } catch (Exception e) {
            logger.error("Error while retrieving Assignment with id: {}", id.value(), e);
            throw e;
        }
    }

    @Override
    public List<Assignment> findAll() {
        logger.debug("Retrieving all Assignments");
        try {
            return jpaAssignmentRepository.findAll()
                    .stream()
                    .map(JpaAssignmentEntity::toDomain)
                    .toList();
        } catch (Exception e) {
            logger.error("Error while retrieving all Assignments", e);
            throw e;
        }
    }

    @Override
    public List<Assignment> findAllOpenAssignments() {
        logger.debug("Retrieving all open Assignments");
        try {
            return jpaAssignmentRepository.findAllOpenAssignments()
                    .stream()
                    .map(JpaAssignmentEntity::toDomain)
                    .toList();
        } catch (Exception e) {
            logger.error("Error while retrieving all open Assignments", e);
            throw e;
        }
    }

    @Override
    public boolean existsActiveAssignmentForCourier(final CourierId id) {
        logger.debug("Checking if active Assignment exists for courier id: {}", id.value());
        try {
            return jpaAssignmentRepository.existsActiveAssignmentForCourier(id.value());
        } catch (Exception e) {
            logger.error("Error while checking if active Assignment exists for courier id: {}", id.value(), e);
            throw e;
        }
    }

    @Override
    public Optional<Assignment> findActiveAssignmentForCourier(final CourierId id) {
        logger.debug("Retrieving active Assignment for courier id: {}", id.value());
        try {
            return jpaAssignmentRepository.findActiveAssignmentsForCourier(id.value())
                    .map(JpaAssignmentEntity::toDomain);
        } catch (Exception e) {
            logger.error("Error while retrieving active Assignment for courier id: {}", id.value(), e);
            throw e;
        }
    }

    // INSERT / UPDATE

    @Override
    public void save(final Assignment assignment) {
        logger.debug("Saving Assignment {}", assignment);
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
        logger.debug("Deleting Assignment {}", assignment);
        try {
            jpaAssignmentRepository.delete(JpaAssignmentEntity.fromDomain(assignment));
            logger.info("Assignment {} deleted successfully", assignment.getId());
        } catch (Exception ex) {
            logger.error("Failed to delete assignment {}", assignment.getId(), ex);
            throw ex;
        }
    }

}
