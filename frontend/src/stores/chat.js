import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { streamChat, streamGenerateRecipe, loadHistory } from '@/api/agent'
import { ElMessage } from 'element-plus'

/**
 * 聊天状态管理
 */
export const useChatStore = defineStore('chat', () => {
  // ─── 状态 ───
  const messages = ref([])          // { role, content, msgType, createdAt }
  const isStreaming = ref(false)
  const isOpen = ref(false)
  const sessionId = ref(generateId())
  const abortController = ref(null)
  const currentStreamingContent = ref('')
  const error = ref('')

  // ─── 计算属性 ───
  const hasMessages = computed(() => messages.value.length > 0)
  const unreadCount = computed(() => {
    if (isOpen.value) return 0
    const stored = localStorage.getItem('chat_read_count')
    const readCount = stored ? parseInt(stored) : 0
    return Math.max(0, messages.value.length - readCount)
  })

  // ─── 操作 ───
  function generateId() {
    return 'sess_' + Date.now().toString(36) + Math.random().toString(36).slice(2, 8)
  }

  function toggle() {
    isOpen.value = !isOpen.value
    if (isOpen.value) {
      error.value = ''
      // 标记已读
      localStorage.setItem('chat_read_count', messages.value.length.toString())
    }
  }

  function open() {
    isOpen.value = true
    error.value = ''
  }

  function close() {
    isOpen.value = false
  }

  async function sendMessage(text) {
    if (!text.trim() || isStreaming.value) return

    error.value = ''

    // 检测 /recipe 命令
    const isRecipeCmd = text.trim().startsWith('/recipe')
    const displayText = isRecipeCmd ? '🍳 帮我用这些食材生成一道菜谱：' + text.replace('/recipe', '').trim() : text

    // 添加用户消息
    messages.value.push({ role: 'user', content: displayText, createdAt: new Date().toISOString() })

    isStreaming.value = true
    currentStreamingContent.value = ''

    const assistantMsg = { role: 'assistant', content: '', createdAt: new Date().toISOString(), streaming: true }
    messages.value.push(assistantMsg)

    if (isRecipeCmd) {
      const ingredients = text.replace('/recipe', '').trim()
      if (!ingredients) {
        assistantMsg.content = '请输入食材，例如：/recipe 鸡蛋 西红柿 面粉'
        assistantMsg.streaming = false
        isStreaming.value = false
        return
      }
      abortController.value = streamGenerateRecipe(ingredients, '', {
        onChunk: (c) => { currentStreamingContent.value += c; assistantMsg.content = currentStreamingContent.value },
        onDone: () => { assistantMsg.streaming = false; isStreaming.value = false; abortController.value = null },
        onError: (err) => {
          assistantMsg.content = error.value = '生成失败: ' + (err.message || '未知错误')
          assistantMsg.streaming = false; isStreaming.value = false; abortController.value = null
        },
      })
      return
    }

    // 常规聊天
    const history = messages.value.slice(-20).map(m => ({ role: m.role, content: m.content }))
    abortController.value = streamChat(
      text,
      history.slice(0, -1),
      sessionId.value,
      'chat',
      null,
      {
        onChunk: (chunk) => {
          currentStreamingContent.value += chunk
          assistantMsg.content = currentStreamingContent.value
        },
        onDone: () => {
          assistantMsg.streaming = false
          isStreaming.value = false
          abortController.value = null
        },
        onError: (err) => {
          assistantMsg.content = error.value = err.message || '连接失败'
          assistantMsg.streaming = false
          isStreaming.value = false
          abortController.value = null
        },
      }
    )
  }

  function stopStreaming() {
    if (abortController.value) {
      abortController.value.abort()
      abortController.value = null
    }
    isStreaming.value = false
    // 更新最后一条消息的 streaming 状态
    const last = messages.value[messages.value.length - 1]
    if (last && last.streaming) {
      last.streaming = false
    }
  }

  function clearMessages() {
    messages.value = []
    sessionId.value = generateId()
    error.value = ''
  }

  async function loadHistoryFromServer() {
    try {
      const history = await loadHistory(sessionId.value)
      if (history.length > 0) {
        messages.value = history.map(h => ({
          role: h.role,
          content: h.content,
          msgType: h.msgType,
          createdAt: h.createdAt,
          streaming: false,
        }))
      }
    } catch {}
  }

  function setError(msg) {
    error.value = msg
  }

  return {
    messages, isStreaming, isOpen, sessionId, error,
    currentStreamingContent, hasMessages, unreadCount,
    toggle, open, close, sendMessage, stopStreaming, clearMessages,
    loadHistoryFromServer, setError,
  }
})
