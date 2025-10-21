package be.kdg.sa.deliveryservice.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@ConfigurationProperties(prefix = "payout.standard")
public class StandardPayoutProperties {
    private BigDecimal baseFee;
    private BigDecimal ratePerMinute;
    private int minBillableMinutes;
    private int maxBillableMinutes;

    public BigDecimal getBaseFee() {
        return baseFee;
    }

    public void setBaseFee(BigDecimal baseFee) {
        this.baseFee = baseFee;
    }

    public BigDecimal getRatePerMinute() {
        return ratePerMinute;
    }

    public void setRatePerMinute(BigDecimal ratePerMinute) {
        this.ratePerMinute = ratePerMinute;
    }

    public int getMinBillableMinutes() {
        return minBillableMinutes;
    }

    public void setMinBillableMinutes(int minBillableMinutes) {
        this.minBillableMinutes = minBillableMinutes;
    }

    public int getMaxBillableMinutes() {
        return maxBillableMinutes;
    }

    public void setMaxBillableMinutes(int maxBillableMinutes) {
        this.maxBillableMinutes = maxBillableMinutes;
    }
}
