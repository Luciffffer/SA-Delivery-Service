package be.kdg.sa.deliveryservice.domain.payout;


import be.kdg.sa.deliveryservice.domain.assignment.Assignment;
import be.kdg.sa.deliveryservice.domain.payout.strategy.PayoutContext;
import be.kdg.sa.deliveryservice.domain.payout.strategy.PayoutPolicy;
import org.springframework.stereotype.Service;

import java.security.InvalidParameterException;
import java.time.Duration;

public class PayoutDomainService {
    private final PayoutPolicy payoutPolicy;

    public PayoutDomainService(PayoutPolicy payoutPolicy) {
        this.payoutPolicy = payoutPolicy;
    }

    public Payout pay(Assignment assignment) {
        if (assignment.getDeliveredAt() == null)
            throw new InvalidParameterException("Assignment must be delivered before it can be paid out");

        var context = new PayoutContext.Builder()
                .withDuration(Duration.between(assignment.getPickedUpAt(), assignment.getDeliveredAt()))
                .build();

        var amount = payoutPolicy.calculate(context);

        return new Payout(
                assignment.getId(),
                assignment.getCourier().getId(),
                assignment.getDeliveredAt(),
                amount
        );
    }
}
