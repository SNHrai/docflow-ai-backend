package com.docflowai.dto.openai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class AiEntitiesDto {
  private String amount;
  private String date;
  private String vendor;
}
