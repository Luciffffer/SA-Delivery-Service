package be.kdg.sa.deliveryservice.domain;

public record AvailableOrderDto(
        long orderId,
        String restaurantName,
        Address restaurantAddress,
        long customerId
) {}
