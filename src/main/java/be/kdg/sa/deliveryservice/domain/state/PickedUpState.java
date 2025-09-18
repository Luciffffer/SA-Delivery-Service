package be.kdg.sa.deliveryservice.domain.state;

import be.kdg.sa.deliveryservice.domain.DeliveryAssignment;

import java.time.Instant;

public class PickedUpState implements AssignmentState {
    @Override
    public String name() { return "PICKED_UP"; }

    @Override
    public void cancel(DeliveryAssignment ctx, Instant when) {
        throw new IllegalStateException("Cannot cancel after pickup");
    }

    @Override
    public void markReadyForPickup(DeliveryAssignment ctx, Instant when) {
        // no-op
    }

    @Override
    public void markPickedUp(DeliveryAssignment ctx, Instant when) {
        // already picked up
    }

    @Override
    public void markDelivered(DeliveryAssignment ctx, Instant when) {
        ctx.setDeliveredAt(when);
        ctx.setState(new DeliveredState(), when);
    }
}
