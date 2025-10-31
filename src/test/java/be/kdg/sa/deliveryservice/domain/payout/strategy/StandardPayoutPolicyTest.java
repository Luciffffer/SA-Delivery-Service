package be.kdg.sa.deliveryservice.domain.payout.strategy;

import be.kdg.sa.deliveryservice.domain.Money;
import be.kdg.sa.deliveryservice.infrastructure.config.StandardPayoutProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class StandardPayoutPolicyTest {
    private StandardPayoutPolicy sut;

    @BeforeEach
    void setUp() {

        // Arrange
        StandardPayoutProperties props = new StandardPayoutProperties();
        props.setBaseFee(BigDecimal.valueOf(3.0));
        props.setRatePerMinute(BigDecimal.valueOf(0.3));
        props.setMinBillableMinutes(5);
        props.setMaxBillableMinutes(30);

        sut = new StandardPayoutPolicy(props);
    }

    @Test
    void shouldApplyBaseFeeAndRate() {
        // Arrange

        PayoutContext context = new PayoutContext.Builder()
                .withDuration(Duration.ofMinutes(10))
                .build();

        // Act

        Money result = sut.calculate(context);

        // Assert

        assertEquals(new Money(BigDecimal.valueOf(6.0)), result);
    }

    @Test
    void shouldUseMinimumBillableMinutes() {
        // Arrange
        PayoutContext context = new PayoutContext.Builder()
                .withDuration(Duration.ofMinutes(2))
                .build();

        //Act

        Money result = sut.calculate(context);

        //Assert

        assertEquals(new Money(BigDecimal.valueOf(4.5)), result);
    }

    @Test
    void shouldUseMaximumBillableMinutes() {
        //Arrange

        PayoutContext context = new PayoutContext.Builder()
                .withDuration(Duration.ofMinutes(50))
                .build();

        //Act
        Money result = sut.calculate(context);

        //Assert
        assertEquals(new Money(BigDecimal.valueOf(12.0)), result);
    }

    @Test
    void shouldRoundUpPartialMinutes() {
        // Arrange

        PayoutContext context = new PayoutContext.Builder()
                .withDuration(Duration.ofSeconds(125))
                .build();

        // Act

        Money result = sut.calculate(context);

        // Assert

        assertEquals(new Money(BigDecimal.valueOf(4.5)), result);
    }
}
