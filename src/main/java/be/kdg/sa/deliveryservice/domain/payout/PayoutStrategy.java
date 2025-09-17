package be.kdg.sa.deliveryservice.domain.payout;

import java.time.Duration;

public interface PayoutStrategy {
    Money calculate(Duration duration);
}
