package spring.ai.example.spring_ai_demo.dto;

import java.time.Instant;
import com.fasterxml.jackson.annotation.JsonProperty;

public record ToolCall(
    @JsonProperty("tool_name")
    String toolName,
    
    @JsonProperty("tool_input")
    String toolInput,
    
    @JsonProperty("tool_output")
    String toolOutput,
    
    @JsonProperty("execution_time_ms")
    Long executionTimeMs,
    
    @JsonProperty("timestamp")
    Instant timestamp
) {}
