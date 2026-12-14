package spring.ai.example.spring_ai_demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import spring.ai.example.spring_ai_demo.entity.Execution;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface ExecutionRepository extends JpaRepository<Execution, UUID> {
    List<Execution> findByStatusOrderByCreatedAtDesc(String status);
    List<Execution> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime start, LocalDateTime end);
    List<Execution> findByNameOrderByCreatedAtDesc(String name);
}
