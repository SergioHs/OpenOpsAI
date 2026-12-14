package spring.ai.example.spring_ai_demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import spring.ai.example.spring_ai_demo.entity.ExecutionStep;
import java.util.List;
import java.util.UUID;

@Repository
public interface ExecutionStepRepository extends JpaRepository<ExecutionStep, UUID> {
    List<ExecutionStep> findByExecutionIdOrderByStepNumber(UUID executionId);
    List<ExecutionStep> findByExecutionIdAndToolName(UUID executionId, String toolName);
}
