package be.kdg.sa.deliveryservice.application.assignment.listeners;

import be.kdg.sa.deliveryservice.application.OrderServiceFacade;
import be.kdg.sa.deliveryservice.application.assignment.AssignmentService;
import be.kdg.sa.deliveryservice.application.assignment.listeners.contracts.OrderAcceptedApplicationEvent;
import be.kdg.sa.deliveryservice.application.assignment.listeners.contracts.OrderPreparingEvent;
import be.kdg.sa.deliveryservice.application.assignment.listeners.contracts.OrderReadyForPickupEvent;
import be.kdg.sa.deliveryservice.domain.Address;
import be.kdg.sa.deliveryservice.domain.assignment.Assignment;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentId;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentRepository;
import be.kdg.sa.deliveryservice.infrastructure.client.OrderServiceClient;
import be.kdg.sa.deliveryservice.infrastructure.messaging.RabbitMQTopology;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventListener {

    private final AssignmentRepository assignments;
    private final OrderServiceFacade orders;

    private static final Logger log = LoggerFactory.getLogger(OrderEventListener.class);

    public OrderEventListener(
            final AssignmentRepository assignments,
            final OrderServiceFacade orders
    ) {
        this.assignments = assignments;
        this.orders = orders;
    }

    @RabbitListener(queues = RabbitMQTopology.DELIVERY_RESTAURANT_ORDER_ACCEPTED_QUEUE)
    void onOrderAccepted(OrderAcceptedApplicationEvent orderAcceptedEvent) {
        log.info("Order Accepted Event received in Delivery Service: {}", orderAcceptedEvent);

        // Attempt to retrieve customer info from the Order Service
        // If this fails, the event will be requeued at the front of the queue
        // This will trigger retries until the Order Service is available again
        var customerInfo = orders.getCustomerInfoByAssignmentId(new AssignmentId(orderAcceptedEvent.orderId()));

        // Create a new assignment
        var assignment = new Assignment(
                new AssignmentId(orderAcceptedEvent.orderId()),
                orderAcceptedEvent.restaurantName(),
                new Address(
                        orderAcceptedEvent.restaurantStreet(),
                        orderAcceptedEvent.restaurantNumber(),
                        orderAcceptedEvent.restaurantPostalCode(),
                        orderAcceptedEvent.restaurantCity(),
                        orderAcceptedEvent.restaurantCountry()
                ),
                customerInfo.fullName(),
                new Address(
                        customerInfo.address().street(),
                        customerInfo.address().number(),
                        customerInfo.address().postalCode(),
                        customerInfo.address().city(),
                        customerInfo.address().country()
                )
        );

        // Save the assignment
        assignments.save(assignment);
    }

    @RabbitListener(queues = RabbitMQTopology.DELIVERY_RESTAURANT_ORDER_PREPARING_QUEUE)
    void onOrderPreparing(OrderPreparingEvent orderPreparingEvent) {
        log.info("Order Preparing Event received in Delivery Service: {}", orderPreparingEvent);

        var assignment = assignments.findById(new AssignmentId(orderPreparingEvent.orderId()))
                .orElseThrow(() -> new IllegalStateException("Assignment with id " + orderPreparingEvent.orderId() + " not found"));

        assignment.markPreparing();
        assignments.save(assignment);
    }

    @RabbitListener(queues = RabbitMQTopology.DELIVERY_RESTAURANT_ORDER_READY_FOR_PICKUP_QUEUE)
    void onOrderReadyForPickup(OrderReadyForPickupEvent orderReadyForPickupEvent) {
        log.info("Order Ready For Pickup Event received in Delivery Service: {}", orderReadyForPickupEvent);

        var assignment = assignments.findById(new AssignmentId(orderReadyForPickupEvent.orderId()))
                .orElseThrow(() -> new IllegalStateException("Assignment with id " + orderReadyForPickupEvent.orderId() + " not found"));

        assignment.markReadyForPickup();
        assignments.save(assignment);
    }

}
