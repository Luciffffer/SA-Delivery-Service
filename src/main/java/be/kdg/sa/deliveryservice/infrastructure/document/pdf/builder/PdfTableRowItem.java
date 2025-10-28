package be.kdg.sa.deliveryservice.infrastructure.document.pdf.builder;

import be.kdg.sa.deliveryservice.domain.Money;
import com.itextpdf.layout.properties.TextAlignment;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class PdfTableRowItem {
    private final String text;
    private final TextAlignment alignment;

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                    .withZone(ZoneId.systemDefault());


    private PdfTableRowItem(String text, TextAlignment alignment) {
        this.text = text;
        this.alignment = alignment;
    }

    public static PdfTableRowItem text(String text) {
        return new PdfTableRowItem(text, TextAlignment.LEFT);
    }

    public static PdfTableRowItem number(Number number) {
        return new PdfTableRowItem(String.format("%.2f", number.doubleValue()), TextAlignment.RIGHT);
    }

    public static PdfTableRowItem currency(Money money) {
        return new PdfTableRowItem(String.format("€%.2f", money.amount()), TextAlignment.RIGHT);
    }

    public static PdfTableRowItem dateTime(Instant instant) {
        return new PdfTableRowItem(DATE_TIME_FORMATTER.format(instant), TextAlignment.LEFT);
    }

    public String getText() {
        return text;
    }

    public TextAlignment getAlignment() {
        return alignment;
    }
}