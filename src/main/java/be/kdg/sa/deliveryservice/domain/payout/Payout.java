package be.kdg.sa.deliveryservice.domain.payout;

import be.kdg.sa.deliveryservice.domain.Money;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentId;
import be.kdg.sa.deliveryservice.domain.courier.CourierId;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.time.Instant;
import java.util.UUID;

// Payout represents a payment made to a courier for a completed assignment
// I modelled it as an aggregate root to allow for future extensions

@AggregateRoot
public record Payout(
        @Identity
        PayoutId id,
        AssignmentId assignmentId,
        CourierId courierId,
        Instant paidAt,
        Money amount
) {
    public Payout(
            AssignmentId assignmentId,
            CourierId courierId,
            Money amount
    ) {
        this(PayoutId.create(), assignmentId, courierId, Instant.now(), amount);
    }
}
