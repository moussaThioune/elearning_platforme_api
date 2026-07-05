package com.elearning.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity @Table(name = "code_executions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CodeExecution {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "user_id") private User user;
    @Column(columnDefinition = "TEXT") private String code;
    private String language;
    @Column(columnDefinition = "TEXT") private String output;
    @Column(columnDefinition = "TEXT") private String errorOutput;
    private boolean success;
    private Integer executionTimeMs;
    @CreationTimestamp private LocalDateTime executedAt;
}
