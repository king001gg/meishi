<template>
  <div>
    <AppHeader />
    <div class="not-found-page">
      <div class="not-found-content">
        <h1 class="error-code">404</h1>
        <p class="error-subtitle">哎呀，这个页面被吃掉了！</p>
        <p class="error-desc">你访问的页面不存在，可能已被移除或地址输入有误。</p>
        <el-button type="primary" size="large" @click="$router.push('/')">返回首页</el-button>
      </div>
    </div>
    <AppFooter />
  </div>
</template>

<script setup>
import AppHeader from '@/components/layout/AppHeader.vue'
import AppFooter from '@/components/layout/AppFooter.vue'
</script>

<style scoped>
.not-found-page {
  min-height: calc(100vh - 140px);
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
}

.not-found-content {
  padding: 40px;
}

.error-code {
  font-size: 140px;
  font-weight: 800;
  color: var(--gl-primary);
  line-height: 1;
  margin-bottom: 16px;
  opacity: 0.9;
  letter-spacing: -4px;
}

.error-subtitle {
  font-size: 24px;
  color: #333;
  margin-bottom: 12px;
  font-weight: 500;
}

.error-desc {
  font-size: 15px;
  color: #999;
  margin-bottom: 32px;
}
</style>
