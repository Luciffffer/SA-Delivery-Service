package be.kdg.sa.deliveryservice.application.payout;

import be.kdg.sa.deliveryservice.application.assignment.AssignmentService;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentId;
import be.kdg.sa.deliveryservice.domain.assignment.events.OrderDeliveredEvent;
import be.kdg.sa.deliveryservice.domain.exceptions.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class AssignmentEventHandler {
    private final AssignmentService assignments;
    private final PayoutService payouts;
    private final static Logger logger = LoggerFactory.getLogger(AssignmentEventHandler.class);

    public AssignmentEventHandler(AssignmentService assignments,
                                  PayoutService payouts) {
        this.assignments = assignments;
        this.payouts = payouts;
    }

    @EventListener
    public void handleOrderDelivered(OrderDeliveredEvent event) {
        logger.debug("OrderDeliveredEvent received. Creating payout for assignment with id: {}", event.getOrderId());
        try {
            var assignment = assignments.getAssignment(new AssignmentId(event.getOrderId()));
            payouts.pay(assignment);
        } catch (NotFoundException e) {
            // if the assignment is not found, we do nothing
            logger.warn("Assignment not found for id: {}", event.getOrderId());
        }
        logger.info("Payout created for assignment with id: {}", event.getOrderId());
    }
}
