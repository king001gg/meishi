package com.delicious.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * AI Agent 配置 — 支持 OpenAI 兼容协议
 * 可接入: OpenAI / DeepSeek / 通义千问 / 硅基流动 等
 */
@Component
@ConfigurationProperties(prefix = "agent")
public class AgentConfig {

    /** 是否启用 Agent 功能 */
    private boolean enabled = true;

    /** API Key（环境变量 AGENT_API_KEY） */
    private String apiKey = "";

    /** API Base URL（OpenAI 兼容） */
    private String baseUrl = "https://api.openai.com/v1";

    /** 模型名称 */
    private String model = "gpt-4o";

    /** 最大输出 Token */
    private Integer maxTokens = 2048;

    /** 温度 (0-1) */
    private Double temperature = 0.7;

    /** 请求超时（毫秒） */
    private Integer timeout = 60000;

    /** 重试次数 */
    private Integer maxRetries = 2;

    // ─── 限流 ───
    private RateLimit rateLimit = new RateLimit();

    public static class RateLimit {
        /** 游客每分钟最大请求 */
        private int guestPerMinute = 10;
        /** 登录用户每分钟最大请求 */
        private int userPerMinute = 30;
        /** 最大消息长度 */
        private int maxMessageLength = 2000;
        /** 最大对话历史轮数 */
        private int maxHistoryTurns = 20;

        public int getGuestPerMinute() { return guestPerMinute; }
        public void setGuestPerMinute(int guestPerMinute) { this.guestPerMinute = guestPerMinute; }
        public int getUserPerMinute() { return userPerMinute; }
        public void setUserPerMinute(int userPerMinute) { this.userPerMinute = userPerMinute; }
        public int getMaxMessageLength() { return maxMessageLength; }
        public void setMaxMessageLength(int maxMessageLength) { this.maxMessageLength = maxMessageLength; }
        public int getMaxHistoryTurns() { return maxHistoryTurns; }
        public void setMaxHistoryTurns(int maxHistoryTurns) { this.maxHistoryTurns = maxHistoryTurns; }
    }

    // ─── getters / setters ───
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public Integer getMaxTokens() { return maxTokens; }
    public void setMaxTokens(Integer maxTokens) { this.maxTokens = maxTokens; }
    public Double getTemperature() { return temperature; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }
    public Integer getTimeout() { return timeout; }
    public void setTimeout(Integer timeout) { this.timeout = timeout; }
    public Integer getMaxRetries() { return maxRetries; }
    public void setMaxRetries(Integer maxRetries) { this.maxRetries = maxRetries; }
    public RateLimit getRateLimit() { return rateLimit; }
    public void setRateLimit(RateLimit rateLimit) { this.rateLimit = rateLimit; }
}
