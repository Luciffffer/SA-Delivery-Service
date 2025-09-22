package be.kdg.sa.deliveryservice.domain.assignment.state;

import be.kdg.sa.deliveryservice.domain.assignment.Assignment;

import java.time.Instant;

public class DeliveredState implements AssignmentState {
    @Override
    public String name() { return "DELIVERED"; }

    @Override
    public void cancel(Assignment ctx, Instant when) {
        throw new IllegalStateException("Cannot cancel after delivery");
    }

    @Override
    public void markReadyForPickup(Assignment ctx, Instant when) {
        // no-op
    }

    @Override
    public void markPickedUp(Assignment ctx, Instant when) {
        // no-op
    }

    @Override
    public void markDelivered(Assignment ctx, Instant when) {
        // already delivered
    }
}
