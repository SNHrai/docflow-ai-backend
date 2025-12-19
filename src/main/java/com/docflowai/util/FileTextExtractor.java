package com.docflowai.util;

import java.io.InputStream;

public interface FileTextExtractor {
  boolean supports(String contentType, String filename);
  String extractToText(InputStream in) throws Exception;
}
