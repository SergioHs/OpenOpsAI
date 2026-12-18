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
public class RepositoryChatResponse {
	private String response;
	private String owner;
	private String repository;
	private List<RepositoryContext> context;
	private LocalDateTime timestamp;
	
	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class RepositoryContext {
		private String type;
		private String title;
		private String content;
		private String path;
		private String author;
		private String url;
	}
}
