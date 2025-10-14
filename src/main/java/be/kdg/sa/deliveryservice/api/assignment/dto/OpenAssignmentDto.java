package be.kdg.sa.deliveryservice.api.assignment.dto;

import be.kdg.sa.deliveryservice.domain.assignment.Assignment;

import java.util.UUID;

public record OpenAssignmentDto(
        UUID id,
        AddressDto pickupAddress,
        AddressDto dropOffAddress
) {
    public static OpenAssignmentDto from(Assignment assignment) {
        return new OpenAssignmentDto(
                assignment.getId().value(),
                AddressDto.from(assignment.getPickupAddress()),
                AddressDto.from(assignment.getDropOffAddress())
        );
    }
}
