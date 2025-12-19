package com.docflowai.controller;

import com.docflowai.dto.document.DocumentJobResponse;
import com.docflowai.dto.document.UploadResponse;
import com.docflowai.repository.DocumentJob;
import com.docflowai.security.DocFlowPrincipal;
import com.docflowai.service.DocumentService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

  private final DocumentService documentService;

  @PostMapping("/upload")
  public UploadResponse upload(@RequestParam("file") MultipartFile file, Authentication auth) {
    if (file == null || file.isEmpty()) {
      throw new IllegalArgumentException("File is required");
    }
    String userId = ((DocFlowPrincipal) auth.getPrincipal()).userId();
    DocumentJob job = documentService.createJobFromUpload(userId, file);
    return new UploadResponse(job.getId(), job.getStatus().name());
  }

  @GetMapping("/jobs")
  public List<DocumentJobResponse> list(Authentication auth) {
    String userId = ((DocFlowPrincipal) auth.getPrincipal()).userId();
    return documentService.listJobs(userId).stream().map(DocumentJobResponse::from).toList();
  }

  @GetMapping("/jobs/{id}")
  public DocumentJobResponse get(@PathVariable String id, Authentication auth) {
    String userId = ((DocFlowPrincipal) auth.getPrincipal()).userId();
    return DocumentJobResponse.from(documentService.getJob(userId, id));
  }
}
