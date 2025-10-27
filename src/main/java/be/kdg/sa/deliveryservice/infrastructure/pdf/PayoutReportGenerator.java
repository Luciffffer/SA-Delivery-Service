package be.kdg.sa.deliveryservice.infrastructure.pdf;

import be.kdg.sa.deliveryservice.domain.Money;
import be.kdg.sa.deliveryservice.domain.payout.Payout;
import com.itextpdf.io.source.ByteArrayOutputStream;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import org.springframework.stereotype.Component;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class PayoutReportGenerator {

    private static final float[] DETAIL_COLUMN_WIDTHS = {150F, 150F, 150F, 150F};
    private static final float[] SUMMARY_COLUMN_WIDTHS = {200F, 200F, 200F};


    public byte[] generateReport(List<Payout> payouts) {


        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

        PdfWriter writer = new PdfWriter(byteArrayOutputStream);
        PdfDocument pdfDocument = new PdfDocument(writer);
        Document document = new Document(pdfDocument);

        document.add(new Paragraph("Payout report"));


        Table detailTable = generateDetailTable(payouts);

        document.add(detailTable);

        document.add(new Paragraph(" ")); // lege rij
        document.add(new Paragraph("Summary per courier"));


        Table summaryTable = generateSummaryTable(payouts);

        document.add(summaryTable);

        document.close();

        return byteArrayOutputStream.toByteArray();
    }

    private static Table generateSummaryTable(List<Payout> payouts) {
        Table summaryTable = new Table(SUMMARY_COLUMN_WIDTHS);
        summaryTable.addCell(new Cell().add(new Paragraph("Courier ID")));
        summaryTable.addCell(new Cell().add(new Paragraph("Number of Payouts")));
        summaryTable.addCell(new Cell().add(new Paragraph("Total Amount")));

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

                    summaryTable.addCell(new Cell().add(new Paragraph(courierId.value().toString())));
                    summaryTable.addCell(new Cell().add(new Paragraph(String.valueOf(numberOfPayouts))));
                    summaryTable.addCell(new Cell().add(new Paragraph(totalAmount.amount().toString())));
                });
        return summaryTable;
    }

    private static Table generateDetailTable(List<Payout> payouts) {
        Table table = new Table(DETAIL_COLUMN_WIDTHS);

        table.addCell(new Cell().add(new Paragraph("Assignment ID")));
        table.addCell(new Cell().add(new Paragraph("Courier ID")));
        table.addCell(new Cell().add(new Paragraph("Amount")));
        table.addCell(new Cell().add(new Paragraph("Paid at")));


        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                .withZone(ZoneId.systemDefault());

        for (Payout payout : payouts) {
            table.addCell(new Cell().add(new Paragraph(payout.assignmentId().value().toString())));
            table.addCell(new Cell().add(new Paragraph(payout.courierId().value().toString())));
            table.addCell(new Cell().add(new Paragraph(payout.amount().amount().toString())));
            table.addCell(new Cell().add(new Paragraph(formatter.format(payout.paidAt()))));
        }
        return table;
    }
}
