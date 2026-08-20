<template>
  <el-header class="app-header">
    <div class="header-content">
      <!-- Logo -->
      <router-link to="/" class="logo">
        <svg class="logo-icon" viewBox="0 0 40 40" width="32" height="32" fill="none">
          <!-- 桂林山峰 Logo -->
          <path d="M4 32 L14 10 L20 22 L28 6 L36 32" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
          <path d="M6 36 L14 18 L22 30 L30 14 L36 36" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" fill="currentColor" opacity="0.25"/>
          <!-- 漓江水 -->
          <path d="M2 34 Q10 32 18 34 Q26 36 38 33" stroke="currentColor" stroke-width="1.2" stroke-linecap="round" fill="none" opacity="0.5"/>
        </svg>
        <span class="logo-text">Delicious</span>
      </router-link>

      <!-- 搜索框 -->
      <div class="search-box">
        <el-input
          v-model="keyword"
          placeholder="搜索菜谱..."
          size="large"
          clearable
          @keyup.enter="onSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>

      <!-- 右侧操作 -->
      <div class="header-actions">
        <template v-if="userStore.isLoggedIn">
          <el-button type="primary" @click="$router.push('/publish')">
            <el-icon><Plus /></el-icon> 发布菜谱
          </el-button>

          <el-dropdown trigger="click">
            <div class="user-info">
              <el-avatar :size="36" :src="getImageUrl(userStore.user?.avatar)">
                {{ userStore.user?.nickname?.charAt(0) }}
              </el-avatar>
              <span class="nickname">{{ userStore.user?.nickname }}</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="$router.push('/profile')">
                  <el-icon><User /></el-icon> 个人中心
                </el-dropdown-item>
                <el-dropdown-item v-if="userStore.isAdmin" @click="$router.push('/admin')">
                  <el-icon><Setting /></el-icon> 管理后台
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">
                  <el-icon><SwitchButton /></el-icon> 退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>

        <template v-else>
          <el-button @click="$router.push('/login')">登录</el-button>
          <el-button type="primary" @click="$router.push('/register')">注册</el-button>
        </template>
      </div>
    </div>
    <!-- 底部山水波浪线 -->
    <div class="header-wave">
      <svg viewBox="0 0 1200 20" preserveAspectRatio="none" class="wave-svg">
        <path d="M0,10 C100,18 200,2 300,10 C400,18 500,2 600,10 C700,18 800,2 900,10 C1000,18 1100,2 1200,10 L1200,20 L0,20 Z" fill="currentColor"/>
      </svg>
    </div>
  </el-header>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { getImageUrl } from '@/utils'

const router = useRouter()
const userStore = useUserStore()
const keyword = ref('')

function onSearch() {
  if (keyword.value.trim()) {
    router.push({ name: 'Search', query: { keyword: keyword.value.trim() } })
  }
}

function handleLogout() {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/')
}
</script>

<style scoped>
.app-header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: #fff;
  box-shadow: 0 2px 12px rgba(45, 139, 94, 0.08);
  height: 64px !important;
  display: flex;
  align-items: center;
  padding: 0 !important;
  flex-direction: column;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 0 20px;
  height: 60px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--gl-primary);
  font-size: 20px;
  font-weight: bold;
  white-space: nowrap;
}

.logo-icon {
  color: var(--gl-primary);
}

.search-box {
  flex: 1;
  max-width: 480px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  white-space: nowrap;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.nickname {
  font-size: 14px;
  color: var(--gl-ink);
}

/* 底部波浪线 */
.header-wave {
  width: 100%;
  height: 4px;
  color: var(--gl-primary);
  opacity: 0.15;
  line-height: 0;
}

.wave-svg {
  width: 100%;
  height: 4px;
}
</style>
