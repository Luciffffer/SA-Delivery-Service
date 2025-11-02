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
    private final static Logger log = LoggerFactory.getLogger(AssignmentService.class);

    public AssignmentService(
            AssignmentRepository assignments,
            DomainEventPublisher domainEventPublisher) {
        this.assignments = assignments;
        this.domainEventPublisher = domainEventPublisher;
    }

    // Get

    public List<Assignment> getAllOpenAssignments() {
        log.debug("Fetching all open assignments");
        var openAssignments = assignments.findAllOpenAssignments();
        log.info("Fetched {} open assignments", openAssignments.size());
        return openAssignments;
    }

    public Assignment getActiveAssignmentForCourier(CourierId courierId) {
        log.debug("Fetching active assignment for courier {}", courierId);
        var assignment = assignments.findActiveAssignmentForCourier(courierId)
                .orElseThrow(() -> {
                    log.warn("No active assignment found for courier {}", courierId);
                    return new NotFoundException("No active assignment found for courier with id " + courierId.value());
                });
        log.info("Fetched active assignment for courier {}", courierId);
        return assignment;
    }

    public Assignment getAssignment(AssignmentId assignmentId) {
        log.debug("Fetching assignment {}", assignmentId);
        var assignment = findById(assignmentId);
        log.info("Fetched assignment {}", assignment);
        return assignment;
    }

    // Update

    public Assignment claim(AssignmentId id, CourierId courierId) {
        log.debug("Courier {} is claiming assignment {}", courierId, id);
        // Check if courier doesn't already have an active assignment
        if (assignments.existsActiveAssignmentForCourier(courierId)) {
            log.warn("Courier {} already has an active assignment", courierId);
            throw new IllegalStateException("Courier already has an active assignment");
        }

        var assignment = findById(id);

        assignment.claim(courierId);
        assignments.save(assignment);
        log.info("Courier {} claimed assignment {}", courierId, id);
        return assignment;
    }

    private Assignment findById(AssignmentId id) {
        return assignments.findById(id)
                .orElseThrow(() -> {
                    log.warn("Assignment with id {} not found", id);
                    return new NotFoundException("Assignment with id " + id + " not found");
                });
    }

    public Assignment cancel(CourierId courierId) {
        log.debug("Canceling assignment for courier {}", courierId);
        var assignment = getActiveAssignmentForCourier(courierId);
        assignment.cancel();
        assignments.save(assignment);
        log.info("Assignment {} cancelled", assignment.getId());
        return assignment;
    }

    public Assignment pickup(CourierId courierId) {
        log.debug("Picking up assignment for courier {}", courierId);
        var assignment = getActiveAssignmentForCourier(courierId);
        assignment.pickUpOrder();
        assignments.save(assignment);
        domainEventPublisher.publishEvents(assignment);
        log.info("Assignment {} picked up", assignment.getId());
        return assignment;
    }

    public Assignment deliver(CourierId courierId) {
        log.debug("Delivering assignment for courier {}", courierId);
        var assignment = getActiveAssignmentForCourier(courierId);
        assignment.deliverOrder();
        assignments.save(assignment);
        domainEventPublisher.publishEvents(assignment);
        log.info("Assignment {} delivered", assignment.getId());
        return assignment;
    }
}
