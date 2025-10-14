package be.kdg.sa.deliveryservice.api.assignment.dto;

import be.kdg.sa.deliveryservice.domain.Address;

public record AddressDto(
        String street,
        String number,
        String city,
        String postalCode,
        String country
) {
    public static AddressDto from(Address address) {
        return new AddressDto(
                address.street(),
                address.number(),
                address.city(),
                address.postalCode(),
                address.country()
        );
    }
}
