package be.kdg.sa.deliveryservice.application.assignment.listeners.contracts;

import java.util.UUID;

public record OrderAcceptedApplicationEvent(
        UUID orderId,
        UUID restaurantId,
        String restaurantName,
        String restaurantStreet,
        String restaurantNumber,
        String restaurantCity,
        String restaurantPostalCode,
        String restaurantCountry
) {
}