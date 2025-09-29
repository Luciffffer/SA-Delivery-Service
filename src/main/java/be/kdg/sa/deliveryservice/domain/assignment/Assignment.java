package be.kdg.sa.deliveryservice.domain.assignment;

import be.kdg.sa.deliveryservice.domain.Address;
import be.kdg.sa.deliveryservice.domain.order.OrderId;
import be.kdg.sa.deliveryservice.domain.assignment.state.AssignmentState;
import be.kdg.sa.deliveryservice.domain.assignment.state.ClaimedState;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.time.Instant;

@Getter
@AggregateRoot
public class Assignment {

    private AssignmentId id;

    private final Courier courier;
    private final OrderId orderId;

    private final Address pickupAddress;
    private final Address deliveryAddress;

    private AssignmentState state;
    private final Instant claimedAt;
    private Instant readyForPickUpAt;
    private Instant pickedUpAt;
    private Instant deliveredAt;

    private Assignment(
            OrderId orderId,
            Courier courier,
            Address pickup,
            Address dropOff,
            Instant claimedAt
    ) {
        this.orderId = orderId;
        this.courier = courier;
        this.pickupAddress = pickup;
        this.deliveryAddress = dropOff;
        this.claimedAt = claimedAt;
        this.state = new ClaimedState();
    }

    public static Assignment claim(
            OrderId orderId,
            Courier courier,
            Address pickup,
            Address dropOff
    ) {
        return new Assignment(orderId, courier, pickup, dropOff, Instant.now());
    }

    // Setters for State pattern
    public void setState(AssignmentState newState, Instant when) { this.state = newState; }
    public void setReadyForPickUpAt(Instant when) { this.readyForPickUpAt = when; }
    public void setPickedUpAt(Instant when) { this.pickedUpAt = when; }
    public void setDeliveredAt(Instant when) { this.deliveredAt = when; }

    // transition methods delegate to state
    public void cancel(Instant when) { state.cancel(this, when); }
    public void markReadyForPickup(Instant when) { state.markReadyForPickup(this, when); }
    public void markPickedUp(Instant when) { state.markPickedUp(this, when); }
    public void markDelivered(Instant when) { state.markDelivered(this, when); }

    // Getters

    public CourierId getCourierId() {
        return courier.getId();
    }
}
