package be.kdg.sa.deliveryservice.infrastructure.persistence.assignment.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface JpaAssignmentRepository extends JpaRepository<JpaAssignmentEntity, UUID> {

    // Find all open assignments
    @Query("SELECT a FROM JpaAssignmentEntity a WHERE a.state = 'OPEN'")
    List<JpaAssignmentEntity> findAllOpenAssignments();

}
