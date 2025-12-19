package com.docflowai.dto.document;

import com.docflowai.repository.DocumentJob;
import com.docflowai.repository.JobStatus;
import java.time.Instant;

public record DocumentJobResponse(
    String id,
    String originalFileName,
    JobStatus status,
    Instant createdAt,
    String aiResultJson
) {
  public static DocumentJobResponse from(DocumentJob j) {
    return new DocumentJobResponse(
        j.getId(),
        j.getOriginalFileName(),
        j.getStatus(),
        j.getCreatedAt(),
        j.getAiResultJson()
    );
  }
}
