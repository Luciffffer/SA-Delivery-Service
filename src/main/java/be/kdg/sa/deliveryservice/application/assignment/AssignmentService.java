package be.kdg.sa.deliveryservice.application.assignment;

import be.kdg.sa.deliveryservice.domain.DomainEventPublisher;
import be.kdg.sa.deliveryservice.domain.assignment.Assignment;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentId;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentRepository;
import be.kdg.sa.deliveryservice.domain.courier.CourierId;
import be.kdg.sa.deliveryservice.domain.exceptions.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AssignmentService {

    private final AssignmentRepository assignments;
    private final DomainEventPublisher domainEventPublisher;
    private final static Logger logger = LoggerFactory.getLogger(AssignmentService.class);

    public AssignmentService(
            AssignmentRepository assignments,
            DomainEventPublisher domainEventPublisher) {
        this.assignments = assignments;
        this.domainEventPublisher = domainEventPublisher;
    }

    // Get

    public List<Assignment> getAllOpenAssignments() {
        return assignments.findAllOpenAssignments();
    }

    public Assignment getActiveAssignmentForCourier(CourierId courierId) {
        return assignments.findActiveAssignmentForCourier(courierId)
                .orElseThrow(() -> new NotFoundException("No active assignment found for courier with id " + courierId.value()));
    }

    public Assignment getAssignment(AssignmentId assignmentId) {
        return assignments.findById(assignmentId)
                .orElseThrow(() -> new NotFoundException("Assignment with id " + assignmentId.value() + " not found"));
    }

    // Update

    public Assignment claim(AssignmentId id, CourierId courierId) {

        // Check if courier doesn't already have an active assignment
        if (assignments.existsActiveAssignmentForCourier(courierId)) {
            throw new IllegalStateException("Courier already has an active assignment");
        }

        var assignment = assignments.findById(id)
                .orElseThrow(() -> new NotFoundException("Assignment with id " + id + " not found"));

        assignment.claim(courierId);
        assignments.save(assignment);
        return assignment;
    }

    public Assignment cancel(CourierId courierId) {
        var assignment = getActiveAssignmentForCourier(courierId);
        assignment.cancel();
        assignments.save(assignment);
        return assignment;
    }

    public Assignment pickup(CourierId courierId) {
        var assignment = getActiveAssignmentForCourier(courierId);
        assignment.pickUpOrder();
        assignments.save(assignment);
        domainEventPublisher.publishEvents(assignment);
        return assignment;
    }

    public Assignment deliver(CourierId courierId) {
        var assignment = getActiveAssignmentForCourier(courierId);
        assignment.deliverOrder();
        assignments.save(assignment);
        domainEventPublisher.publishEvents(assignment);
        return assignment;
    }
}
