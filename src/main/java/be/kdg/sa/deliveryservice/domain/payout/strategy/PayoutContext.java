package be.kdg.sa.deliveryservice.domain.payout.strategy;

import java.time.Duration;

// What the hell is this??? I see you asking
// I wanted to use a strategy pattern for payout calculation because I want it to be easily extendable
// But I don't want to have a method with 4 parameters in the strategy interface
// So I created this context object to hold all the parameters
// Could thus be extended in the future without changing the interface

public record PayoutContext(
        Duration duration,
        int orderValue,
        boolean isPeakHour,
        double distanceInKm
) {
    public static class Builder {
        private Duration duration = Duration.ZERO;
        private int orderValue = 0;
        private boolean isPeakHour = false;
        private double distanceInKm = 0.0;

        public Builder withDuration(Duration duration) {
            this.duration = duration;
            return this;
        }

        public Builder withOrderValue(int orderValue) {
            this.orderValue = orderValue;
            return this;
        }

        public Builder withIsPeakHour(boolean isPeakHour) {
            this.isPeakHour = isPeakHour;
            return this;
        }

        public Builder withDistanceInKm(double distanceInKm) {
            this.distanceInKm = distanceInKm;
            return this;
        }

        public PayoutContext build() {
            return new PayoutContext(duration, orderValue, isPeakHour, distanceInKm);
        }
    }
}
