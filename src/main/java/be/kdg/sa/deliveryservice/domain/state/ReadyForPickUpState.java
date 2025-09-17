package be.kdg.sa.deliveryservice.domain.state;

import be.kdg.sa.deliveryservice.domain.DeliveryAssignment;

import java.time.Instant;

public class ReadyForPickUpState implements AssignmentState {
    @Override
    public String name() { return "READY_FOR_PICKUP"; }

    @Override
    public void cancel(DeliveryAssignment ctx, Instant when) {
        throw new IllegalStateException("Cannot cancel after ready");
    }

    @Override
    public void markReadyForPickup(DeliveryAssignment ctx, Instant when) {
        // idempotent
    }

    @Override
    public void markPickedUp(DeliveryAssignment ctx, Instant when) {
        ctx.setPickedUpAt(when);
        ctx.setState(new PickedUpState(), when);
    }

    @Override
    public void markDelivered(DeliveryAssignment ctx, Instant when) {
        // soms direct deliveren zonder pickedUp
        ctx.setDeliveredAt(when);
        ctx.setState(new DeliveredState(), when);
    }
}
