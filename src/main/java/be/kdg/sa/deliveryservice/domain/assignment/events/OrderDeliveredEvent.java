package be.kdg.sa.deliveryservice.domain.assignment.events;

import be.kdg.sa.deliveryservice.domain.DomainEvent;

import java.util.UUID;

public class OrderDeliveredEvent extends DomainEvent {
    private final UUID orderId;

    public OrderDeliveredEvent(UUID orderId) {
        super();
        this.orderId = orderId;
    }

    public UUID getOrderId() {
        return orderId;
    }
}
