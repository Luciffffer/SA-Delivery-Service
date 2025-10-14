package be.kdg.sa.deliveryservice.domain.assignment.state;

import be.kdg.sa.deliveryservice.domain.Address;
import be.kdg.sa.deliveryservice.domain.assignment.Assignment;
import be.kdg.sa.deliveryservice.domain.assignment.CourierId;

import java.time.Instant;

public class ClaimedState implements AssignmentState {
    @Override
    public String name() { return "CLAIMED"; }

    @Override
    public void cancel(Assignment ctx) {
        ctx.setCourierId(null);
        ctx.setClaimedAt(null);
        ctx.setState(new OpenState());
    }

    @Override
    public void markPickedUp(Assignment ctx, Instant when) {
        if (ctx.getReadyForPickUpAt().isBefore(when)) {
            ctx.setPickedUpAt(when);
            ctx.setState(new PickedUpState());
        } else {
            throw new IllegalStateException("Cannot pick up before ready");
        }
    }

    @Override
    public void markDelivered(Assignment ctx, Instant when) {
        throw new IllegalStateException("Cannot deliver before pick up");
    }

    @Override
    public void claim(Assignment ctx, CourierId courierId) {
        throw new IllegalStateException("Cannot claim already assigned order");
    }
}
