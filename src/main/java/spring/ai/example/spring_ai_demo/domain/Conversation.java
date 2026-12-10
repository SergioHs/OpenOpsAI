package spring.ai.example.spring_ai_demo.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Conversation {
	private String id;
	private String title;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
	@Builder.Default
	private List<Message> messages = new ArrayList<>();
	private int toolCallCount;
}
