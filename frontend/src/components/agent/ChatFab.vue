<template>
  <div class="chat-fab" @click="chatStore.toggle()" :class="{ active: chatStore.isOpen }">
    <el-icon :size="24" v-if="!chatStore.isOpen">
      <ChatDotRound />
    </el-icon>
    <el-icon :size="20" v-else>
      <Close />
    </el-icon>
    <span v-if="chatStore.unreadCount > 0" class="fab-badge">
      {{ chatStore.unreadCount > 99 ? '99+' : chatStore.unreadCount }}
    </span>
  </div>
</template>

<script setup>
import { ChatDotRound, Close } from '@element-plus/icons-vue'
import { useChatStore } from '@/stores/chat'

const chatStore = useChatStore()
</script>

<style scoped>
.chat-fab {
  position: fixed;
  bottom: 28px;
  right: 28px;
  z-index: 1050;
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: var(--gl-primary, #2D8B5E);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 16px rgba(45, 139, 94, 0.35);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  user-select: none;
}

.chat-fab:hover {
  transform: translateY(-2px) scale(1.05);
  box-shadow: 0 6px 24px rgba(45, 139, 94, 0.45);
}

.chat-fab.active {
  background: #fff;
  color: var(--gl-primary, #2D8B5E);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.chat-fab.active:hover {
  color: var(--gl-primary-dark, #1A5C3A);
}

.fab-badge {
  position: absolute;
  top: -4px;
  right: -4px;
  background: var(--gl-accent, #D4A853);
  color: #fff;
  font-size: 11px;
  font-weight: bold;
  min-width: 20px;
  height: 20px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 5px;
  box-shadow: 0 2px 6px rgba(212, 168, 83, 0.4);
}

@media (max-width: 480px) {
  .chat-fab {
    bottom: 16px;
    right: 16px;
    width: 48px;
    height: 48px;
  }
}
</style>
