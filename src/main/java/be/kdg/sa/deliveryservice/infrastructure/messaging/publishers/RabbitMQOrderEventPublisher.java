package be.kdg.sa.deliveryservice.infrastructure.messaging.publishers;

import be.kdg.sa.deliveryservice.domain.assignment.events.OrderDeliveredEvent;
import be.kdg.sa.deliveryservice.domain.assignment.events.OrderPickedUpEvent;
import be.kdg.sa.deliveryservice.infrastructure.messaging.RabbitMQTopology;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQOrderEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private static final Logger logger = LoggerFactory.getLogger(RabbitMQOrderEventPublisher.class);

    public RabbitMQOrderEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @EventListener
    void handleOrderPickedUpEvent(OrderPickedUpEvent event) {
        logger.info("Publishing OrderPickedUpEvent for order with id " + event.getOrderId());
        rabbitTemplate.convertAndSend(
                RabbitMQTopology.DELIVERY_EXCHANGE_NAME,
                "order.picked-up",
                event
        );
    }

    @EventListener
    void handleOrderDeliveredEvent(OrderDeliveredEvent event) {
        logger.info("Publishing OrderDeliveredEvent for order with id " + event.getOrderId());
        rabbitTemplate.convertAndSend(
                RabbitMQTopology.DELIVERY_EXCHANGE_NAME,
                "order.delivered",
                event
        );
    }

}
