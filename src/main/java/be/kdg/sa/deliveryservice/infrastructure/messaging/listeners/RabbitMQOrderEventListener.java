package be.kdg.sa.deliveryservice.infrastructure.messaging.listeners;

import be.kdg.sa.deliveryservice.application.assignment.messaging.OrderMessageEventHandler;
import be.kdg.sa.deliveryservice.domain.DomainEvent;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentId;
import be.kdg.sa.deliveryservice.infrastructure.messaging.RabbitMQTopology;
import be.kdg.sa.deliveryservice.infrastructure.messaging.events.OrderAcceptedMessagingEvent;
import be.kdg.sa.deliveryservice.infrastructure.messaging.events.OrderPreparingMessagingEvent;
import be.kdg.sa.deliveryservice.infrastructure.messaging.events.OrderReadyForPickupMessagingEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQOrderEventListener {
    private final static Logger log = LoggerFactory.getLogger(RabbitMQOrderEventListener.class);
    private final OrderMessageEventHandler orderEventHandler;

    public RabbitMQOrderEventListener(OrderMessageEventHandler orderEventHandler) {
        this.orderEventHandler = orderEventHandler;
    }

    @RabbitListener(queues = RabbitMQTopology.DELIVERY_RESTAURANT_QUEUE)
    void onOrderEvent(DomainEvent message) {
        log.info("Received order event: {}", message);

        switch (message) {
            case OrderReadyForPickupMessagingEvent event ->
                    this.orderEventHandler.handleOrderReadyForPickup(new AssignmentId(event.getOrderId()));
            case OrderPreparingMessagingEvent event ->
                    this.orderEventHandler.handleOrderPreparing(new AssignmentId(event.getOrderId()));
            case OrderAcceptedMessagingEvent event ->
                    this.orderEventHandler.handleOrderAccepted(event);
            default -> {
                log.warn("Received unknown order event type: {}", message.getClass().getName());
                throw new IllegalArgumentException("Received unknown order event type: " + message.getClass().getName());
            }
        }
    }

}
