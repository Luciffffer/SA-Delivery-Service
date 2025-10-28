package be.kdg.sa.deliveryservice.infrastructure.document;

import com.itextpdf.layout.properties.TextAlignment;


public interface DocumentBuilder {

    DocumentBuilder addTitle(String title);

    DocumentBuilder addTitle(String title, float fontSize);

    DocumentBuilder addSubtitle(String subtitle);

    DocumentBuilder addSubtitle(String subtitle, float fontSize);

    DocumentBuilder addParagraph(String text);

    DocumentBuilder addParagraph(String text, float fontSize, TextAlignment alignment);

    DocumentBuilder addSpacing();

    DocumentBuilder addSpacing(float height);

    byte[] build();
}