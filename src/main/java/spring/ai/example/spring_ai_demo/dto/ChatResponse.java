package spring.ai.example.spring_ai_demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponse {
	private String messageId;
	private String conversationId;
	private String content;
	private List<ToolCallLog> toolCalls;
	private LocalDateTime timestamp;
}
