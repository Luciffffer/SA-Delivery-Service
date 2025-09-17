package be.kdg.sa.deliveryservice.domain.payout;

import java.time.Instant;

public record Payout(
        long id,
        long assignmentId,
        long courierId,
        Instant createdAt,
        Money amount
) { }
