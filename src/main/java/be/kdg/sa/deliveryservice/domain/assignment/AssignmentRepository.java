package be.kdg.sa.deliveryservice.domain.assignment;

import be.kdg.sa.deliveryservice.domain.EntityRepository;

import java.util.List;

public interface AssignmentRepository extends EntityRepository<Assignment, AssignmentId> {

    List<Assignment> findAllOpenAssignments();

}
