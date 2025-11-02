package be.kdg.sa.deliveryservice.application.payout;

import be.kdg.sa.deliveryservice.domain.assignment.Assignment;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentId;
import be.kdg.sa.deliveryservice.domain.courier.CourierId;
import be.kdg.sa.deliveryservice.domain.payout.Payout;
import be.kdg.sa.deliveryservice.domain.payout.PayoutRepository;
import be.kdg.sa.deliveryservice.domain.payout.strategy.PayoutContext;
import be.kdg.sa.deliveryservice.domain.payout.strategy.PayoutPolicyFactory;
import be.kdg.sa.deliveryservice.infrastructure.document.PdfPayoutReportGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PayoutService {
    private final PayoutRepository payouts;
    private final PayoutPolicyFactory payoutPolicyFactory;
    private final PayoutReportService payoutReportService;
    private final static Logger log = LoggerFactory.getLogger(PayoutService.class);

    public PayoutService(
            PayoutRepository payouts,
            PayoutPolicyFactory payoutPolicyFactory, PayoutReportService payoutReportService) {
        this.payouts = payouts;
        this.payoutPolicyFactory = payoutPolicyFactory;
        this.payoutReportService = payoutReportService;
    }

    public List<Payout> getPayoutsForCurrentDriver(CourierId courierId,
                                                   LocalDate startDate,
                                                   LocalDate endDate
    ) {
        log.debug("Getting payouts for current driver");
        if (startDate == null || endDate == null) {
            return payouts.findByCourierId(courierId);
        }

        if (startDate.isAfter(endDate)) {
            log.warn("Start date {} is after end date {}", startDate, endDate);
            throw new IllegalArgumentException("Start date must be before end date");
        }

        Instant start = startDate.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant end = endDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();

        final List<Payout> payoutList = payouts.findByCourierIdAndDateRange(
                courierId,
                start,
                end
        );
        log.info("Found {} payouts for courier {} between {} and {}", payoutList.size(), courierId, startDate, endDate);
        return payoutList;
    }

    public List<Payout> getPayoutsForDateRange(
            LocalDate startDate,
            LocalDate endDate
    ) {
        log.debug("Getting payouts for current date range");
        if (startDate == null || endDate == null) {
            return payouts.findAll();
        }

        if (startDate.isAfter(endDate)) {
            log.warn("Start date {} is after end date {}", startDate, endDate);
            throw new IllegalArgumentException("Start date must be before end date");
        }

        Instant start = startDate.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant end = endDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();

        final List<Payout> payoutList = payouts.findByDateRange(start, end);
        log.info("Found {} payouts between {} and {}", payoutList.size(), startDate, endDate);
        return payoutList;
    }

    public void pay(Assignment assignment) {
        log.debug("Calculating payout for assignment {}", assignment.getId());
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
        log.info("Payout of {} created for assignment {}", amount, assignment.getId());
    }

    public byte[] generatePayoutReportForAllDrivers(LocalDate startDate, LocalDate endDate) {
        log.debug("Generating payout report for all drivers from {} to {}", startDate, endDate);

        List<Payout> payouts = getPayoutsForDateRange(startDate, endDate);

        final byte[] payoutReport = payoutReportService.generateReport(payouts, startDate, endDate);
        log.info("Payout report generated for all drivers from {} to {}", startDate, endDate);
        return payoutReport;
    }
}
