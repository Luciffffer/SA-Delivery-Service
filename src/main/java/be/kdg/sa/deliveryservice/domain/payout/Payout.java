package be.kdg.sa.deliveryservice.domain.payout;

import be.kdg.sa.deliveryservice.domain.Money;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentId;
import be.kdg.sa.deliveryservice.domain.assignment.CourierId;

import java.time.Instant;

// Although not an aggregate root, Payout has been placed in a separate package to keep the assignment context bound to
// logistics only. This also allows for easier extension of the payout context in the future.

public record Payout(
        AssignmentId assignmentId,
        CourierId courierId,
        Instant paidAt,
        Money amount
) { }
