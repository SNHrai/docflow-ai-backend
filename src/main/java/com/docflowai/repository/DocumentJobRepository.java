package com.docflowai.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DocumentJobRepository extends MongoRepository<DocumentJob, String> {
  List<DocumentJob> findAllByUserIdOrderByCreatedAtDesc(String userId);
  Optional<DocumentJob> findByIdAndUserId(String id, String userId);
}
