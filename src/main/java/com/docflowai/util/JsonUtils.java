package com.docflowai.util;

public final class JsonUtils {
  private JsonUtils() {}

  /** Extracts the first top-level JSON object from a string (handles accidental leading/trailing text). */
  public static String extractFirstJsonObject(String s) {
    if (s == null) throw new IllegalArgumentException("null content");

    int start = s.indexOf('{');
    if (start < 0) throw new IllegalArgumentException("No JSON object found");

    int depth = 0;
    boolean inString = false;
    boolean escaped = false;

    for (int i = start; i < s.length(); i++) {
      char c = s.charAt(i);

      if (inString) {
        if (escaped) {
          escaped = false;
          continue;
        }
        if (c == '\\') {
          escaped = true;
          continue;
        }
        if (c == '"') {
          inString = false;
        }
        continue;
      }

      if (c == '"') {
        inString = true;
        continue;
      }

      if (c == '{') depth++;
      else if (c == '}') {
        depth--;
        if (depth == 0) return s.substring(start, i + 1);
      }
    }

    throw new IllegalArgumentException("Unclosed JSON object");
  }
}
