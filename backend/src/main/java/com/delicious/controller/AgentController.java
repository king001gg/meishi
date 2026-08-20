package com.delicious.controller;

import com.delicious.common.BusinessException;
import com.delicious.common.Result;
import com.delicious.config.AgentConfig;
import com.delicious.config.JwtInterceptor;
import com.delicious.dto.AgentChatRequest;
import com.delicious.dto.AgentRecipeGenRequest;
import com.delicious.entity.ChatHistory;
import com.delicious.service.AgentService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

/**
 * AI Agent 控制器 — 聊天 / 菜谱生成 / 对话历史
 */
@RestController
@RequestMapping("/api/agent")
public class AgentController {

    @Autowired
    private AgentService agentService;

    @Autowired
    private AgentConfig agentConfig;

    /**
     * AI 聊天（SSE 流式，公开访问）
     */
    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chat(@RequestBody AgentChatRequest request, HttpServletRequest httpReq) {
        if (!agentConfig.isEnabled()) {
            throw new BusinessException(503, "AI 服务暂未开启");
        }
        Long userId = JwtInterceptor.getCurrentUserId();
        String clientIp = getClientIp(httpReq);
        return agentService.streamChat(request, userId, clientIp);
    }

    /**
     * AI 生成菜谱（SSE 流式，需登录）
     */
    @PostMapping(value = "/generate", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter generateRecipe(@RequestBody AgentRecipeGenRequest request, HttpServletRequest httpReq) {
        if (!agentConfig.isEnabled()) {
            throw new BusinessException(503, "AI 服务暂未开启");
        }
        Long userId = JwtInterceptor.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        String clientIp = getClientIp(httpReq);
        return agentService.streamRecipeGen(request, userId, clientIp);
    }

    /**
     * 获取对话历史
     */
    @GetMapping("/history")
    public Result<List<ChatHistory>> history(@RequestParam String sessionId,
                                              @RequestParam(defaultValue = "30") int limit) {
        Long userId = JwtInterceptor.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        return Result.success(agentService.getHistory(sessionId, userId, limit));
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip != null ? ip : "0.0.0.0";
    }
}
