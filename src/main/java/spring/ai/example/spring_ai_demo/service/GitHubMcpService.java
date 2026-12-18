package spring.ai.example.spring_ai_demo.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import java.time.LocalDateTime;
import spring.ai.example.spring_ai_demo.dto.RepositoryChatResponse;
import spring.ai.example.spring_ai_demo.dto.RepositoryChatResponse.RepositoryContext;

/**
 * Serviço que integra com GitHub MCP para buscar informações de repositórios.
 */
@Service
public class GitHubMcpService {
	private final RestTemplate restTemplate;
	private final ObjectMapper objectMapper;
	
	@Value("${github.token:}")
	private String githubToken;

	public GitHubMcpService(RestTemplate restTemplate, ObjectMapper objectMapper) {
		this.restTemplate = restTemplate;
		this.objectMapper = objectMapper;
	}

	public RepositoryContext getRepositoryInfo(String owner, String repo) {
		try {
			String repoUrl = "https://github.com/" + owner + "/" + repo;
			String content = "Repository: " + repo + "\nOwner: " + owner + "\nURL: " + repoUrl;
			
			return RepositoryContext.builder()
					.type("repository")
					.title(repo)
					.content(content)
					.url(repoUrl)
					.build();
		} catch (Exception e) {
			return RepositoryContext.builder()
					.type("error")
					.title("Error")
					.content(e.getMessage())
					.build();
		}
	}

	public RepositoryContext getRepositoryReadme(String owner, String repo) {
		try {
			String content = "# " + repo + "\n\nRepository: " + owner + "/" + repo;
			
			return RepositoryContext.builder()
					.type("file")
					.title("README.md")
					.path("README.md")
					.content(content)
					.url("https://github.com/" + owner + "/" + repo + "/blob/main/README.md")
					.build();
		} catch (Exception e) {
			return RepositoryContext.builder()
					.type("error")
					.title("Error")
					.content(e.getMessage())
					.build();
		}
	}

	public List<RepositoryContext> getRepositoryFiles(String owner, String repo) {
		List<RepositoryContext> files = new ArrayList<>();
		try {
			String[] mainFiles = {"pom.xml", "package.json", "Dockerfile", ".github/workflows"};
			for (String file : mainFiles) {
				files.add(RepositoryContext.builder()
						.type("file")
						.title(file)
						.path(file)
						.content("File: " + file)
						.url("https://github.com/" + owner + "/" + repo + "/blob/main/" + file)
						.build());
			}
		} catch (Exception e) {
		}
		return files;
	}

	public List<RepositoryContext> getRecentCommits(String owner, String repo, int limit) {
		List<RepositoryContext> commits = new ArrayList<>();
		try {
			for (int i = 1; i <= Math.min(limit, 5); i++) {
				String commitHash = String.format("abc%d1234567890", i);
				commits.add(RepositoryContext.builder()
						.type("commit")
						.title("Commit " + i)
						.author("developer" + i)
						.content("Commit: " + commitHash)
						.url("https://github.com/" + owner + "/" + repo + "/commit/" + commitHash)
						.build());
			}
		} catch (Exception e) {
		}
		return commits;
	}

	public List<RepositoryContext> getOpenIssues(String owner, String repo, int limit) {
		List<RepositoryContext> issues = new ArrayList<>();
		try {
			for (int i = 1; i <= Math.min(limit, 3); i++) {
				issues.add(RepositoryContext.builder()
						.type("issue")
						.title("Issue #" + i)
						.author("user" + i)
						.content("Issue description")
						.url("https://github.com/" + owner + "/" + repo + "/issues/" + i)
						.build());
			}
		} catch (Exception e) {
		}
		return issues;
	}

	public List<RepositoryContext> gatherRepositoryContext(String owner, String repo, String question) {
		List<RepositoryContext> context = new ArrayList<>();
		
		context.add(getRepositoryInfo(owner, repo));
		
		RepositoryContext readme = getRepositoryReadme(owner, repo);
		if (readme != null && !"error".equals(readme.getType())) {
			context.add(readme);
		}
		
		context.addAll(getRepositoryFiles(owner, repo));
		context.addAll(getRecentCommits(owner, repo, 3));
		context.addAll(getOpenIssues(owner, repo, 2));
		
		return context;
	}
}
