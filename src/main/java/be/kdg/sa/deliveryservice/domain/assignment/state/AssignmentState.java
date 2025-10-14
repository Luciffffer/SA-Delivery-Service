package be.kdg.sa.deliveryservice.domain.assignment.state;

import be.kdg.sa.deliveryservice.domain.Address;
import be.kdg.sa.deliveryservice.domain.assignment.Assignment;
import be.kdg.sa.deliveryservice.domain.assignment.CourierId;

import java.time.Instant;

// State Design Pattern 😄

public interface AssignmentState {
    String name();

    void claim(Assignment ctx, CourierId courierId);
    void cancel(Assignment ctx);
    void pickUpOrder(Assignment ctx);
    void deliverOrder(Assignment ctx);
}
