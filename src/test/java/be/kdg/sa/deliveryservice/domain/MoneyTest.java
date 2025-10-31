package be.kdg.sa.deliveryservice.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class MoneyTest {

    @Test
    void shouldCreateMoneyWithPositiveAmount() {
        // Arrange
        BigDecimal amount = new BigDecimal("20");

        // Act
        Money money = new Money(amount);

        // Assert
        assertEquals(amount, money.amount());
    }

    @Test
    void shouldThrowExceptionForNegativeAmount() {
        // Arrange
        BigDecimal amount = new BigDecimal("-10");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new Money(amount);
        });
        assertEquals("Amount must be non-negative", exception.getMessage());
    }

    @Test
    void shouldAddAmountsCorrectly() {
        // Arrange
        Money money1 = new Money(new BigDecimal("15.50"));
        Money money2 = new Money(new BigDecimal("10.25"));

        // Act
        Money result = money1.add(money2);

        // Assert
        assertEquals(new BigDecimal("25.75"), result.amount());
    }

    @Test
    void shouldMultiplyAmountCorrectly() {
        // Arrange
        Money money = new Money(new BigDecimal("12.00"));
        BigDecimal factor = new BigDecimal("3");

        // Act
        Money result = money.multiply(factor);

        // Assert
        assertEquals(new BigDecimal("36.00"), result.amount());
    }

    @Test
    void shouldThrowExceptionForNegativeMultiplicationFactor() {
        // Arrange
        Money money = new Money(new BigDecimal("10.00"));
        BigDecimal factor = new BigDecimal("-2");
        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> money.multiply(factor));
        assertEquals("Factor must be non-negative", exception.getMessage());
    }
}