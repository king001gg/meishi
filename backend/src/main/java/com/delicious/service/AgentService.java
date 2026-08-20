package com.delicious.service;

import com.delicious.dto.AgentChatRequest;
import com.delicious.dto.AgentRecipeGenRequest;
import com.delicious.entity.ChatHistory;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

/**
 * AI Agent 服务接口
 */
public interface AgentService {

    /**
     * 流式聊天（公开访问）
     */
    SseEmitter streamChat(AgentChatRequest request, Long userId, String clientIp);

    /**
     * 流式菜谱生成（需登录）
     */
    SseEmitter streamRecipeGen(AgentRecipeGenRequest request, Long userId, String clientIp);

    /**
     * 根据 sessionId 获取对话历史
     */
    List<ChatHistory> getHistory(String sessionId, Long userId, int limit);
}
