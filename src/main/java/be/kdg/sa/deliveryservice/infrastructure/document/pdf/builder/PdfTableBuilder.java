package be.kdg.sa.deliveryservice.infrastructure.document.pdf.builder;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

import java.io.IOException;

public class PdfTableBuilder {
    private Table table;
    private PdfFont boldFont;
    private PdfFont regularFont;

    private PdfTableBuilder() {
    }

    public static PdfTableBuilder create() {
        PdfTableBuilder builder = new PdfTableBuilder();

        try {
            builder.boldFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            builder.regularFont = PdfFontFactory.createFont(StandardFonts.HELVETICA);
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize fonts", e);
        }

        return builder;
    }

    public PdfTableBuilder addColumns(float... columnWidths) {
        this.table = new Table(columnWidths)
                .setWidth(UnitValue.createPercentValue(100));
        return this;
    }

    public PdfTableBuilder addHeaders(String... headers) {
        ensureTableInitialized();
        for (String header : headers) {
            this.table.addCell(new Cell()
                    .add(new Paragraph(header).setFont(boldFont))
                    .setBackgroundColor(new DeviceRgb(230, 230, 230))
                    .setTextAlignment(TextAlignment.CENTER));
        }
        return this;
    }

    public PdfTableBuilder addRow(PdfTableRowItem... values) {
        ensureTableInitialized();
        for (PdfTableRowItem item : values) {
            this.table.addCell(new Cell().add(new Paragraph(item.getText()).setFont(regularFont)
                    .setTextAlignment(item.getAlignment())));
        }
        return this;
    }

    private void ensureTableInitialized() {
        if (this.table == null)
            throw new IllegalStateException("You must call addColumns() before adding headers or rows.");
    }

    public Table build() {
        return this.table;
    }
}