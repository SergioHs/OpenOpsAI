package spring.ai.example.spring_ai_demo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "execution_step", schema = "openops", indexes = {
    @Index(name = "idx_execution_step_execution_id", columnList = "execution_id"),
    @Index(name = "idx_execution_step_number", columnList = "execution_id, step_number")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExecutionStep {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID executionId;

    @Column(nullable = false)
    private Integer stepNumber;

    private String toolName;

    @Column(columnDefinition = "jsonb")
    private String input;

    @Column(columnDefinition = "jsonb")
    private String output;

    private String errorMessage;

    private Long durationMs;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
