package be.kdg.sa.deliveryservice.domain.payout.strategy;

import be.kdg.sa.deliveryservice.domain.Money;

public interface PayoutPolicy {
    Money calculate(PayoutContext context);
}
