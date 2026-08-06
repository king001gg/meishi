<template>
  <div class="chat-bubble" :class="[role, { streaming }]">
    <div class="bubble-avatar" v-if="role === 'assistant'">
      <svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor">
        <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-1 17.93c-3.95-.49-7-3.85-7-7.93 0-.62.08-1.21.21-1.79L9 15v1c0 1.1.9 2 2 2v1.93zm6.9-2.54c-.26-.81-1-1.39-1.9-1.39h-1v-3c0-.55-.45-1-1-1H8v-2h2c.55 0 1-.45 1-1V7h2c1.1 0 2-.9 2-2v-.41c2.93 1.19 5 4.06 5 7.41 0 2.08-.8 3.97-2.1 5.39z"/>
      </svg>
    </div>
    <div class="bubble-content">
      <div class="bubble-markdown" v-html="renderedContent"></div>
      <span v-if="streaming" class="streaming-cursor">|</span>
      <div class="bubble-time" v-if="time">{{ formatTime(time) }}</div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  role: { type: String, required: true },      // 'user' | 'assistant'
  content: { type: String, default: '' },
  streaming: { type: Boolean, default: false },
  time: { type: String, default: '' },
})

// 简单 Markdown 渲染（粗体、斜体、标题、列表、代码）
function renderMarkdown(text) {
  if (!text) return ''
  let html = text
    // 转义 HTML
    .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
    // 代码块
    .replace(/```(\w*)\n([\s\S]*?)```/g, '<pre><code>$2</code></pre>')
    // 行内代码
    .replace(/`([^`]+)`/g, '<code>$1</code>')
    // 粗体
    .replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
    // 标题
    .replace(/^### (.+)$/gm, '<h3>$1</h3>')
    .replace(/^## (.+)$/gm, '<h2>$1</h2>')
    .replace(/^# (.+)$/gm, '<h1>$1</h1>')
    // 无序列表
    .replace(/^- (.+)$/gm, '<li>$1</li>')
    .replace(/^\d+\.\s(.+)$/gm, '<li>$1</li>')
    .replace(/(<li>.*<\/li>\n?)+/g, '<ul>$&</ul>')
    // 换行
    .replace(/\n\n/g, '</p><p>')
    .replace(/\n/g, '<br>')
  return `<p>${html}</p>`
}

const renderedContent = computed(() => renderMarkdown(props.content))

function formatTime(timeStr) {
  if (!timeStr) return ''
  try {
    const d = new Date(timeStr)
    return d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  } catch { return '' }
}
</script>

<style scoped>
.chat-bubble {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
  max-width: 85%;
  animation: bubble-in 0.3s ease-out;
}

.chat-bubble.user {
  margin-left: auto;
  flex-direction: row-reverse;
}

.chat-bubble.assistant {
  margin-right: auto;
}

.bubble-avatar {
  width: 32px;
  height: 32px;
  min-width: 32px;
  border-radius: 50%;
  background: var(--gl-bg-green, #E8F5EE);
  color: var(--gl-primary, #2D8B5E);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.bubble-content {
  padding: 10px 14px;
  border-radius: 12px;
  line-height: 1.6;
  font-size: 14px;
  word-break: break-word;
}

.user .bubble-content {
  background: var(--gl-primary, #2D8B5E);
  color: #fff;
  border-bottom-right-radius: 4px;
}

.assistant .bubble-content {
  background: var(--gl-bg-card, #FAF8F3);
  color: var(--gl-ink, #2C3E4E);
  border: 1px solid var(--gl-border, #E0D8CC);
  border-bottom-left-radius: 4px;
}

.bubble-markdown :deep(h1),
.bubble-markdown :deep(h2),
.bubble-markdown :deep(h3) {
  font-size: 15px;
  margin: 8px 0 4px;
  color: var(--gl-primary-dark, #1A5C3A);
}

.bubble-markdown :deep(h1) { font-size: 17px; }
.bubble-markdown :deep(h3) { font-size: 14px; }

.bubble-markdown :deep(ul) {
  padding-left: 18px;
  margin: 4px 0;
}

.bubble-markdown :deep(li) {
  margin: 2px 0;
}

.bubble-markdown :deep(code) {
  background: rgba(0,0,0,0.06);
  padding: 1px 5px;
  border-radius: 3px;
  font-size: 13px;
}

.bubble-markdown :deep(pre) {
  background: rgba(0,0,0,0.05);
  padding: 8px 12px;
  border-radius: 6px;
  overflow-x: auto;
  margin: 6px 0;
  font-size: 12px;
}

.bubble-markdown :deep(strong) {
  color: var(--gl-accent, #D4A853);
}

.user .bubble-markdown :deep(strong) {
  color: #FFE0A0;
}

.user .bubble-markdown :deep(code) {
  background: rgba(255,255,255,0.2);
}

.streaming-cursor {
  display: inline-block;
  animation: blink 0.8s infinite;
  color: var(--gl-primary, #2D8B5E);
  font-weight: bold;
}

.user .streaming-cursor {
  color: #fff;
}

.bubble-time {
  font-size: 11px;
  color: var(--gl-ink-lighter, #9BAFAF);
  margin-top: 4px;
  text-align: right;
}

.user .bubble-time {
  color: rgba(255,255,255,0.6);
}

@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0; }
}

@keyframes bubble-in {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
