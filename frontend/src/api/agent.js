/**
 * AI Agent SSE API 模块
 * 使用 fetch + ReadableStream 实现 SSE 流式请求
 */
import { useUserStore } from '@/stores/user'

const BASE = '/api/agent'

/**
 * 流式聊天
 * @param {string} message - 用户消息
 * @param {Array} history - 对话历史 [{role, content}, ...]
 * @param {string} sessionId - 会话ID
 * @param {string} mode - 模式: chat/recipe/ask
 * @param {number|null} contextId - 上下文菜谱ID
 * @param {object} callbacks - {onChunk, onDone, onError, onRecipe}
 * @returns {AbortController}
 */
export function streamChat(message, history, sessionId, mode, contextId, callbacks) {
  const controller = new AbortController()
  const userStore = useUserStore()

  const body = {
    message,
    history: history || [],
    sessionId,
    mode: mode || 'chat',
    contextId: contextId || null,
  }

  fetch(BASE + '/chat', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      ...(userStore.token ? { 'Authorization': `Bearer ${userStore.token}` } : {}),
    },
    body: JSON.stringify(body),
    signal: controller.signal,
  }).then(async (res) => {
    if (!res.ok) {
      const text = await res.text()
      let msg = text
      try { msg = JSON.parse(text).message || text } catch {}
      callbacks.onError(new Error(msg))
      return
    }
    const reader = res.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) { callbacks.onDone?.(); break }
      buffer += decoder.decode(value, { stream: true })
      // 解析 SSE 格式: event:xxx\ndata:xxx\n\n
      const parts = buffer.split('\n\n')
      buffer = parts.pop()
      for (const part of parts) {
        const lines = part.split('\n')
        let eventType = 'chunk'
        let eventData = ''
        for (const line of lines) {
          if (line.startsWith('event:')) eventType = line.slice(6).trim()
          else if (line.startsWith('data:')) eventData = line.slice(5).trim()
        }
        if (eventType === 'chunk' && eventData) callbacks.onChunk?.(eventData)
        else if (eventType === 'done') callbacks.onDone?.()
        else if (eventType === 'error') callbacks.onError?.(new Error(eventData))
        else if (eventType === 'recipe') callbacks.onRecipe?.(eventData)
      }
    }
  }).catch((err) => {
    if (err.name !== 'AbortError') {
      callbacks.onError?.(err)
    }
  })

  return controller
}

/**
 * 生成菜谱
 * @param {string} ingredients - 食材
 * @param {string} preferences - 偏好
 * @param {object} callbacks - {onChunk, onDone, onError, onRecipe}
 * @returns {AbortController}
 */
export function streamGenerateRecipe(ingredients, preferences, callbacks) {
  const controller = new AbortController()
  const userStore = useUserStore()

  fetch(BASE + '/generate', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${userStore.token}`,
    },
    body: JSON.stringify({ ingredients, preferences: preferences || '' }),
    signal: controller.signal,
  }).then(async (res) => {
    if (!res.ok) {
      const text = await res.text()
      let msg = text
      try { msg = JSON.parse(text).message || text } catch {}
      callbacks.onError(new Error(msg))
      return
    }
    const reader = res.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) { callbacks.onDone?.(); break }
      buffer += decoder.decode(value, { stream: true })
      const parts = buffer.split('\n\n')
      buffer = parts.pop()
      for (const part of parts) {
        const lines = part.split('\n')
        let eventType = 'chunk'
        let eventData = ''
        for (const line of lines) {
          if (line.startsWith('event:')) eventType = line.slice(6).trim()
          else if (line.startsWith('data:')) eventData = line.slice(5).trim()
        }
        if (eventType === 'chunk' && eventData) callbacks.onChunk?.(eventData)
        else if (eventType === 'done') callbacks.onDone?.()
        else if (eventType === 'error') callbacks.onError?.(new Error(eventData))
        else if (eventType === 'recipe' && eventData) callbacks.onRecipe?.(eventData)
      }
    }
  }).catch((err) => {
    if (err.name !== 'AbortError') {
      callbacks.onError?.(err)
    }
  })

  return controller
}

/**
 * 加载对话历史
 */
export async function loadHistory(sessionId, limit = 30) {
  const userStore = useUserStore()
  if (!userStore.token) return []
  try {
    const res = await fetch(BASE + `/history?sessionId=${sessionId}&limit=${limit}`, {
      headers: { 'Authorization': `Bearer ${userStore.token}` },
    })
    const json = await res.json()
    if (json.code === 200) return json.data || []
    return []
  } catch {
    return []
  }
}
