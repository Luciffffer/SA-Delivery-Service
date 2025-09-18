package be.kdg.sa.deliveryservice.domain.payout.strategy;

import be.kdg.sa.deliveryservice.domain.payout.Money;

import java.time.Duration;

public interface PayoutStrategy {
    Money calculate(PayoutContext context);
}
