package be.kdg.sa.deliveryservice.domain.state;

import be.kdg.sa.deliveryservice.domain.DeliveryAssignment;

import java.time.Instant;

public class CancelledState implements AssignmentState {
    @Override
    public String name() { return "CANCELLED"; }

    @Override
    public void cancel(DeliveryAssignment ctx, Instant when) {
        // already cancelled
    }

    @Override
    public void markReadyForPickup(DeliveryAssignment ctx, Instant when) {
        throw new IllegalStateException("Cannot mark ready for pickup after cancellation");
    }

    @Override
    public void markPickedUp(DeliveryAssignment ctx, Instant when) {
        throw new IllegalStateException("Cannot pick up after cancellation");
    }

    @Override
    public void markDelivered(DeliveryAssignment ctx, Instant when) {
        throw new IllegalStateException("Cannot deliver after cancellation");
    }
}
