package be.kdg.sa.deliveryservice.infrastructure.client.dto;

import be.kdg.sa.deliveryservice.api.assignment.dto.AddressDto;

public record OrderCustomerInfoDto(
        String customerName,
        AddressDto address
) {
}
