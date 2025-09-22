package be.kdg.sa.deliveryservice.domain.payout;

import be.kdg.sa.deliveryservice.domain.Money;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentId;
import be.kdg.sa.deliveryservice.domain.assignment.CourierId;

import java.time.Instant;

public record Payout(
        AssignmentId assignmentId,
        CourierId courierId,
        Instant paidAt,
        Money amount
) { }
