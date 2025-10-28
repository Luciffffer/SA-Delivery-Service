package be.kdg.sa.deliveryservice.infrastructure.document;

import be.kdg.sa.deliveryservice.application.payout.PayoutReportService;
import be.kdg.sa.deliveryservice.domain.Money;
import be.kdg.sa.deliveryservice.domain.courier.CourierId;
import be.kdg.sa.deliveryservice.domain.payout.Payout;
import be.kdg.sa.deliveryservice.infrastructure.document.pdf.builder.PdfBuilder;
import be.kdg.sa.deliveryservice.infrastructure.document.pdf.builder.PdfTableBuilder;
import be.kdg.sa.deliveryservice.infrastructure.document.pdf.builder.PdfTableRowItem;
import com.itextpdf.layout.element.Table;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class PdfPayoutReportGenerator implements PayoutReportService {

    private static final Logger log = LoggerFactory.getLogger(PdfPayoutReportGenerator.class);

    @Override
    public byte[] generateReport(List<Payout> payouts, LocalDate startDate, LocalDate endDate) {
        log.info("Generating payout report from {} to {} with {} payouts", startDate, endDate, payouts.size());

        if (payouts.isEmpty()) {
            log.warn("No payouts found for the specified period");
        }

        byte[] pdfBytes = PdfBuilder.create()
                .addTitle(createReportTitle(startDate, endDate))
                .addParagraph("This report provides an overview of all courier payouts within the specified period, including assignment IDs, amounts paid, and payment dates.")
                .addSubtitle("Detailed Payouts")
                .addSpacing()
                .addTable(generateDetailTable(payouts))
                .addSpacing()
                .addSubtitle("Summary per courier")
                .addSpacing()
                .addTable(generateSummaryTable(payouts))
                .build();

        log.info("Finished generating payout report for {} payouts", payouts.size());

        return pdfBytes;
    }

    private String createReportTitle(LocalDate startDate, LocalDate endDate) {
        if (startDate == null && endDate == null) {
            return "Payout Report";
        } else if (startDate == null) {
            return "Payout Report up to " + endDate;
        } else if (endDate == null) {
            return "Payout Report from " + startDate;
        } else {
            return "Payout Report from " + startDate + " to " + endDate;
        }
    }

    private static Table generateDetailTable(final List<Payout> payouts) {

        PdfTableBuilder tableBuilder = PdfTableBuilder.create()
                .addColumns(150F, 150F, 100F, 60F)
                .addHeaders("Assignment ID", "Courier ID", "Paid at", "Amount");

        payouts.forEach(payout -> tableBuilder.addRow(
                PdfTableRowItem.text(payout.assignmentId().value().toString()),
                PdfTableRowItem.text(payout.courierId().value().toString()),
                PdfTableRowItem.dateTime(payout.paidAt()),
                PdfTableRowItem.currency(payout.amount())
        ));

        return tableBuilder.build();
    }

    private static Table generateSummaryTable(final List<Payout> payouts) {

        PdfTableBuilder tableBuilder = PdfTableBuilder.create()
                .addColumns(270F, 100F, 70F)
                .addHeaders("Courier ID", "No of payouts", "Total amount");

        Map<CourierId, List<Payout>> payoutsByCourier = payouts.stream()
                .collect(Collectors.groupingBy(Payout::courierId));

        payoutsByCourier.forEach((courierId, courierPayouts) -> {
            long numberOfPayouts = courierPayouts.size();
            Money totalAmount = courierPayouts.stream()
                    .map(Payout::amount)
                    .reduce(Money::add)
                    .orElseThrow();

            tableBuilder.addRow(
                    PdfTableRowItem.text(courierId.value().toString()),
                    PdfTableRowItem.number(numberOfPayouts),
                    PdfTableRowItem.currency(totalAmount)
            );
        });

        return tableBuilder.build();
    }
}