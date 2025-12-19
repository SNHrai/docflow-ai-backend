package com.docflowai.util;

import java.text.Normalizer;
import org.springframework.stereotype.Component;

@Component
public class TextNormalizer {
  public String normalize(String raw) {
    if (raw == null) return "";
    String s = Normalizer.normalize(raw, Normalizer.Form.NFKC);
    s = s.replaceAll("\\r\\n?", "\\n");
    s = s.replaceAll("[\\t\\f\\u000B]+", " ");
    s = s.replaceAll("[ ]{2,}", " ");
    s = s.replaceAll("\\n{3,}", "\\n\\n");
    return s.trim();
  }
}
