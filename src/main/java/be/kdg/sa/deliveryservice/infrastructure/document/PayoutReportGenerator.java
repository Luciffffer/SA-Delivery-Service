package be.kdg.sa.deliveryservice.infrastructure.document;

import be.kdg.sa.deliveryservice.application.payout.PayoutReportService;
import be.kdg.sa.deliveryservice.domain.Money;
import be.kdg.sa.deliveryservice.domain.payout.Payout;
import be.kdg.sa.deliveryservice.infrastructure.document.pdf.PdfBuilder;
import be.kdg.sa.deliveryservice.infrastructure.document.pdf.PdfTableBuilder;
import be.kdg.sa.deliveryservice.infrastructure.document.pdf.PdfTableRowItem;
import com.itextpdf.layout.element.Table;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class PayoutReportGenerator implements PayoutReportService {

    private static final Logger log = LoggerFactory.getLogger(PayoutReportGenerator.class);

    private static final float[] DETAIL_COLUMN_WIDTHS = {150F, 150F, 100F, 60F};
    private static final float[] SUMMARY_COLUMN_WIDTHS = {270F, 100F, 70F};

    @Override
    public byte[] generateReport(List<Payout> payouts, LocalDate startDate, LocalDate endDate) {
        log.info("Generating payout report from {} to {} with {} payouts", startDate, endDate, payouts.size());

        if (payouts.isEmpty()) {
            log.warn("No payouts found for the specified period");
        }

        byte[] pdfBytes = PdfBuilder.create()
                .addTitle((startDate == null && endDate == null) ? "Payout Report" : "Payout Report from " + startDate + " to " + endDate)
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

    private static Table generateDetailTable(final List<Payout> payouts) {

        PdfTableBuilder tableBuilder = PdfTableBuilder.create()
                .addColumns(DETAIL_COLUMN_WIDTHS)
                .addHeader("Assignment ID", "Courier ID", "Paid at", "Amount");


        for (Payout payout : payouts) {
            tableBuilder.addRow(
                    PdfTableRowItem.text(payout.assignmentId().value().toString()),
                    PdfTableRowItem.text(payout.courierId().value().toString()),
                    PdfTableRowItem.dateTime(payout.paidAt()),
                    PdfTableRowItem.currency(payout.amount()));
        }

        return tableBuilder.build();
    }

    private static Table generateSummaryTable(final List<Payout> payouts) {

        PdfTableBuilder tableBuilder = PdfTableBuilder.create()
                .addColumns(SUMMARY_COLUMN_WIDTHS)
                .addHeader("Courier ID", "No of payouts", "Total amount");

        payouts.stream()
                .map(Payout::courierId)
                .distinct()
                .forEach(courierId -> {
                    long numberOfPayouts = payouts.stream()
                            .filter(payout -> payout.courierId().equals(courierId))
                            .count();
                    var totalAmount = payouts.stream()
                            .filter(payout -> payout.courierId().equals(courierId))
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