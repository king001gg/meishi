import { ref } from 'vue'
import { streamChat, streamGenerateRecipe } from '@/api/agent'

/**
 * 可复用的 AI 聊天逻辑 Composable
 */
export function useAiChat(options = {}) {
  const { sessionId: initSessionId, mode: initMode } = options

  const messages = ref([])
  const isStreaming = ref(false)
  const sessionId = ref(initSessionId || ('sess_' + Date.now().toString(36) + Math.random().toString(36).slice(2, 8)))
  const mode = ref(initMode || 'chat')
  let abortCtrl = null

  function send(text) {
    if (!text.trim() || isStreaming.value) return

    messages.value.push({ role: 'user', content: text, createdAt: new Date().toISOString() })

    const history = messages.value.slice(-20).map(m => ({ role: m.role, content: m.content }))

    isStreaming.value = true
    const assistantMsg = { role: 'assistant', content: '', createdAt: new Date().toISOString(), streaming: true }
    messages.value.push(assistantMsg)

    abortCtrl = streamChat(text, history.slice(0, -1), sessionId.value, mode.value, null, {
      onChunk: (chunk) => { assistantMsg.content += chunk },
      onDone: () => { assistantMsg.streaming = false; isStreaming.value = false },
      onError: (err) => {
        assistantMsg.content = '抱歉，连接出了点问题。' + (err.message || '')
        assistantMsg.streaming = false
        isStreaming.value = false
      },
    })
  }

  function stop() {
    abortCtrl?.abort()
    isStreaming.value = false
  }

  function clear() {
    messages.value = []
    sessionId.value = 'sess_' + Date.now().toString(36) + Math.random().toString(36).slice(2, 8)
  }

  return { messages, isStreaming, sessionId, mode, send, stop, clear }
}
