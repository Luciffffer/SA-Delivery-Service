package be.kdg.sa.deliveryservice.domain.assignment;

import be.kdg.sa.deliveryservice.domain.Address;
import be.kdg.sa.deliveryservice.domain.assignment.events.OrderDeliveredEvent;
import be.kdg.sa.deliveryservice.domain.assignment.events.OrderPickedUpEvent;
import be.kdg.sa.deliveryservice.domain.assignment.state.AssignmentState;
import be.kdg.sa.deliveryservice.domain.assignment.state.OpenState;
import be.kdg.sa.deliveryservice.domain.courier.CourierId;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.time.Instant;

// Assignment is this service's equivalent of an Order

@AggregateRoot
public class Assignment extends be.kdg.sa.deliveryservice.domain.AggregateRoot {

    @Identity
    private final AssignmentId orderId;

    private final String restaurantName;
    private final Address pickupAddress;
    private final String customerName;
    private final Address dropOffAddress;

    private CourierId courierId;

    private AssignmentState state;
    private Instant claimedAt;
    private Instant preparingAt;
    private Instant readyForPickUpAt;
    private Instant pickedUpAt;
    private Instant deliveredAt;

    public Assignment(
            AssignmentId orderId,
            String restaurantName,
            Address pickup,
            String customerName,
            Address dropOff
    ) {
        this.orderId = orderId;
        this.restaurantName = restaurantName;
        this.pickupAddress = pickup;
        this.customerName = customerName;
        this.dropOffAddress = dropOff;
        this.state = new OpenState();
    }

    public Assignment(
            AssignmentId id,
            String restaurantName,
            Address pickup,
            String customerName,
            Address dropOff,
            CourierId courierId,
            AssignmentState state,
            Instant claimedAt,
            Instant preparingAt,
            Instant readyForPickUpAt,
            Instant pickedUpAt,
            Instant deliveredAt
    ) {
        this.orderId = id;
        this.restaurantName = restaurantName;
        this.pickupAddress = pickup;
        this.customerName = customerName;
        this.dropOffAddress = dropOff;
        this.courierId = courierId;
        this.state = state;
        this.claimedAt = claimedAt;
        this.preparingAt = preparingAt;
        this.readyForPickUpAt = readyForPickUpAt;
        this.pickedUpAt = pickedUpAt;
        this.deliveredAt = deliveredAt;
    }

    // Setters for State pattern
    public void setState(AssignmentState newState) { this.state = newState; }
    public void setPickedUpAt(Instant when) { this.pickedUpAt = when; }
    public void setDeliveredAt(Instant when) { this.deliveredAt = when; }
    public void setCourierId(CourierId courierId) { this.courierId = courierId; }
    public void setClaimedAt(Instant when) { this.claimedAt = when; }

    // transition methods delegate to state
    public void cancel() { state.cancel(this); }
    public void pickUpOrder() {
        state.pickUpOrder(this);
        addDomainEvent(new OrderPickedUpEvent(this.orderId.value()));
    }
    public void deliverOrder() {
        state.deliverOrder(this);
        addDomainEvent(new OrderDeliveredEvent(this.orderId.value()));
    }
    public void claim(CourierId courierId) { state.claim(this, courierId); }

    // General updaters

    // Not part of state pattern as these can be set in multiple states
    // (e.g., an unclaimed order can be marked ready for pickup)
    public void markReadyForPickup() {
        if (this.preparingAt == null) {
            this.preparingAt = Instant.now();
        }
        this.readyForPickUpAt = Instant.now();
    }

    public void markPreparing() {
        this.preparingAt = Instant.now();
    }

    // Getters

    public AssignmentId getId() {
        return orderId;
    }

    public CourierId getCourierId() {
        return courierId;
    }

    public Instant getClaimedAt() { return claimedAt; }

    public Instant getPreparingAt() { return preparingAt; }

    public Instant getReadyForPickUpAt() { return readyForPickUpAt; }

    public Instant getPickedUpAt() { return pickedUpAt; }

    public Instant getDeliveredAt() { return deliveredAt; }

    public String getRestaurantName() {
        return restaurantName;
    }

    public Address getPickupAddress() {
        return pickupAddress;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Address getDropOffAddress() {
        return dropOffAddress;
    }

    public String getState() {
        return state.name();
    }
}
