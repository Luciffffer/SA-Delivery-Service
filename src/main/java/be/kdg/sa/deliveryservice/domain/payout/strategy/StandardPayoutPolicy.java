package be.kdg.sa.deliveryservice.domain.payout.strategy;

import be.kdg.sa.deliveryservice.domain.Money;
import be.kdg.sa.deliveryservice.infrastructure.config.StandardPayoutProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component("standard")
public class StandardPayoutPolicy implements PayoutPolicy {

    private final StandardPayoutProperties properties;

    public StandardPayoutPolicy(StandardPayoutProperties properties) {
        this.properties = properties;
    }

    @Override
    public Money calculate(PayoutContext context) {
        long minutes = context.duration().toMinutes();
        // Round up to nearest minute
        if (context.duration().getSeconds() % 60 > 0) minutes++;

        // Apply min/max bounds
        long billableMinutes = Math.max(properties.getMinBillableMinutes(),
                Math.min(minutes, properties.getMaxBillableMinutes()));

        return new Money(properties.getBaseFee())
                .add(new Money(properties.getRatePerMinute()).multiply(BigDecimal.valueOf(billableMinutes)));
    }

}
