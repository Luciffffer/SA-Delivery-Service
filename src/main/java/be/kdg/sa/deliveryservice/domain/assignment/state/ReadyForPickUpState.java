package be.kdg.sa.deliveryservice.domain.assignment.state;

import be.kdg.sa.deliveryservice.domain.assignment.Assignment;

import java.time.Instant;

public class ReadyForPickUpState implements AssignmentState {
    @Override
    public String name() { return "READY_FOR_PICKUP"; }

    @Override
    public void cancel(Assignment ctx, Instant when) {
        throw new IllegalStateException("Cannot cancel after ready");
    }

    @Override
    public void markReadyForPickup(Assignment ctx, Instant when) {
        // idempotent
    }

    @Override
    public void markPickedUp(Assignment ctx, Instant when) {
        ctx.setPickedUpAt(when);
        ctx.setState(new PickedUpState(), when);
    }

    @Override
    public void markDelivered(Assignment ctx, Instant when) {
        // soms direct deliveren zonder pickedUp
        ctx.setDeliveredAt(when);
        ctx.setState(new DeliveredState(), when);
    }
}
