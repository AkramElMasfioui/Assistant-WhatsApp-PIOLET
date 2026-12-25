package com.piolet.piolet_whats.whatsapp.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class PdfTextExtractor {

    public String extractText(byte[] pdfBytes) {

        if (pdfBytes == null || pdfBytes.length == 0) {
            throw new IllegalArgumentException("PDF vide.");
        }

        if (pdfBytes.length > 10L * 1024 * 1024) {
            throw new IllegalArgumentException("PDF supérieur à 10 Mo.");
        }

        try (PDDocument document = Loader.loadPDF(pdfBytes)) {

            if (document.isEncrypted()) {
                throw new IllegalArgumentException("PDF protégé.");
            }

            return new PDFTextStripper().getText(document);

        } catch (IOException e) {
            throw new IllegalArgumentException("Impossible de lire le PDF.");
        }
    }
}