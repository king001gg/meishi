package com.delicious.dto;

import java.util.List;

/**
 * AI 聊天请求
 */
public class AgentChatRequest {

    /** 用户消息 */
    private String message;

    /** 对话模式: chat / recipe / ask */
    private String mode;

    /** 会话 ID（用于多轮对话） */
    private String sessionId;

    /** 对话历史（最近几轮） */
    private List<HistoryMessage> history;

    /** 附加上下文（如菜谱 ID，用于 ask 模式） */
    private Long contextId;

    public static class HistoryMessage {
        private String role;    // user / assistant
        private String content;

        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public List<HistoryMessage> getHistory() { return history; }
    public void setHistory(List<HistoryMessage> history) { this.history = history; }
    public Long getContextId() { return contextId; }
    public void setContextId(Long contextId) { this.contextId = contextId; }
}
