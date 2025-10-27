package be.kdg.sa.deliveryservice.infrastructure.pdf;

import be.kdg.sa.deliveryservice.domain.Money;
import com.itextpdf.layout.properties.TextAlignment;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class RowItem {
    private final String text;
    private final TextAlignment alignment;

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                    .withZone(ZoneId.systemDefault());


    private RowItem(String text, TextAlignment alignment) {
        this.text = text;
        this.alignment = alignment;
    }

    public static RowItem text(String text) {
        return new RowItem(text, TextAlignment.LEFT);
    }

    public static RowItem number(Number number) {
        return new RowItem(String.format("%.2f", number.doubleValue()), TextAlignment.RIGHT);
    }

    public static RowItem currency(Money money) {
        return new RowItem(String.format("€%.2f", money.amount()), TextAlignment.RIGHT);
    }

    public static RowItem dateTime(Instant instant) {
        return new RowItem(DATE_TIME_FORMATTER.format(instant), TextAlignment.LEFT);
    }

    public String getText() {
        return text;
    }

    public TextAlignment getAlignment() {
        return alignment;
    }
}