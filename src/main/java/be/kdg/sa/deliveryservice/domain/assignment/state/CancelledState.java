package be.kdg.sa.deliveryservice.domain.assignment.state;

import be.kdg.sa.deliveryservice.domain.assignment.Assignment;

import java.time.Instant;

public class CancelledState implements AssignmentState {
    @Override
    public String name() { return "CANCELLED"; }

    @Override
    public void cancel(Assignment ctx, Instant when) {
        // already cancelled
    }

    @Override
    public void markReadyForPickup(Assignment ctx, Instant when) {
        throw new IllegalStateException("Cannot mark ready for pickup after cancellation");
    }

    @Override
    public void markPickedUp(Assignment ctx, Instant when) {
        throw new IllegalStateException("Cannot pick up after cancellation");
    }

    @Override
    public void markDelivered(Assignment ctx, Instant when) {
        throw new IllegalStateException("Cannot deliver after cancellation");
    }
}
