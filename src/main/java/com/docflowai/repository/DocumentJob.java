package com.docflowai.repository;

import java.time.Instant;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document("document_jobs")
public class DocumentJob {
  @Id
  private String id;

  private String userId;

  private String originalFileName;

  /**
   * Stored for support/debugging. In production consider truncation/encryption and/or storing in object storage.
   */
  private String extractedText;

  /** Raw JSON string of the AI result (schema-owned by backend). */
  private String aiResultJson;

  private JobStatus status;

  private Instant createdAt;
}
