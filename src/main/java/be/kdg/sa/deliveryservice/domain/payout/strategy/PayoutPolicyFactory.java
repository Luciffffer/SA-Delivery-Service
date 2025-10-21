package be.kdg.sa.deliveryservice.domain.payout.strategy;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class PayoutPolicyFactory {
    private final Map<String, PayoutPolicy> policies;

    public PayoutPolicyFactory(
            Map<String, PayoutPolicy> policies
    ) {
        this.policies = policies;
    }

    public PayoutPolicy getPolicy(String policyName) {
        return policies.get(policyName);
    }
}
