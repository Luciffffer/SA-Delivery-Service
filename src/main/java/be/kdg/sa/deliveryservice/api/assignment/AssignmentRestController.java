package be.kdg.sa.deliveryservice.api.assignment;

import be.kdg.sa.deliveryservice.api.assignment.dto.ClaimedAssignmentDto;
import be.kdg.sa.deliveryservice.api.assignment.dto.OpenAssignmentDto;
import be.kdg.sa.deliveryservice.application.assignment.AssignmentService;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentId;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/assignments")
public class AssignmentRestController {

    private final AssignmentService assignments;

    public AssignmentRestController(final AssignmentService assignments) {
        this.assignments = assignments;
    }

    @GetMapping("/open")
    @PreAuthorize("hasRole('driver')")
    public ResponseEntity<List<OpenAssignmentDto>> getAllOpenAssignments() {
        return ResponseEntity.ok(
                assignments.getAllOpenAssignments().stream()
                        .map(OpenAssignmentDto::from)
                        .toList()
        );
    }

    @PostMapping("{id}/claim")
    @PreAuthorize("hasRole('driver')")
    public ResponseEntity<ClaimedAssignmentDto> claimAssignment(
            @PathVariable("id") final UUID id
    ) {
        return ResponseEntity.ok(
                ClaimedAssignmentDto.from(
                        assignments.claim(new AssignmentId(id))
                )
        );
    }

    @PreAuthorize("hasRole('driver')")
    @PostMapping("active/cancel")
    public ResponseEntity<Void> cancelAssignment() {
        assignments.cancel();
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('driver')")
    @GetMapping("active")
    public ResponseEntity<ClaimedAssignmentDto> getActiveAssignment() {
        return ResponseEntity.ok(
                ClaimedAssignmentDto.from(
                        assignments.getActiveAssignment()
                )
        );
    }

    @PreAuthorize("hasRole('driver')")
    @PostMapping("/active/pickup")
    public ResponseEntity<ClaimedAssignmentDto> pickupOrder() {
        return ResponseEntity.ok(
                ClaimedAssignmentDto.from(
                        assignments.pickup()
                )
        );
    }

    @PreAuthorize("hasRole('driver')")
    @PostMapping("/active/deliver")
    public ResponseEntity<ClaimedAssignmentDto> deliverOrder() {
        return ResponseEntity.ok(
                ClaimedAssignmentDto.from(
                        assignments.deliver()
                )
        );
    }

}
