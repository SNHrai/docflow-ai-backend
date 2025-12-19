package com.docflowai.util;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Component;

@Component
public class PlainTextExtractor implements FileTextExtractor {

  @Override
  public boolean supports(String contentType, String filename) {
    String fn = filename == null ? "" : filename.toLowerCase();
    return (contentType != null && contentType.toLowerCase().startsWith("text/")) || fn.endsWith(".txt");
  }

  @Override
  public String extractToText(InputStream in) throws Exception {
    return new String(in.readAllBytes(), StandardCharsets.UTF_8);
  }
}
