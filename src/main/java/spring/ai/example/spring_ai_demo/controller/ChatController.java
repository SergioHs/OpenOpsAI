package spring.ai.example.spring_ai_demo.controller;

import spring.ai.example.spring_ai_demo.service.GeminiService;
import spring.ai.example.spring_ai_demo.service.ToolService;
import spring.ai.example.spring_ai_demo.dto.ToolCall;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ChatController {
    private final GeminiService geminiService;
    private final ToolService toolService;

    public ChatController(GeminiService geminiService, ToolService toolService) {
        this.geminiService = geminiService;
        this.toolService = toolService;
    }

    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        // Detecta e executa tools baseado na mensagem do usuário
        List<ToolCall> toolCalls = toolService.detectAndExecuteTools(request.message);
        
        // Constrói contexto com resultados das tools
        String context = buildContext(request.message, toolCalls);
        
        // Chama Gemini com o contexto
        String response = geminiService.chat(context);
        
        return new ChatResponse(response, toolCalls);
    }

    private String buildContext(String userMessage, List<ToolCall> toolCalls) {
        if (toolCalls.isEmpty()) {
            return userMessage;
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("User message: ").append(userMessage).append("\n\n");
        sb.append("Available tool results:\n");
        
        for (ToolCall call : toolCalls) {
            sb.append("\nTool: ").append(call.toolName()).append("\n");
            sb.append("Input: ").append(call.toolInput()).append("\n");
            sb.append("Output:\n").append(call.toolOutput()).append("\n");
        }
        
        sb.append("\n\nBased on these tool results, provide a helpful response to the user.");
        return sb.toString();
    }

    record ChatRequest(String message) {}
    
    record ChatResponse(
        String response,
        @JsonProperty("tool_calls")
        List<ToolCall> toolCalls
    ) {}
}

