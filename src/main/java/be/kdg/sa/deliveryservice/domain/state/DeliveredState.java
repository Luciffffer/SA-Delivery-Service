package be.kdg.sa.deliveryservice.domain.state;

import be.kdg.sa.deliveryservice.domain.DeliveryAssignment;

import java.time.Instant;

public class DeliveredState implements AssignmentState {
    @Override
    public String name() { return "DELIVERED"; }

    @Override
    public void cancel(DeliveryAssignment ctx, Instant when) {
        throw new IllegalStateException("Cannot cancel after delivery");
    }

    @Override
    public void markReadyForPickup(DeliveryAssignment ctx, Instant when) {
        // no-op
    }

    @Override
    public void markPickedUp(DeliveryAssignment ctx, Instant when) {
        // no-op
    }

    @Override
    public void markDelivered(DeliveryAssignment ctx, Instant when) {
        // already delivered
    }
}
