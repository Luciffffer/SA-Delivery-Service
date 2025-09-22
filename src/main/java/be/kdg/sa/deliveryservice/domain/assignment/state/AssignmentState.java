package be.kdg.sa.deliveryservice.domain.assignment.state;

import be.kdg.sa.deliveryservice.domain.assignment.Assignment;

import java.time.Instant;

// State Design Pattern 😄

public interface AssignmentState {
    String name();

    void cancel(Assignment ctx, Instant when);
    void markReadyForPickup(Assignment ctx, Instant when);
    void markPickedUp(Assignment ctx, Instant when);
    void markDelivered(Assignment ctx, Instant when);
}
