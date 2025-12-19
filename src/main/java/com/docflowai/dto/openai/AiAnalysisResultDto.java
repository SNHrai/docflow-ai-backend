package com.docflowai.dto.openai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class AiAnalysisResultDto {
  @NotBlank
  private String documentType; // invoice | email | contract | unknown

  @NotBlank
  private String summary;

  @NotNull
  private AiEntitiesDto entities;

  @DecimalMin("0.0")
  @DecimalMax("1.0")
  private double confidence;
}
