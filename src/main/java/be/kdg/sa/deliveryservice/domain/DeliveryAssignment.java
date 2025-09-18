package be.kdg.sa.deliveryservice.domain;

import be.kdg.sa.deliveryservice.domain.state.AssignmentState;
import be.kdg.sa.deliveryservice.domain.state.ClaimedState;
import lombok.Getter;

import java.time.Instant;

@Getter
public class DeliveryAssignment {

    private long id;

    private final long courierId;
    private final long orderId;

    private final Address pickupAddress;
    private final Address deliveryAddress;

    private AssignmentState state;
    private final Instant claimedAt;
    private Instant readyForPickUpAt;
    private Instant pickedUpAt;
    private Instant deliveredAt;

    public static DeliveryAssignment claim(
            long orderId,
            long courierId,
            Address pickup,
            Address dropOff,
            Instant claimedAt
    ) {
        return new DeliveryAssignment(orderId, courierId, pickup, dropOff, claimedAt);
    }

    private DeliveryAssignment(
            long orderId,
            long courierId,
            Address pickup,
            Address dropOff,
            Instant claimedAt
    ) {
        this.orderId = orderId;
        this.courierId = courierId;
        this.pickupAddress = pickup;
        this.deliveryAddress = dropOff;
        this.claimedAt = claimedAt;
        this.state = new ClaimedState();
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
}
