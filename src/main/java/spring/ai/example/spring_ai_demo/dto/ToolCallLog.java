package spring.ai.example.spring_ai_demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ToolCallLog {
	private String toolName;
	private String input;
	private String output;
	private long executionTimeMs;
	private LocalDateTime timestamp;
}
