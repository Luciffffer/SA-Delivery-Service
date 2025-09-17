package be.kdg.sa.deliveryservice.domain.payout;

import java.math.BigDecimal;

public final class Money {

    public static final Money ZERO = new Money(BigDecimal.ZERO);

    private final BigDecimal amount;

    public Money(BigDecimal amount) {
        if (amount.signum() <0) {
            throw new IllegalArgumentException("Amount must be non-negative");
        }
        this.amount = amount;
    }

    public Money add(Money other) {
        return new Money(amount.add(other.amount));
    }

    public Money multiply(BigDecimal factor) {
        if (factor.signum() < 0) {
            throw new IllegalArgumentException("Factor must be non-negative");
        }
        return new Money(amount.multiply(factor));
    }

}
