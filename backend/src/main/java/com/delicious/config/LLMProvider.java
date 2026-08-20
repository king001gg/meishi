package com.delicious.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * LLM Provider — 支持 OpenAI/DeepSeek/通义千问/硅基流动 等兼容接口
 */
@Component
public class LLMProvider {

    private static final Logger log = LoggerFactory.getLogger(LLMProvider.class);

    @Autowired
    private AgentConfig agentConfig;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private volatile WebClient client;

    /** 流式调用 LLM，返回每个 token 的文本内容 */
    public Flux<String> streamChat(List<Map<String, String>> messages) {
        Map<String, Object> body = Map.of(
                "model", agentConfig.getModel(),
                "messages", messages,
                "max_tokens", agentConfig.getMaxTokens(),
                "temperature", agentConfig.getTemperature(),
                "stream", true
        );

        return getClient().post()
                .uri("/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchangeToFlux(r -> r.bodyToFlux(String.class))
                .doOnError(e -> log.error("LLM stream error", e))
                .filter(line -> line != null && !line.isBlank() && !"[DONE]".equals(line.trim()))
                .handle((line, sink) -> {
                    String content = extractContent(line);
                    if (content != null && !content.isEmpty()) {
                        sink.next(content);
                    }
                });
    }

    /** 非流式调用 LLM */
    public String chatSync(List<Map<String, String>> messages) {
        Map<String, Object> body = Map.of(
                "model", agentConfig.getModel(),
                "messages", messages,
                "max_tokens", agentConfig.getMaxTokens(),
                "temperature", agentConfig.getTemperature(),
                "stream", false
        );
        try {
            String resp = getClient().post()
                    .uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block(Duration.ofSeconds(30));
            return objectMapper.readTree(resp).path("choices").get(0).path("message").path("content").asText();
        } catch (Exception e) {
            log.error("LLM sync error", e);
            throw new RuntimeException("AI 服务调用失败: " + e.getMessage());
        }
    }

    private String extractContent(String data) {
        try {
            JsonNode choices = objectMapper.readTree(data).path("choices");
            if (choices.isEmpty()) return null;
            JsonNode delta = choices.get(0).path("delta");
            JsonNode content = delta.path("content");
            return (content.isNull() || content.asText().isEmpty()) ? null : content.asText();
        } catch (Exception e) {
            return null;
        }
    }

    private WebClient getClient() {
        if (this.client == null) {
            synchronized (this) {
                if (this.client == null) {
                    HttpClient httpClient = HttpClient.create()
                            .responseTimeout(Duration.ofMillis(agentConfig.getTimeout()));
                    this.client = WebClient.builder()
                            .baseUrl(agentConfig.getBaseUrl())
                            .defaultHeader("Authorization", "Bearer " + agentConfig.getApiKey())
                            .clientConnector(new ReactorClientHttpConnector(httpClient))
                            .build();
                }
            }
        }
        return this.client;
    }
}
