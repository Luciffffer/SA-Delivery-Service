package be.kdg.sa.deliveryservice.api.assignment;

import be.kdg.sa.deliveryservice.api.assignment.dto.OpenAssignmentDto;
import be.kdg.sa.deliveryservice.application.assignment.AssignmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
public class AssignmentRestController {

    private final AssignmentService assignments;

    public AssignmentRestController(final AssignmentService assignments) {
        this.assignments = assignments;
    }

    @GetMapping("/open")
    public ResponseEntity<List<OpenAssignmentDto>> getAllOpenAssignments() {
        return ResponseEntity.ok(
                assignments.getAllOpenAssignments().stream()
                        .map(OpenAssignmentDto::from)
                        .toList()
        );
    }

}
