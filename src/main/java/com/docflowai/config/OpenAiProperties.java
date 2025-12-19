package com.docflowai.config;

import jakarta.validation.constraints.*;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "docflow.openai")
public record OpenAiProperties(
    @NotBlank String apiKey,
    @NotBlank String baseUrl,
    @NotBlank String model,
    @Min(1) int timeoutSeconds,
    @Min(1) int maxRetries,
    @DecimalMin("0.0") @DecimalMax("2.0") double temperature
) {}
