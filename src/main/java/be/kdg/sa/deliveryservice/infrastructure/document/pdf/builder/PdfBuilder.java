package be.kdg.sa.deliveryservice.infrastructure.document.pdf.builder;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.io.source.ByteArrayOutputStream;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class PdfBuilder {
    private final ByteArrayOutputStream byteArrayOutputStream;
    private final PdfDocument pdfDocument;
    private final Document document;
    private PdfFont boldFont;
    private PdfFont regularFont;


    private PdfBuilder() {
        byteArrayOutputStream = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(byteArrayOutputStream);
        this.pdfDocument = new PdfDocument(writer);
        this.document = new Document(pdfDocument);

    }

    public static PdfBuilder create() {
        PdfBuilder builder = new PdfBuilder();

        try {
            builder.boldFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            builder.regularFont = PdfFontFactory.createFont(StandardFonts.HELVETICA);
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize fonts", e);
        }

        return builder;
    }

    public PdfBuilder addTitle(String title) {
        return addTitle(title, 20f);
    }

    public PdfBuilder addTitle(String title, float fontSize) {
        Paragraph paragraph = new Paragraph(title)
                .setFont(boldFont)
                .setFontSize(fontSize);
        document.add(paragraph);
        return this;
    }

    public PdfBuilder addSubtitle(String subtitle) {
        return addTitle(subtitle, 16f);
    }

    public PdfBuilder addSubtitle(String subtitle, float fontSize) {
        return addTitle(subtitle, fontSize);
    }

    public PdfBuilder addParagraph(String text) {
        return addParagraph(text, 12f, TextAlignment.LEFT);
    }

    public PdfBuilder addParagraph(String text, float fontSize, TextAlignment alignment) {
        document.add(new Paragraph(text))
                .setFont(regularFont)
                .setFontSize(fontSize)
                .setTextAlignment(alignment);
        return this;
    }

    public PdfBuilder addSpacing() {
        return addSpacing(10f);
    }

    public PdfBuilder addSpacing(float height) {
        document.add(new Paragraph("").setMarginTop(height));
        return this;
    }

    public PdfBuilder addTable(Table table) {
        document.add(table);
        return this;
    }

    public byte[] build() {
        document.close();
        return byteArrayOutputStream.toByteArray();
    }
}