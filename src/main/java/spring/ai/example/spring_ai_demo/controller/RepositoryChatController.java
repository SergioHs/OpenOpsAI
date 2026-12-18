package spring.ai.example.spring_ai_demo.controller;

import spring.ai.example.spring_ai_demo.service.OpenAIService;
import spring.ai.example.spring_ai_demo.service.GitHubMcpService;
import spring.ai.example.spring_ai_demo.dto.RepositoryChatRequest;
import spring.ai.example.spring_ai_demo.dto.RepositoryChatResponse;
import spring.ai.example.spring_ai_demo.dto.RepositoryChatResponse.RepositoryContext;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/repository-chat")
public class RepositoryChatController {
	private final OpenAIService openaiService;
	private final GitHubMcpService githubMcpService;

	public RepositoryChatController(OpenAIService openaiService, GitHubMcpService githubMcpService) {
		this.openaiService = openaiService;
		this.githubMcpService = githubMcpService;
	}

	@PostMapping("/ask")
	public RepositoryChatResponse askRepositoryQuestion(@RequestBody RepositoryChatRequest request) {
		if (request.getOwner() == null || request.getOwner().isEmpty()) {
			throw new IllegalArgumentException("Owner is required");
		}
		if (request.getRepository() == null || request.getRepository().isEmpty()) {
			throw new IllegalArgumentException("Repository is required");
		}
		if (request.getQuestion() == null || request.getQuestion().isEmpty()) {
			throw new IllegalArgumentException("Question is required");
		}

		if (request.getModel() != null && !request.getModel().isEmpty()) {
			openaiService.setModel(request.getModel());
		}

		List<RepositoryContext> context = githubMcpService.gatherRepositoryContext(
			request.getOwner(),
			request.getRepository(),
			request.getQuestion()
		);

		String prompt = buildPrompt(request.getQuestion(), request.getOwner(), request.getRepository(), context);
		String response = openaiService.chat(prompt);

		return RepositoryChatResponse.builder()
			.response(response)
			.owner(request.getOwner())
			.repository(request.getRepository())
			.context(context)
			.timestamp(LocalDateTime.now())
			.build();
	}

	@GetMapping("/info/{owner}/{repo}")
	public RepositoryChatResponse getRepositoryInfo(
		@PathVariable String owner,
		@PathVariable String repo
	) {
		List<RepositoryContext> context = githubMcpService.gatherRepositoryContext(owner, repo, "general information");

		StringBuilder infoBuilder = new StringBuilder();
		infoBuilder.append("Repository Information for ").append(owner).append("/").append(repo).append(":\n\n");
		for (RepositoryContext ctx : context) {
			if ("repository".equals(ctx.getType())) {
				infoBuilder.append(ctx.getContent()).append("\n");
			}
		}

		return RepositoryChatResponse.builder()
			.response(infoBuilder.toString())
			.owner(owner)
			.repository(repo)
			.context(context)
			.timestamp(LocalDateTime.now())
			.build();
	}

	private String buildPrompt(String question, String owner, String repo, List<RepositoryContext> context) {
		StringBuilder sb = new StringBuilder();
		sb.append("You are a helpful assistant answering questions about GitHub repositories.\n\n");
		sb.append("Repository: ").append(owner).append("/").append(repo).append("\n");
		sb.append("Question: ").append(question).append("\n\n");
		sb.append("Context from the repository:\n");
		sb.append("=".repeat(50)).append("\n");

		for (RepositoryContext ctx : context) {
			if (!"error".equals(ctx.getType())) {
				sb.append("\n[").append(ctx.getType().toUpperCase()).append("] ").append(ctx.getTitle()).append("\n");
				sb.append(ctx.getContent()).append("\n");
				if (ctx.getPath() != null) {
					sb.append("Path: ").append(ctx.getPath()).append("\n");
				}
				if (ctx.getAuthor() != null) {
					sb.append("Author: ").append(ctx.getAuthor()).append("\n");
				}
				if (ctx.getUrl() != null) {
					sb.append("URL: ").append(ctx.getUrl()).append("\n");
				}
			}
		}

		sb.append("\n").append("=".repeat(50)).append("\n");
		sb.append("Based on the context above, please provide a helpful answer to the question.");

		return sb.toString();
	}
}
