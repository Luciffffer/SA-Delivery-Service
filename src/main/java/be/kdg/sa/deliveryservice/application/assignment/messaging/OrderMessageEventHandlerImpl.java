package be.kdg.sa.deliveryservice.application.assignment.messaging;

import be.kdg.sa.deliveryservice.application.OrderServiceFacade;
import be.kdg.sa.deliveryservice.domain.Address;
import be.kdg.sa.deliveryservice.domain.assignment.Assignment;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentId;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentRepository;
import be.kdg.sa.deliveryservice.infrastructure.messaging.events.OrderAcceptedMessagingEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class OrderMessageEventHandlerImpl implements OrderMessageEventHandler {
    private final static Logger log = LoggerFactory.getLogger(OrderMessageEventHandlerImpl.class);
    private final AssignmentRepository assignments;
    private final OrderServiceFacade orders;

    public OrderMessageEventHandlerImpl(
            final AssignmentRepository assignments,
            final OrderServiceFacade orders
    ) {
        this.assignments = assignments;
        this.orders = orders;
    }

    @Override
    public void handleOrderPreparing(AssignmentId id) {
        var assignment = assignments.findById(id)
                .orElseThrow(() -> new IllegalStateException("Assignment with id " + id.value() + " not found"));

        assignment.markPreparing();
        assignments.save(assignment);
    }

    @Override
    public void handleOrderReadyForPickup(AssignmentId id) {
        var assignment = assignments.findById(id)
                .orElseThrow(() -> new IllegalStateException("Assignment with id " + id.value() + " not found"));

        assignment.markReadyForPickup();
        assignments.save(assignment);
    }

    @Override
    public void handleOrderAccepted(OrderAcceptedMessagingEvent event) {
        // Attempt to retrieve customer info from the Order Service
        // If this fails, the event will be requeued at the front of the queue
        // This will trigger retries until the Order Service is available again
        var customerInfo = orders.getCustomerInfoByAssignmentId(new AssignmentId(event.getOrderId()));

        // Create a new assignment
        // Start of the lifecycle of an assignment (order) in the Delivery Service
        var assignment = new Assignment(
                new AssignmentId(event.getOrderId()),
                event.getRestaurantName(),
                new Address(
                        event.getRestaurantStreet(),
                        event.getRestaurantNumber(),
                        event.getRestaurantPostalCode(),
                        event.getRestaurantCity(),
                        event.getRestaurantCountry()
                ),
                customerInfo.customerName(),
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
}
