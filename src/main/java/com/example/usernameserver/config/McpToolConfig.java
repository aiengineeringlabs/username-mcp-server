package com.example.usernameserver.config;

import com.example.usernameserver.service.UsernameToolService;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers all @Tool-annotated methods from UsernameToolService
 * as MCP-exposed tool callbacks.
 */
@Configuration
public class McpToolConfig {

    @Bean
    public ToolCallbackProvider usernameTools(UsernameToolService toolService) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(toolService)
                .build();
    }
}
