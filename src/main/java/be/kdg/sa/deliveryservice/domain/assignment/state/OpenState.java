package be.kdg.sa.deliveryservice.domain.assignment.state;

import be.kdg.sa.deliveryservice.domain.Address;
import be.kdg.sa.deliveryservice.domain.assignment.Assignment;
import be.kdg.sa.deliveryservice.domain.assignment.CourierId;

import java.time.Instant;

public class OpenState implements AssignmentState {

    @Override
    public String name() { return "OPEN"; }

    @Override
    public void cancel(Assignment ctx) {
        throw new IllegalStateException("Cannot cancel an open assignment");
    }

    @Override
    public void markPickedUp(Assignment ctx, Instant when) {
        throw new IllegalStateException("Cannot pick up an open assignment");
    }

    @Override
    public void markDelivered(Assignment ctx, Instant when) {
        throw new IllegalStateException("Cannot deliver an open assignment");
    }

    @Override
    public void claim(Assignment ctx, CourierId courierId) {
        ctx.setCourierId(courierId);
        ctx.setClaimedAt(Instant.now());
        ctx.setState(new ClaimedState());
    }

}
