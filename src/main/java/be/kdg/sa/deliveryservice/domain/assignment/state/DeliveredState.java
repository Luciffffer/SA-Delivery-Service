package be.kdg.sa.deliveryservice.domain.assignment.state;

import be.kdg.sa.deliveryservice.domain.Address;
import be.kdg.sa.deliveryservice.domain.assignment.Assignment;
import be.kdg.sa.deliveryservice.domain.assignment.CourierId;

import java.time.Instant;

public class DeliveredState implements AssignmentState {
    @Override
    public String name() { return "DELIVERED"; }

    @Override
    public void cancel(Assignment ctx, Instant when) {
        throw new IllegalStateException("Cannot cancel after delivery");
    }

    @Override
    public void markPickedUp(Assignment ctx, Instant when) {
        // no-op
    }

    @Override
    public void markDelivered(Assignment ctx, Instant when) {
        // already delivered
    }

    @Override
    public void claim(Assignment ctx, Instant when, CourierId courierId) {
        throw new IllegalStateException("Cannot claim already assigned order");
    }
}
