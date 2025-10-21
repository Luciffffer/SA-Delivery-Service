package be.kdg.sa.deliveryservice.api.payout.dto;

import be.kdg.sa.deliveryservice.domain.payout.Payout;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;

public record PayoutDto(
        UUID id,
        UUID assignmentId,
        UUID courierId,
        Instant paidAt,
        BigDecimal amount
) {
    public static PayoutDto from(Payout payout) {
        return new PayoutDto(
                payout.id().value(),
                payout.assignmentId().value(),
                payout.courierId().value(),
                payout.paidAt(),
                payout.amount().amount().setScale(2, RoundingMode.HALF_EVEN)
        );
    }
}
