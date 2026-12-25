
package com.piolet.piolet_whats.medical.controller;

import com.piolet.piolet_whats.medical.service.MedicalPdfParser;
import com.piolet.piolet_whats.medical.service.MedicalPdfParser.ExtractedMedicalData;
import com.piolet.piolet_whats.whatsapp.service.PdfTextExtractor;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/admin/test-pdf")
public class MedicalPdfTestController {

    private final PdfTextExtractor pdfTextExtractor;
    private final MedicalPdfParser medicalPdfParser;

    public MedicalPdfTestController(
            PdfTextExtractor pdfTextExtractor,
            MedicalPdfParser medicalPdfParser) {
        this.pdfTextExtractor = pdfTextExtractor;
        this.medicalPdfParser = medicalPdfParser;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ExtractedMedicalData testPdf(
            @RequestParam("file") MultipartFile file
    ) throws IOException {

        String text = pdfTextExtractor.extractText(file.getBytes());

        return medicalPdfParser.parse(text);
    }
}
