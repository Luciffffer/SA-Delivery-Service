package be.kdg.sa.deliveryservice.application.payout;

import be.kdg.sa.deliveryservice.domain.assignment.Assignment;
import be.kdg.sa.deliveryservice.domain.courier.CourierId;
import be.kdg.sa.deliveryservice.domain.payout.Payout;
import be.kdg.sa.deliveryservice.domain.payout.PayoutRepository;
import be.kdg.sa.deliveryservice.domain.payout.strategy.PayoutContext;
import be.kdg.sa.deliveryservice.domain.payout.strategy.PayoutPolicyFactory;
import be.kdg.sa.deliveryservice.infrastructure.pdf.PayoutReportGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.List;

@Service
@Transactional
public class PayoutService {
    private final PayoutRepository payouts;
    private final PayoutPolicyFactory payoutPolicyFactory;
    private final PayoutReportGenerator payoutReportGenerator;

    public PayoutService(
            PayoutRepository payouts,
            PayoutPolicyFactory payoutPolicyFactory, PayoutReportGenerator payoutReportGenerator) {
        this.payouts = payouts;
        this.payoutPolicyFactory = payoutPolicyFactory;
        this.payoutReportGenerator = payoutReportGenerator;
    }

    public List<Payout> getPayoutsForCurrentDriver(CourierId courierId,
                                                   LocalDate startDate,
                                                   LocalDate endDate
    ) {
        if (startDate == null || endDate == null) {
            return payouts.findByCourierId(courierId);
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date must be before end date");
        }

        Instant start = startDate.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant end = endDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();

        return payouts.findByCourierIdAndDateRange(
                courierId,
                start,
                end
        );
    }

    public List<Payout> getPayoutsForDateRange(
            LocalDate startDate,
            LocalDate endDate
    ) {
        if (startDate == null || endDate == null) {
            return payouts.findAll();
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date must be before end date");
        }

        Instant start = startDate.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant end = endDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();

        return payouts.findByDateRange(
                start,
                end
        );
    }

    public void pay(Assignment assignment) {
        var payoutPolicy = payoutPolicyFactory.getPolicy("standard");

        var context = new PayoutContext.Builder()
                .withDuration(Duration.between(assignment.getReadyForPickUpAt(), assignment.getDeliveredAt()))
                .build();

        var amount = payoutPolicy.calculate(context);

        var payout = new Payout(
                assignment.getId(),
                assignment.getCourierId(),
                amount
        );

        payouts.save(payout);
    }

    public byte[] generatePayoutReportForAllDrivers(LocalDate startDate, LocalDate endDate) {

        List<Payout> payouts = getPayoutsForDateRange(startDate, endDate);

        return payoutReportGenerator.generateReport(payouts, startDate, endDate);
    }
}
