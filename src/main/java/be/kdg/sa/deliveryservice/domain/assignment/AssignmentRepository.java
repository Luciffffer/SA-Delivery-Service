package be.kdg.sa.deliveryservice.domain.assignment;

import be.kdg.sa.deliveryservice.domain.EntityRepository;
import be.kdg.sa.deliveryservice.domain.courier.CourierId;

import java.util.List;
import java.util.Optional;

public interface AssignmentRepository extends EntityRepository<Assignment, AssignmentId> {

    Optional<Assignment> findActiveAssignmentForCourier(CourierId courierId);
    List<Assignment> findAllOpenAssignments();
    boolean existsActiveAssignmentForCourier(CourierId courierId);

}
