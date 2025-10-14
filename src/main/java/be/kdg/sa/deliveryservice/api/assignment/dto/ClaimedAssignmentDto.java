package be.kdg.sa.deliveryservice.api.assignment.dto;

import be.kdg.sa.deliveryservice.domain.assignment.Assignment;

import java.time.Instant;
import java.util.UUID;

public record ClaimedAssignmentDto(
        UUID assignmentId,
        UUID courierId,
        AddressDto pickupAddress,
        AddressDto dropOffAddress,
        String restaurantName,
        Instant restaurantPreparingAt,
        Instant restaurantReadyForPickupAt,
        Instant claimedAt,
        Instant pickedUpAt,
        Instant deliveredAt
) {
    public static ClaimedAssignmentDto from(Assignment assignment) {
        return new ClaimedAssignmentDto(
                assignment.getId().value(),
                assignment.getCourierId().value(),
                AddressDto.from(assignment.getPickupAddress()),
                AddressDto.from(assignment.getDropOffAddress()),
                assignment.getRestaurantName(),
                assignment.getPreparingAt(),
                assignment.getReadyForPickUpAt(),
                assignment.getClaimedAt(),
                assignment.getPickedUpAt(),
                assignment.getDeliveredAt()
        );
    }
}
