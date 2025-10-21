package be.kdg.sa.deliveryservice.api.payout.dto;

import be.kdg.sa.deliveryservice.domain.payout.Payout;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public record PayoutListResponse(
        BigDecimal total,
        List<PayoutDto> payouts
) {
    public static PayoutListResponse from(List<Payout> payouts) {
        BigDecimal total = payouts.stream()
                .map(payout -> payout.amount().amount())
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_EVEN);

        List<PayoutDto> payoutDtos = payouts.stream()
                .map(PayoutDto::from)
                .toList();

        return new PayoutListResponse(total, payoutDtos);
    }
}
