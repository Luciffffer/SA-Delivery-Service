package be.kdg.sa.deliveryservice.domain.assignment.events;

import be.kdg.sa.deliveryservice.domain.DomainEvent;

import java.util.UUID;

public class OrderPickedUpEvent extends DomainEvent {
    private final UUID orderId;

    public OrderPickedUpEvent(UUID orderId) {
        super();
        this.orderId = orderId;
    }

    public UUID getOrderId() {
        return orderId;
    }
}
