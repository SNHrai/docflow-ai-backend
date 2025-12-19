package com.docflowai.service;

import com.docflowai.config.OpenAiProperties;
import com.docflowai.dto.openai.AiAnalysisResultDto;
import com.docflowai.dto.openai.AiEntitiesDto;
import com.docflowai.util.JsonUtils;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OpenAiService {

  private static final int MAX_INPUT_CHARS = 12_000;
  private static final Set<String> ALLOWED_TYPES = Set.of("invoice", "email", "contract", "unknown");

  private final OpenAiProperties props;
  private final ObjectMapper objectMapper;

  public AiAnalysisResultDto analyzeText(String input) {
    String bounded = boundInput(input);

    ObjectNode requestBody = buildRequest(bounded);

    HttpClient client = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(props.timeoutSeconds()))
        .build();

    int maxAttempts = Math.max(1, props.maxRetries());
    long backoffMs = 400;

    for (int attempt = 1; attempt <= maxAttempts; attempt++) {
      try {
        HttpRequest req = HttpRequest.newBuilder()
            .uri(URI.create(props.baseUrl() + "/v1/chat/completions"))
            .timeout(Duration.ofSeconds(props.timeoutSeconds()))
            .header("Authorization", "Bearer " + props.apiKey())
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(requestBody)))
            .build();

        HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());

        if (res.statusCode() >= 200 && res.statusCode() < 300) {
          AiAnalysisResultDto dto = parseResult(res.body());
          return normalize(dto);
        }

        if (res.statusCode() == 429 || res.statusCode() >= 500) {
          log.warn("OpenAI transient error status={} attempt={}/{}", res.statusCode(), attempt, maxAttempts);
          sleep(backoffMs);
          backoffMs = Math.min(3000, backoffMs * 2);
          continue;
        }

        throw new RuntimeException("OpenAI request failed status=" + res.statusCode() + " body=" + res.body());

      } catch (Exception e) {
        boolean last = (attempt == maxAttempts);
        log.warn("OpenAI call failed attempt={}/{} last={} err={}", attempt, maxAttempts, last, e.toString());
        if (last) throw new RuntimeException("OpenAI analyzeText failed after retries", e);
        sleep(backoffMs);
        backoffMs = Math.min(3000, backoffMs * 2);
      }
    }

    throw new IllegalStateException("Unreachable");
  }

  private ObjectNode buildRequest(String input) {
    ObjectNode root = objectMapper.createObjectNode();
    root.put("model", props.model());
    root.put("temperature", props.temperature());

    // "json_object" enforces JSON-only output on many OpenAI chat models.
    ObjectNode responseFormat = objectMapper.createObjectNode();
    responseFormat.put("type", "json_object");
    root.set("response_format", responseFormat);

    var messages = objectMapper.createArrayNode();
    messages.add(objectMapper.createObjectNode().put("role", "system").put("content", systemPrompt()));
    messages.add(objectMapper.createObjectNode().put("role", "user").put("content", userPrompt(input)));
    root.set("messages", messages);

    return root;
  }

  private AiAnalysisResultDto parseResult(String responseBody) throws Exception {
    JsonNode root = objectMapper.readTree(responseBody);
    JsonNode contentNode = root.at("/choices/0/message/content");

    if (contentNode.isMissingNode() || contentNode.isNull()) {
      throw new RuntimeException("OpenAI response missing choices[0].message.content");
    }

    String content = contentNode.asText();
    String json = JsonUtils.extractFirstJsonObject(content);

    return objectMapper.readValue(json, AiAnalysisResultDto.class);
  }

  private static AiAnalysisResultDto normalize(AiAnalysisResultDto dto) {
    if (dto == null) {
      return AiAnalysisResultDto.builder()
          .documentType("unknown")
          .summary("")
          .entities(AiEntitiesDto.builder().amount("").date("").vendor("").build())
          .confidence(0.0)
          .build();
    }

    if (dto.getDocumentType() == null || !ALLOWED_TYPES.contains(dto.getDocumentType())) {
      dto.setDocumentType("unknown");
    }

    if (dto.getSummary() == null) dto.setSummary("");

    if (dto.getEntities() == null) {
      dto.setEntities(AiEntitiesDto.builder().amount("").date("").vendor("").build());
    } else {
      if (dto.getEntities().getAmount() == null) dto.getEntities().setAmount("");
      if (dto.getEntities().getDate() == null) dto.getEntities().setDate("");
      if (dto.getEntities().getVendor() == null) dto.getEntities().setVendor("");
    }

    double c = dto.getConfidence();
    if (Double.isNaN(c) || c < 0.0) c = 0.0;
    if (c > 1.0) c = 1.0;
    dto.setConfidence(c);

    return dto;
  }

  private static String boundInput(String input) {
    if (input == null) return "";
    if (input.length() <= MAX_INPUT_CHARS) return input;
    // Keep the beginning, which often contains headers/vendor/date/amount.
    return input.substring(0, MAX_INPUT_CHARS);
  }

  private static String systemPrompt() {
    return """
      You are DocFlow AI. You must output ONLY valid JSON (no markdown, no prose).
      Return exactly this schema:
      {
        \"documentType\": \"invoice|email|contract|unknown\",
        \"summary\": \"string\",
        \"entities\": { \"amount\": \"string\", \"date\": \"string\", \"vendor\": \"string\" },
        \"confidence\": 0.0
      }
      Rules:
      - If a field is unknown, set it to \"\" (empty string).
      - confidence must be between 0.0 and 1.0.
      - documentType must be one of: invoice, email, contract, unknown.
      """;
  }

  private static String userPrompt(String input) {
    return "Analyze the following document text and fill the JSON schema.\n\nDOCUMENT_TEXT:\n" + input;
  }

  private static void sleep(long ms) {
    try {
      Thread.sleep(ms);
    } catch (InterruptedException ie) {
      Thread.currentThread().interrupt();
    }
  }
}
