package be.kdg.sa.deliveryservice.application.assignment.listeners.contracts;

import java.util.UUID;

public record OrderReadyForPickupEvent(
        UUID orderId
) {
}
