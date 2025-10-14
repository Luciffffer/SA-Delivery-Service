package be.kdg.sa.deliveryservice.application.assignment;

import be.kdg.sa.deliveryservice.domain.assignment.Assignment;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AssignmentService {

    private final AssignmentRepository assignments;
    private final static Logger logger = LoggerFactory.getLogger(AssignmentService.class);

    public AssignmentService(AssignmentRepository assignments) {
        this.assignments = assignments;
    }

    // Get

    public List<Assignment> getAllOpenAssignments() {
        return assignments.findAllOpenAssignments();
    }

}
