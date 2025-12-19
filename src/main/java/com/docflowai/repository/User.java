package com.docflowai.repository;

import java.time.Instant;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document("users")
public class User {
  @Id
  private String id;

  @Indexed(unique = true)
  private String email;

  private String passwordHash;

  private Instant createdAt;
}
