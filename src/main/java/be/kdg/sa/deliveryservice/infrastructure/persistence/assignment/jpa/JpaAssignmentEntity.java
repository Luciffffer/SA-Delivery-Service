package be.kdg.sa.deliveryservice.infrastructure.persistence.assignment.jpa;

import be.kdg.sa.deliveryservice.domain.assignment.Assignment;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentId;
import be.kdg.sa.deliveryservice.domain.assignment.CourierId;
import be.kdg.sa.deliveryservice.domain.assignment.state.AssignmentStateFactory;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "assignments")
public class JpaAssignmentEntity {

    @Id
    private UUID id;

    @Column(name = "restaurant_name", nullable = false)
    private String restaurantName;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "street", column = @Column(name = "pickup_street")),
            @AttributeOverride(name = "number", column = @Column(name = "pickup_number")),
            @AttributeOverride(name = "city", column = @Column(name = "pickup_city")),
            @AttributeOverride(name = "postalCode", column = @Column(name = "pickup_postal_code")),
            @AttributeOverride(name = "country", column = @Column(name = "pickup_country"))
    })
    private JpaAddressEmbeddable pickupAddress;

    @Column(name = "customer_name")
    private String customerName;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "street", column = @Column(name = "delivery_street")),
            @AttributeOverride(name = "number", column = @Column(name = "delivery_number")),
            @AttributeOverride(name = "city", column = @Column(name = "delivery_city")),
            @AttributeOverride(name = "postalCode", column = @Column(name = "delivery_postal_code")),
            @AttributeOverride(name = "country", column = @Column(name = "delivery_country"))
    })
    private JpaAddressEmbeddable deliveryAddress;

    @Column(name = "courier_id")
    private UUID courierId;

    @Column(name = "state", nullable = false)
    private String state;

    @Column(name = "claimed_at")
    private Instant claimedAt;

    @Column(name = "preparing_at")
    private Instant preparingAt;

    @Column(name = "ready_for_pickup_at")
    private Instant readyForPickupAt;

    @Column(name = "picked_up_at")
    private Instant pickedUpAt;

    @Column(name = "delivered_at")
    private Instant deliveredAt;

    protected JpaAssignmentEntity() { } // for JPA


    public JpaAssignmentEntity(
            UUID id,
            String restaurantName,
            JpaAddressEmbeddable pickupAddress,
            String customerName,
            JpaAddressEmbeddable deliveryAddress,
            UUID courierId,
            String state,
            Instant claimedAt,
            Instant preparingAt,
            Instant readyForPickupAt,
            Instant pickedUpAt,
            Instant deliveredAt
    ) {
        this.id = id;
        this.restaurantName = restaurantName;
        this.pickupAddress = pickupAddress;
        this.customerName = customerName;
        this.deliveryAddress = deliveryAddress;
        this.courierId = courierId;
        this.state = state;
        this.claimedAt = claimedAt;
        this.preparingAt = preparingAt;
        this.readyForPickupAt = readyForPickupAt;
        this.pickedUpAt = pickedUpAt;
        this.deliveredAt = deliveredAt;
    }

    // Mapping methods

    public static JpaAssignmentEntity fromDomain(Assignment assignment) {
        return new JpaAssignmentEntity(
                assignment.getId().value(),
                assignment.getRestaurantName(),
                JpaAddressEmbeddable.fromDomain(assignment.getPickupAddress()),
                assignment.getCustomerName(),
                assignment.getDropOffAddress() != null ? JpaAddressEmbeddable.fromDomain(assignment.getDropOffAddress()) : null,
                assignment.getCourierId() != null ? assignment.getCourierId().value() : null,
                assignment.getState(),
                assignment.getClaimedAt(),
                assignment.getPreparingAt(),
                assignment.getReadyForPickUpAt(),
                assignment.getPickedUpAt(),
                assignment.getDeliveredAt()
        );
    }

    public Assignment toDomain() {
        return new Assignment(
                new AssignmentId(id),
                restaurantName,
                pickupAddress.toDomain(),
                customerName,
                deliveryAddress != null ? deliveryAddress.toDomain() : null,
                courierId != null ? new CourierId(courierId) : null,
                AssignmentStateFactory.fromString(state),
                claimedAt,
                preparingAt,
                readyForPickupAt,
                pickedUpAt,
                deliveredAt
        );
    }

}
