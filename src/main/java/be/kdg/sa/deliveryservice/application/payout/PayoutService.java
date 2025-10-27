package be.kdg.sa.deliveryservice.application.payout;

import be.kdg.sa.deliveryservice.domain.Money;
import be.kdg.sa.deliveryservice.domain.assignment.Assignment;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentId;
import be.kdg.sa.deliveryservice.domain.courier.CourierId;
import be.kdg.sa.deliveryservice.domain.payout.Payout;
import be.kdg.sa.deliveryservice.domain.payout.PayoutRepository;
import be.kdg.sa.deliveryservice.domain.payout.strategy.PayoutContext;
import be.kdg.sa.deliveryservice.domain.payout.strategy.PayoutPolicyFactory;
import be.kdg.sa.deliveryservice.infrastructure.pdf.PayoutReportGenerator;
import com.itextpdf.io.source.ByteArrayOutputStream;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.FileNotFoundException;
import java.math.BigDecimal;
import java.time.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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

        List<Payout> payouts = generateFakePayouts();


        return payoutReportGenerator.generateReport(payouts, startDate, endDate);

    }


    private static List<Payout> generateFakePayouts() {
        List<Payout> payoutList = new ArrayList<>();

// Courier 1
        CourierId courier1 = new CourierId(UUID.randomUUID());

        payoutList.add(new Payout(
                new AssignmentId(UUID.randomUUID()),
                courier1,
                new Money(new BigDecimal("10.00"))
        ));

        payoutList.add(new Payout(
                new AssignmentId(UUID.randomUUID()),
                courier1,
                new Money(new BigDecimal("2.50"))
        ));

        payoutList.add(new Payout(
                new AssignmentId(UUID.randomUUID()),
                courier1,
                new Money(new BigDecimal("7.75"))
        ));

// Courier 2
        CourierId courier2 = new CourierId(UUID.randomUUID());

        payoutList.add(new Payout(
                new AssignmentId(UUID.randomUUID()),
                courier2,
                new Money(new BigDecimal("5.00"))
        ));

        payoutList.add(new Payout(
                new AssignmentId(UUID.randomUUID()),
                courier2,
                new Money(new BigDecimal("15.25"))
        ));

        payoutList.add(new Payout(
                new AssignmentId(UUID.randomUUID()),
                courier2,
                new Money(new BigDecimal("3.30"))
        ));

// Courier 3
        CourierId courier3 = new CourierId(UUID.randomUUID());

        payoutList.add(new Payout(
                new AssignmentId(UUID.randomUUID()),
                courier3,
                new Money(new BigDecimal("8.00"))
        ));

        payoutList.add(new Payout(
                new AssignmentId(UUID.randomUUID()),
                courier3,
                new Money(new BigDecimal("4.60"))
        ));

        payoutList.add(new Payout(
                new AssignmentId(UUID.randomUUID()),
                courier3,
                new Money(new BigDecimal("12.10"))
        ));

        return payoutList;
    }
}
