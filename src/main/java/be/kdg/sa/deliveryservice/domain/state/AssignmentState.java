package be.kdg.sa.deliveryservice.domain.state;

import be.kdg.sa.deliveryservice.domain.DeliveryAssignment;

import java.time.Instant;

// State Design Pattern 😄

public interface AssignmentState {
    String name();

    void cancel(DeliveryAssignment ctx, Instant when);
    void markReadyForPickup(DeliveryAssignment ctx, Instant when);
    void markPickedUp(DeliveryAssignment ctx, Instant when);
    void markDelivered(DeliveryAssignment ctx, Instant when);
}
