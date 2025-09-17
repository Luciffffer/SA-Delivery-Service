package be.kdg.sa.deliveryservice.domain.state;

import be.kdg.sa.deliveryservice.domain.DeliveryAssignment;

import java.time.Instant;

public class ClaimedState implements AssignmentState {
    @Override
    public String name() { return "CLAIMED"; }

    @Override
    public void cancel(DeliveryAssignment ctx, Instant when) {
        ctx.setState(new CancelledState(), when);
    }

    @Override
    public void markReadyForPickup(DeliveryAssignment ctx, Instant when) {
        ctx.setReadyForPickUpAt(when);
        ctx.setState(new ReadyForPickUpState(), when);
    }

    @Override
    public void markPickedUp(DeliveryAssignment ctx, Instant when) {
        throw new IllegalStateException("Cannot pick up before ready");
    }

    @Override
    public void markDelivered(DeliveryAssignment ctx, Instant when) {
        throw new IllegalStateException("Cannot deliver before ready");
    }
}
