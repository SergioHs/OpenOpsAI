package spring.ai.example.spring_ai_demo.controller;

import spring.ai.example.spring_ai_demo.service.OpenAIService;
import spring.ai.example.spring_ai_demo.service.ToolService;
import spring.ai.example.spring_ai_demo.dto.ToolCall;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ChatController {
    private final OpenAIService openaiService;
    private final ToolService toolService;

    public ChatController(OpenAIService openaiService, ToolService toolService) {
        this.openaiService = openaiService;
        this.toolService = toolService;
    }

    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        // Permite especificar modelo, senão usa o default
        if (request.model != null && !request.model.isEmpty()) {
            openaiService.setModel(request.model);
        }
        
        // Detecta e executa tools baseado na mensagem do usuário
        List<ToolCall> toolCalls = toolService.detectAndExecuteTools(request.message);
        
        // Constrói contexto com resultados das tools
        String context = buildContext(request.message, toolCalls);
        
        // Chama OpenAI com o contexto
        String response = openaiService.chat(context);
        
        return new ChatResponse(response, toolCalls);
    }

    @GetMapping("/models")
    public ModelsResponse listModels() {
        return new ModelsResponse(new String[]{
            "gpt-4o",
            "gpt-4o-mini",
            "gpt-4-turbo",
            "gpt-4",
            "gpt-3.5-turbo"
        });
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

    record ChatRequest(String message, String model) {}
    
    record ChatResponse(
        String response,
        @JsonProperty("tool_calls")
        List<ToolCall> toolCalls
    ) {}
    
    record ModelsResponse(String[] models) {}
}

