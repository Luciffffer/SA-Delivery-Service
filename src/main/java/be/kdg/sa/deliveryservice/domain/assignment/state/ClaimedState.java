package be.kdg.sa.deliveryservice.domain.assignment.state;

import be.kdg.sa.deliveryservice.domain.assignment.Assignment;

import java.time.Instant;

public class ClaimedState implements AssignmentState {
    @Override
    public String name() { return "CLAIMED"; }

    @Override
    public void cancel(Assignment ctx, Instant when) {
        ctx.setState(new CancelledState(), when);
    }

    @Override
    public void markReadyForPickup(Assignment ctx, Instant when) {
        ctx.setReadyForPickUpAt(when);
        ctx.setState(new ReadyForPickUpState(), when);
    }

    @Override
    public void markPickedUp(Assignment ctx, Instant when) {
        throw new IllegalStateException("Cannot pick up before ready");
    }

    @Override
    public void markDelivered(Assignment ctx, Instant when) {
        throw new IllegalStateException("Cannot deliver before ready");
    }
}
