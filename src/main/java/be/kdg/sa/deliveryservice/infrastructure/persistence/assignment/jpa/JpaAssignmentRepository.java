package be.kdg.sa.deliveryservice.infrastructure.persistence.assignment.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaAssignmentRepository extends JpaRepository<JpaAssignmentEntity, UUID> {

    // Find all open assignments
    @Query("SELECT a FROM JpaAssignmentEntity a WHERE a.state = 'OPEN'")
    List<JpaAssignmentEntity> findAllOpenAssignments();

    // Find active assignment for courier
    @Query("SELECT a FROM JpaAssignmentEntity a WHERE a.courierId = :courierId AND a.state != 'DELIVERED'")
    Optional<JpaAssignmentEntity> findActiveAssignmentsForCourier(UUID courierId);

    // Exists active assignment for courier
    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END " +
            "FROM JpaAssignmentEntity a WHERE a.courierId = :courierId AND a.state != 'DELIVERED'")
    boolean existsActiveAssignmentForCourier(UUID courierId);

}
