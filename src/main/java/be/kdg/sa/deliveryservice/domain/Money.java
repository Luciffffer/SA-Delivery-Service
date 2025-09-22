package be.kdg.sa.deliveryservice.domain;

import org.jmolecules.ddd.annotation.ValueObject;

import java.math.BigDecimal;

@ValueObject
public record Money(BigDecimal amount) {

    public static final Money ZERO = new Money(BigDecimal.ZERO);

    public Money {
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Amount must be non-negative");
        }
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
