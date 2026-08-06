package com.meishi.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

/**
 * LLM Provider — 支持 OpenAI 兼容接口
 * 可接入: OpenAI / DeepSeek / 通义千问 / 硅基流动 等
 */
@Component
public class LLMProvider {

    private static final Logger log = LoggerFactory.getLogger(LLMProvider.class);

    @Autowired
    private AgentConfig agentConfig;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private WebClient client;

    /**
     * 流式调用 LLM，返回每个 token 的文本内容
     *
     * @param messages   消息列表 [{role, content}, ...]
     * @return Flux<String> 流式 token
     */
    public Flux<String> streamChat(List<Map<String, String>> messages) {
        WebClient c = getClient();

        Map<String, Object> body = Map.of(
                "model", agentConfig.getModel(),
                "messages", messages,
                "max_tokens", agentConfig.getMaxTokens(),
                "temperature", agentConfig.getTemperature(),
                "stream", true
        );

        return c.post()
                .uri("/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToFlux(String.class)
                .filter(line -> line != null && !line.isEmpty())
                .filter(line -> line.startsWith("data: "))
                .map(line -> line.substring(6))  // 去掉 "data: " 前缀
                .filter(data -> !"[DONE]".equals(data.trim()))
                .map(this::extractContent)
                .filter(content -> content != null && !content.isEmpty());
    }

    /**
     * 非流式调用 LLM，返回完整响应文本
     */
    public String chatSync(List<Map<String, String>> messages) {
        WebClient c = getClient();

        Map<String, Object> body = Map.of(
                "model", agentConfig.getModel(),
                "messages", messages,
                "max_tokens", agentConfig.getMaxTokens(),
                "temperature", agentConfig.getTemperature(),
                "stream", false
        );

        try {
            String response = c.post()
                    .uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = objectMapper.readTree(response);
            return root.path("choices").get(0).path("message").path("content").asText();
        } catch (Exception e) {
            log.error("LLM sync call failed", e);
            throw new RuntimeException("AI 服务调用失败: " + e.getMessage());
        }
    }

    /** 从 SSE 数据行中提取 content */
    private String extractContent(String data) {
        try {
            JsonNode root = objectMapper.readTree(data);
            JsonNode choices = root.path("choices");
            if (choices.isEmpty()) return null;
            JsonNode delta = choices.get(0).path("delta");
            JsonNode content = delta.path("content");
            return content.isNull() ? null : content.asText();
        } catch (Exception e) {
            return null;
        }
    }

    private WebClient getClient() {
        if (this.client == null) {
            this.client = WebClient.builder()
                    .baseUrl(agentConfig.getBaseUrl())
                    .defaultHeader("Authorization", "Bearer " + agentConfig.getApiKey())
                    .defaultHeader("Content-Type", "application/json")
                    .build();
        }
        return this.client;
    }
}
