package be.kdg.sa.deliveryservice.api.assignment;

import be.kdg.sa.deliveryservice.api.assignment.dto.ClaimedAssignmentDto;
import be.kdg.sa.deliveryservice.api.assignment.dto.OpenAssignmentDto;
import be.kdg.sa.deliveryservice.api.security.AuthenticatedUserProvider;
import be.kdg.sa.deliveryservice.application.assignment.AssignmentService;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentId;
import be.kdg.sa.deliveryservice.domain.courier.CourierId;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/assignments")
public class AssignmentRestController {

    private final AssignmentService assignments;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public AssignmentRestController(final AssignmentService assignments, AuthenticatedUserProvider authenticatedUserProvider) {
        this.assignments = assignments;
        this.authenticatedUserProvider = authenticatedUserProvider;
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
                        assignments.claim(new AssignmentId(id), new CourierId(authenticatedUserProvider.getUserId()))
                )
        );
    }

    @PostMapping("active/cancel")
    @PreAuthorize("hasRole('driver')")
    public ResponseEntity<Void> cancelAssignment() {
        assignments.cancel(new CourierId(authenticatedUserProvider.getUserId()));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("active")
    @PreAuthorize("hasRole('driver')")
    public ResponseEntity<ClaimedAssignmentDto> getActiveAssignment() {
        return ResponseEntity.ok(
                ClaimedAssignmentDto.from(
                        assignments.getActiveAssignmentForCourier(new CourierId(authenticatedUserProvider.getUserId()))
                )
        );
    }

    @PostMapping("/active/pickup")
    @PreAuthorize("hasRole('driver')")
    public ResponseEntity<ClaimedAssignmentDto> pickupOrder() {
        return ResponseEntity.ok(
                ClaimedAssignmentDto.from(assignments.pickup(new CourierId(authenticatedUserProvider.getUserId())))
        );
    }

    @PostMapping("/active/deliver")
    @PreAuthorize("hasRole('driver')")
    public ResponseEntity<ClaimedAssignmentDto> deliverOrder() {
        return ResponseEntity.ok(
                ClaimedAssignmentDto.from(assignments.deliver(new CourierId(authenticatedUserProvider.getUserId())))
        );
    }
}