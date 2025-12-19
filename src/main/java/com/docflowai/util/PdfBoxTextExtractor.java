package com.docflowai.util;

import java.io.InputStream;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

@Component
public class PdfBoxTextExtractor implements FileTextExtractor {

  @Override
  public boolean supports(String contentType, String filename) {
    String fn = filename == null ? "" : filename.toLowerCase();
    return "application/pdf".equalsIgnoreCase(contentType) || fn.endsWith(".pdf");
  }

  @Override
  public String extractToText(InputStream in) throws Exception {
    byte[] bytes = in.readAllBytes();
    try (PDDocument doc = Loader.loadPDF(bytes)) {
      PDFTextStripper stripper = new PDFTextStripper();
      return stripper.getText(doc);
    }
  }
}
