package be.kdg.sa.deliveryservice.infrastructure.messaging.events;

import be.kdg.sa.deliveryservice.domain.DomainEvent;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public class OrderPreparingMessagingEvent extends DomainEvent {
    public static final String EVENT_TYPE = "OrderPreparing";
    private final UUID orderId;

    @JsonCreator
    public OrderPreparingMessagingEvent(
            @JsonProperty("orderId") String orderId)
    {
        super();
        this.orderId = UUID.fromString(orderId);
    }

    public UUID getOrderId() {
        return orderId;
    }
}
