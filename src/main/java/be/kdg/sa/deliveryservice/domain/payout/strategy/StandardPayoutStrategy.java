package be.kdg.sa.deliveryservice.domain.payout.strategy;

import be.kdg.sa.deliveryservice.domain.payout.Money;
import be.kdg.sa.deliveryservice.domain.payout.strategy.PayoutStrategy;

import java.math.BigDecimal;
import java.time.Duration;

public class StandardPayoutStrategy implements PayoutStrategy {

    private static final Money BASE_FEE = new Money(BigDecimal.valueOf(3.0));
    private static final Money RATE_PER_MINUTE = new Money(BigDecimal.valueOf(0.3));
    private static final int MINUTES_BILLABLE = 5;
    private static final int MAXUTES_BILLABLE = 30;

    @Override
    public Money calculate(PayoutContext context) {
        long minutes = context.duration().toMinutes();
        // Round up to nearest minute
        if (context.duration().getSeconds() % 60 > 0) minutes++;

        // Apply min/max bounds
        long billableMinutes = Math.max(MINUTES_BILLABLE, Math.min(minutes, MAXUTES_BILLABLE));

        return BASE_FEE.add(RATE_PER_MINUTE.multiply(BigDecimal.valueOf(billableMinutes)));
    }

}
