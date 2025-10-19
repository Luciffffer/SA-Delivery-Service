package be.kdg.sa.deliveryservice.application.assignment.messaging;

import be.kdg.sa.deliveryservice.domain.assignment.AssignmentId;
import be.kdg.sa.deliveryservice.infrastructure.messaging.events.OrderAcceptedMessagingEvent;

public interface OrderMessageEventHandler {
    void handleOrderPreparing(AssignmentId id);
    void handleOrderReadyForPickup(AssignmentId id);
    void handleOrderAccepted(OrderAcceptedMessagingEvent event);
}
