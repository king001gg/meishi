<template>
  <router-view v-slot="{ Component }">
    <transition name="fade" mode="out-in">
      <component :is="Component" />
    </transition>
  </router-view>
</template>

<script setup>
</script>

<style>
@import '@/assets/styles/guilin.css';

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', 'STKaiti', 'KaiTi', Arial, sans-serif;
  background-color: var(--gl-bg-page);
  color: var(--gl-ink);
}

a {
  text-decoration: none;
  color: inherit;
}

/* 页面过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 内容区最大宽度 */
.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

/* ── 全局 Element Plus 色系覆盖 ── */
/* 主色 */
:root {
  --el-color-primary: var(--gl-primary);
  --el-color-primary-light-3: var(--gl-primary-light);
  --el-color-primary-light-5: rgba(45, 139, 94, 0.5);
  --el-color-primary-light-7: rgba(45, 139, 94, 0.3);
  --el-color-primary-light-8: rgba(45, 139, 94, 0.2);
  --el-color-primary-light-9: rgba(45, 139, 94, 0.1);
  --el-color-primary-dark-2: var(--gl-primary-dark);
}
</style>
