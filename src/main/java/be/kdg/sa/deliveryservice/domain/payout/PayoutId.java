package be.kdg.sa.deliveryservice.domain.payout;

import java.util.UUID;

public record PayoutId(
        UUID value
) {
    public static PayoutId create() {
        return new PayoutId(UUID.randomUUID());
    }
}
