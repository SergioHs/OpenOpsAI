package spring.ai.example.spring_ai_demo.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Message {
	private String id;
	private String conversationId;
	private String role; // "user" ou "assistant"
	private String content;
	private LocalDateTime timestamp;
	private ToolCall toolCall; // se houver

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class ToolCall {
		private String toolName;
		private String input;
		private String output;
		private long executionTimeMs;
	}
}
