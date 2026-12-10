package spring.ai.example.spring_ai_demo.service;

import org.springframework.stereotype.Service;
import spring.ai.example.spring_ai_demo.dto.ToolCallLog;

import java.time.LocalDateTime;

/**
 * Simulação de Tools para demonstrar Tool Calling.
 * Em produção, estes seriam MCP servers reais.
 */
@Service
public class ToolSimulationService {

	/**
	 * Tool: Fetch Repository Info
	 * Simula uma chamada ao GitHub MCP para obter informações de repositório
	 */
	public ToolCallLog fetchRepositoryInfo(String repoName) {
		long startTime = System.currentTimeMillis();
		String output = "{\n" +
				"  \"name\": \"" + repoName + "\",\n" +
				"  \"owner\": \"example-org\",\n" +
				"  \"url\": \"https://github.com/example-org/" + repoName + "\",\n" +
				"  \"description\": \"Example repository for demonstration\",\n" +
				"  \"stars\": 1250,\n" +
				"  \"forks\": 340,\n" +
				"  \"language\": \"Java\",\n" +
				"  \"lastUpdated\": \"2026-12-10T15:30:00Z\"\n" +
				"}";

		return ToolCallLog.builder()
				.toolName("RepositoryTool")
				.input("{\"repository\": \"" + repoName + "\"}")
				.output(output)
				.executionTimeMs(System.currentTimeMillis() - startTime)
				.timestamp(LocalDateTime.now())
				.build();
	}

	/**
	 * Tool: Get Latest Commits
	 * Simula uma chamada ao Git MCP para obter commits recentes
	 */
	public ToolCallLog getLatestCommits(String repoName, int count) {
		long startTime = System.currentTimeMillis();
		StringBuilder commits = new StringBuilder("[");
		for (int i = 1; i <= count; i++) {
			if (i > 1) commits.append(",");
			commits.append("{\n")
					.append("  \"sha\": \"abc").append(i).append("1234567890\",\n")
					.append("  \"author\": \"dev").append(i).append("\",\n")
					.append("  \"message\": \"Fix: Bug in module ").append(i).append("\",\n")
					.append("  \"date\": \"2026-12-0").append(i).append("T10:00:00Z\"\n")
					.append("}");
		}
		commits.append("]");

		return ToolCallLog.builder()
				.toolName("GitTool")
				.input("{\"repository\": \"" + repoName + "\", \"count\": " + count + "}")
				.output(commits.toString())
				.executionTimeMs(System.currentTimeMillis() - startTime)
				.timestamp(LocalDateTime.now())
				.build();
	}

	/**
	 * Tool: Read File Content
	 * Simula uma chamada ao Filesystem MCP para ler arquivo
	 */
	public ToolCallLog readFile(String filePath) {
		long startTime = System.currentTimeMillis();
		String output = "package com.example;\n\n" +
				"public class Example {\n" +
				"  public static void main(String[] args) {\n" +
				"    System.out.println(\"File: " + filePath + "\");\n" +
				"  }\n" +
				"}";

		return ToolCallLog.builder()
				.toolName("FileSystemTool")
				.input("{\"path\": \"" + filePath + "\"}")
				.output(output)
				.executionTimeMs(System.currentTimeMillis() - startTime)
				.timestamp(LocalDateTime.now())
				.build();
	}

	/**
	 * Tool: Search Code
	 * Simula uma chamada ao GitHub MCP para buscar código
	 */
	public ToolCallLog searchCode(String query, String language) {
		long startTime = System.currentTimeMillis();
		String output = "Found 42 results for \"" + query + "\" in " + language + ":\n" +
				"1. File: src/main/java/com/example/Service.java (line 23)\n" +
				"2. File: src/test/java/com/example/ServiceTest.java (line 45)\n" +
				"3. File: src/main/java/com/example/Controller.java (line 67)\n" +
				"... and 39 more results";

		return ToolCallLog.builder()
				.toolName("CodeSearchTool")
				.input("{\"query\": \"" + query + "\", \"language\": \"" + language + "\"}")
				.output(output)
				.executionTimeMs(System.currentTimeMillis() - startTime)
				.timestamp(LocalDateTime.now())
				.build();
	}

	/**
	 * Tool: Analyze Code Quality
	 * Simula uma análise de qualidade de código
	 */
	public ToolCallLog analyzeCodeQuality(String filePath) {
		long startTime = System.currentTimeMillis();
		String output = "Code Quality Analysis for file:\n" +
				"- Maintainability Index: 78/100\n" +
				"- Cyclomatic Complexity: 3 (acceptable)\n" +
				"- Lines of Code: 245\n" +
				"- Technical Debt: 2.5 days\n" +
				"- Issues Found:\n" +
				"  * 1 Major: Unused variable at line 42\n" +
				"  * 3 Minor: Code style inconsistencies\n" +
				"- Duplicated Code: 0%";

		return ToolCallLog.builder()
				.toolName("CodeQualityTool")
				.input("{\"file\": \"" + filePath + "\"}")
				.output(output)
				.executionTimeMs(System.currentTimeMillis() - startTime)
				.timestamp(LocalDateTime.now())
				.build();
	}

	/**
	 * Tool: Fetch Documentation
	 * Simula uma chamada ao Fetch MCP para obter documentação
	 */
	public ToolCallLog fetchDocumentation(String docUrl) {
		long startTime = System.currentTimeMillis();
		String output = "Documentation from: " + docUrl + "\n\n" +
				"## API Documentation\n" +
				"### GET /api/users\n" +
				"Returns a list of all users.\n\n" +
				"Parameters:\n" +
				"- limit: int (default: 10)\n" +
				"- offset: int (default: 0)\n\n" +
				"Response (200 OK):\n" +
				"{\n" +
				"  \"users\": [...],\n" +
				"  \"total\": 150,\n" +
				"  \"page\": 1\n" +
				"}";

		return ToolCallLog.builder()
				.toolName("FetchTool")
				.input("{\"url\": \"" + docUrl + "\"}")
				.output(output)
				.executionTimeMs(System.currentTimeMillis() - startTime)
				.timestamp(LocalDateTime.now())
				.build();
	}

	/**
	 * Tool: Analyze Dependencies
	 * Simula uma análise de dependências do projeto
	 */
	public ToolCallLog analyzeDependencies(String projectPath) {
		long startTime = System.currentTimeMillis();
		String output = "Dependency Analysis:\n\n" +
				"Total Dependencies: 42\n" +
				"- Direct: 15\n" +
				"- Transitive: 27\n\n" +
				"Outdated Dependencies (11):\n" +
				"- spring-boot: 4.2.0 -> 4.3.0 (available)\n" +
				"- spring-ai: 2.1.0 -> 2.1.1 (available)\n" +
				"- lombok: 1.18.30 -> 1.18.32 (available)\n\n" +
				"Security Issues:\n" +
				"- 1 Critical vulnerability in log4j (not in use)\n" +
				"- 2 High vulnerabilities in jackson-databind\n\n" +
				"License Compatibility: OK (All OSS-compatible)";

		return ToolCallLog.builder()
				.toolName("DependencyTool")
				.input("{\"project\": \"" + projectPath + "\"}")
				.output(output)
				.executionTimeMs(System.currentTimeMillis() - startTime)
				.timestamp(LocalDateTime.now())
				.build();
	}
}
