package com.docflowai.service;

import com.docflowai.dto.openai.AiAnalysisResultDto;
import com.docflowai.exception.NotFoundException;
import com.docflowai.repository.*;
import com.docflowai.util.FileTextExtractor;
import com.docflowai.util.TextNormalizer;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentService {

  private final List<FileTextExtractor> extractors;
  private final TextNormalizer normalizer;
  private final OpenAiService openAiService;
  private final ObjectMapper objectMapper;
  private final DocumentJobRepository jobRepo;

  public DocumentJob createJobFromUpload(String userId, MultipartFile file) {
    DocumentJob job = DocumentJob.builder()
        .userId(userId)
        .originalFileName(file.getOriginalFilename())
        .status(JobStatus.RECEIVED)
        .createdAt(Instant.now())
        .build();

    job = jobRepo.save(job);

    try {
      String extracted = extractText(file);
      job.setExtractedText(extracted);
      job.setStatus(JobStatus.EXTRACTED);
      job = jobRepo.save(job);

      AiAnalysisResultDto ai = openAiService.analyzeText(extracted);

      job.setAiResultJson(objectMapper.writeValueAsString(ai));
      job.setStatus(JobStatus.ANALYZED);
      job = jobRepo.save(job);

      log.info("Document analyzed jobId={} userId={} file={}", job.getId(), userId, job.getOriginalFileName());
      return job;

    } catch (Exception e) {
      log.warn("Document processing failed jobId={} userId={} err={}", job.getId(), userId, e.toString());
      job.setStatus(JobStatus.FAILED);
      return jobRepo.save(job);
    }
  }

  public List<DocumentJob> listJobs(String userId) {
    return jobRepo.findAllByUserIdOrderByCreatedAtDesc(userId);
  }

  public DocumentJob getJob(String userId, String jobId) {
    return jobRepo.findByIdAndUserId(jobId, userId)
        .orElseThrow(() -> new NotFoundException("Job not found"));
  }

  private String extractText(MultipartFile file) throws Exception {
    String contentType = file.getContentType();
    String filename = file.getOriginalFilename();

    FileTextExtractor extractor = extractors.stream()
        .filter(x -> x.supports(contentType, filename))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unsupported file type. Only PDF and text files are allowed."));

    String raw = extractor.extractToText(file.getInputStream());
    return normalizer.normalize(raw);
  }
}
