<template>
  <transition name="drawer-slide">
    <div v-if="chatStore.isOpen" class="chat-window">
      <!-- 头部 -->
      <div class="chat-header">
        <div class="chat-header-left">
          <svg class="chat-logo-icon" viewBox="0 0 24 24" width="20" height="20" fill="currentColor">
            <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-1 17.93c-3.95-.49-7-3.85-7-7.93 0-.62.08-1.21.21-1.79L9 15v1c0 1.1.9 2 2 2v1.93zm6.9-2.54c-.26-.81-1-1.39-1.9-1.39h-1v-3c0-.55-.45-1-1-1H8v-2h2c.55 0 1-.45 1-1V7h2c1.1 0 2-.9 2-2v-.41c2.93 1.19 5 4.06 5 7.41 0 2.08-.8 3.97-2.1 5.39z"/>
          </svg>
          <span>AI 美食助手</span>
          <span class="chat-ai-badge">小食</span>
        </div>
        <div class="chat-header-actions">
          <el-button :icon="Delete" text size="small" @click="handleClear" title="清空对话" />
          <el-button :icon="Close" text size="small" @click="chatStore.close()" title="关闭" />
        </div>
      </div>

      <!-- 消息列表 -->
      <div class="chat-body" ref="bodyRef">
        <div v-if="!chatStore.hasMessages" class="chat-empty">
          <div class="empty-icon">
            <svg viewBox="0 0 80 80" width="64" height="64" fill="none">
              <circle cx="40" cy="40" r="38" stroke="var(--gl-primary)" stroke-width="2" opacity="0.2"/>
              <path d="M28,38 Q34,26 40,34 Q46,26 52,38" stroke="var(--gl-primary)" stroke-width="2.5" fill="none" stroke-linecap="round" opacity="0.6"/>
              <circle cx="34" cy="44" r="3" fill="var(--gl-accent)" opacity="0.6"/>
              <circle cx="46" cy="44" r="3" fill="var(--gl-accent)" opacity="0.6"/>
            </svg>
          </div>
          <p>你好！我是「小食」👨‍🍳</p>
          <p class="empty-hint">可以问我任何烹饪问题，比如：<br>"推荐一道桂林特色菜"<br>"怎么做红烧肉"<br>"鸡蛋和西红柿能做什么"</p>
        </div>

        <ChatBubble
          v-for="(msg, idx) in chatStore.messages"
          :key="idx"
          :role="msg.role"
          :content="msg.content"
          :streaming="msg.streaming || false"
          :time="msg.createdAt"
        />

        <div v-if="chatStore.error && !chatStore.isStreaming" class="chat-error">
          {{ chatStore.error }}
        </div>
      </div>

      <!-- 输入区 -->
      <div class="chat-footer">
        <div class="chat-input-row">
          <el-input
            v-model="inputText"
            placeholder="问小食任何烹饪问题..."
            :disabled="chatStore.isStreaming"
            @keyup.enter.exact="handleSend"
            size="large"
            clearable
            :maxlength="2000"
            show-word-limit
          >
            <template #suffix>
              <el-button
                v-if="!chatStore.isStreaming"
                :icon="Promotion"
                type="primary"
                circle
                size="small"
                :disabled="!inputText.trim()"
                @click="handleSend"
              />
              <el-button
                v-else
                type="danger"
                circle
                size="small"
                :icon="Close"
                @click="chatStore.stopStreaming()"
              />
            </template>
          </el-input>
        </div>
        <div class="chat-footer-hint">
          <span>AI 生成内容仅供参考</span>
        </div>
      </div>
    </div>
  </transition>
</template>

<script setup>
import { ref, nextTick, watch } from 'vue'
import { Promotion, Delete, Close } from '@element-plus/icons-vue'
import { useChatStore } from '@/stores/chat'
import ChatBubble from './ChatBubble.vue'

const chatStore = useChatStore()
const inputText = ref('')
const bodyRef = ref(null)

function handleSend() {
  if (!inputText.value.trim()) return
  chatStore.sendMessage(inputText.value.trim())
  inputText.value = ''
}

function handleClear() {
  chatStore.clearMessages()
}

// 自动滚动到底部
watch(
  () => chatStore.messages.length,
  async () => {
    await nextTick()
    if (bodyRef.value) {
      bodyRef.value.scrollTop = bodyRef.value.scrollHeight
    }
  }
)

watch(
  () => chatStore.currentStreamingContent,
  async () => {
    await nextTick()
    if (bodyRef.value) {
      bodyRef.value.scrollTop = bodyRef.value.scrollHeight
    }
  }
)
</script>

<style scoped>
.chat-window {
  position: fixed;
  bottom: 92px;
  right: 28px;
  z-index: 1040;
  width: 400px;
  max-height: 600px;
  height: calc(100vh - 140px);
  max-height: min(600px, calc(100vh - 140px));
  background: var(--gl-bg-card, #FAF8F3);
  border-radius: var(--gl-radius-lg, 16px);
  box-shadow: 0 8px 40px rgba(0, 0, 0, 0.12), 0 2px 8px rgba(45, 139, 94, 0.1);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* ── 头部 ── */
.chat-header {
  background: linear-gradient(135deg, var(--gl-primary, #2D8B5E), var(--gl-primary-dark, #1A5C3A));
  color: #fff;
  padding: 14px 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-shrink: 0;
}

.chat-header-left {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
}

.chat-ai-badge {
  background: rgba(255,255,255,0.2);
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 10px;
  font-weight: 400;
}

.chat-header-actions {
  display: flex;
  gap: 4px;
}

.chat-header-actions :deep(.el-button) {
  color: rgba(255,255,255,0.8);
}

.chat-header-actions :deep(.el-button:hover) {
  color: #fff;
  background: rgba(255,255,255,0.15);
}

/* ── 消息区 ── */
.chat-body {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  background: var(--gl-bg-page, #F5F0E8);
}

.chat-body::-webkit-scrollbar {
  width: 4px;
}

.chat-body::-webkit-scrollbar-thumb {
  background: var(--gl-border, #E0D8CC);
  border-radius: 2px;
}

.chat-empty {
  text-align: center;
  padding: 40px 16px;
  color: var(--gl-ink-light, #6B7F7F);
}

.chat-empty p {
  margin-bottom: 8px;
}

.empty-icon {
  margin-bottom: 16px;
}

.empty-hint {
  font-size: 13px;
  line-height: 1.8;
  color: var(--gl-ink-lighter, #9BAFAF);
}

.chat-error {
  background: #FFF2F0;
  color: #E74C3C;
  padding: 10px 14px;
  border-radius: 8px;
  font-size: 13px;
  margin-top: 8px;
}

/* ── 输入区 ── */
.chat-footer {
  flex-shrink: 0;
  padding: 12px 16px;
  background: #fff;
  border-top: 1px solid var(--gl-border, #E0D8CC);
}

.chat-input-row {
  display: flex;
  align-items: center;
}

.chat-footer-hint {
  text-align: center;
  font-size: 11px;
  color: var(--gl-ink-lighter, #9BAFAF);
  margin-top: 6px;
}

/* ── 动画 ── */
.drawer-slide-enter-active { animation: slide-up 0.3s ease-out; }
.drawer-slide-leave-active { animation: slide-down 0.2s ease-in; }

@keyframes slide-up {
  from { opacity: 0; transform: translateY(20px) scale(0.95); }
  to { opacity: 1; transform: translateY(0) scale(1); }
}

@keyframes slide-down {
  from { opacity: 1; transform: translateY(0) scale(1); }
  to { opacity: 0; transform: translateY(20px) scale(0.95); }
}

/* ── 移动端适配 ── */
@media (max-width: 480px) {
  .chat-window {
    bottom: 0;
    right: 0;
    left: 0;
    width: 100%;
    height: 100vh;
    max-height: 100vh;
    border-radius: 0;
  }

  .chat-header {
    padding-top: env(safe-area-inset-top, 12px);
  }
}
</style>
