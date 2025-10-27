package be.kdg.sa.deliveryservice.infrastructure.pdf.builders;

import be.kdg.sa.deliveryservice.infrastructure.pdf.RowItem;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

public class PdfTableBuilder {
    private final Table summaryTable;


    private PdfTableBuilder(float[] columnWidths) {
        this.summaryTable = new Table(columnWidths)
                .setWidth(UnitValue.createPercentValue(100));
    }

    public static PdfTableBuilder create(float[] columnWidths) {
        return new PdfTableBuilder(columnWidths);
    }

    public PdfTableBuilder addHeader(String... headers) {
        for (String header : headers) {
            this.summaryTable.addCell(new Cell()
                    .add(new Paragraph(header).setBold())
                    .setBackgroundColor(new DeviceRgb(230, 230, 230))
                    .setTextAlignment(TextAlignment.CENTER));
        }
        return this;
    }

    public PdfTableBuilder addRow(RowItem... values) {
        for (RowItem item : values) {
            this.summaryTable.addCell(new Cell().add(new Paragraph(item.getText())
                    .setTextAlignment(item.getAlignment())));
        }
        return this;
    }

    public Table build() {
        return this.summaryTable;
    }
}