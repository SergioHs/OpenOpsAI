package spring.ai.example.spring_ai_demo.service;

import org.springframework.stereotype.Service;
import spring.ai.example.spring_ai_demo.dto.ToolCall;

import java.time.Instant;
import java.util.*;

@Service
public class ToolService {

    public ToolCall executeRepositoryTool(String repoName) {
        long start = System.currentTimeMillis();
        String output = String.format("""
            Repository: %s
            Status: Active
            Language: Java
            Stars: 1,250
            Last Commit: 2 hours ago
            Issues Open: 12
            Pull Requests: 5
            """, repoName);
        long elapsed = System.currentTimeMillis() - start;
        
        return new ToolCall("repository_info", repoName, output, elapsed, Instant.now());
    }

    public ToolCall executeGitTool(String command) {
        long start = System.currentTimeMillis();
        String output = switch (command.toLowerCase()) {
            case "log" -> """
                commit a1b2c3d4e5f6 - Fix: resolve memory leak in cache
                Author: dev@company.com
                Date: 2024-01-10 14:32:00
                
                commit f9e8d7c6b5a4 - Feature: add tool calling support
                Author: dev@company.com
                Date: 2024-01-09 09:15:00""";
                
            case "status" -> """
                On branch main
                Your branch is up to date with 'origin/main'.
                Working tree clean""";
                
            default -> "Git command: " + command + " executed successfully";
        };
        long elapsed = System.currentTimeMillis() - start;
        
        return new ToolCall("git_command", command, output, elapsed, Instant.now());
    }

    public ToolCall executeFileSystemTool(String filePath) {
        long start = System.currentTimeMillis();
        String output = switch (filePath.toLowerCase()) {
            case "pom.xml" -> """
                <?xml version="1.0"?>
                <project>
                  <modelVersion>4.0.0</modelVersion>
                  <groupId>spring.ai.example</groupId>
                  <artifactId>spring-ai-demo</artifactId>
                  <version>0.0.1-SNAPSHOT</version>
                  ...
                </project>""";
                
            case "readme.md" -> """
                # OpenOps AI Demo
                
                Agentic Operations Assistant with Tool Calling
                
                ## Setup
                - Java 21+
                - Spring Boot 3.3.0
                - Google Gemini API Key
                
                ## Running
                ```bash
                export GOOGLE_API_KEY=your-key
                mvn spring-boot:run
                ```""";
                
            default -> "File: " + filePath + " (size: 2.4 KB, modified: 2 hours ago)";
        };
        long elapsed = System.currentTimeMillis() - start;
        
        return new ToolCall("filesystem_read", filePath, output, elapsed, Instant.now());
    }

    public ToolCall executeCodeSearchTool(String query) {
        long start = System.currentTimeMillis();
        String output = String.format("""
            Query: %s
            
            Results (5 matches):
            1. GeminiService.java - ChatClient based chat(String message)
            2. ChatController.java - @PostMapping("/api/chat")
            3. ToolService.java:5 - public ToolCall execute...()
            4. application.properties - Spring AI Gemini configuration
            5. ChatController.java - response and tool call DTO
            
            Search completed in 125ms
            """, query);
        long elapsed = System.currentTimeMillis() - start;
        
        return new ToolCall("code_search", query, output, elapsed, Instant.now());
    }

    public ToolCall executeDependencyAnalyzer(String projectPath) {
        long start = System.currentTimeMillis();
        String output = String.format("""
            Project: %s
            
            Dependencies:
            - spring-boot-starter-web:3.5.14 ✓
            - spring-ai-starter-model-google-genai:1.1.5 ✓
            - lombok:1.18.30 ✓
            - jackson-databind:2.17.0 ✓
            
            Vulnerabilities: 0
            Outdated: 1
            - Dependency versions shown here are simulated
            
            Total: 3 dependencies, 23 transitive
            """, projectPath);
        long elapsed = System.currentTimeMillis() - start;
        
        return new ToolCall("dependency_analyzer", projectPath, output, elapsed, Instant.now());
    }

    public List<ToolCall> detectAndExecuteTools(String userMessage) {
        List<ToolCall> calls = new ArrayList<>();
        
        if (userMessage.toLowerCase().contains("repositório") || 
            userMessage.toLowerCase().contains("repository")) {
            calls.add(executeRepositoryTool("spring-ai-demo"));
        }
        
        if (userMessage.toLowerCase().contains("git") || 
            userMessage.toLowerCase().contains("commit")) {
            calls.add(executeGitTool("log"));
        }
        
        if (userMessage.toLowerCase().contains("arquivo") || 
            userMessage.toLowerCase().contains("file")) {
            calls.add(executeFileSystemTool("pom.xml"));
        }
        
        if (userMessage.toLowerCase().contains("código") || 
            userMessage.toLowerCase().contains("search") ||
            userMessage.toLowerCase().contains("buscar")) {
            calls.add(executeCodeSearchTool(userMessage));
        }
        
        if (userMessage.toLowerCase().contains("dependência") || 
            userMessage.toLowerCase().contains("dependency")) {
            calls.add(executeDependencyAnalyzer("."));
        }
        
        return calls;
    }
}
