<template>
  <div class="admin-layout">
    <AdminSidebar />
    <div class="admin-main">
      <div class="admin-header">
        <h2>{{ pageTitle }}</h2>
        <el-button @click="$router.push('/')">返回前台</el-button>
      </div>
      <div class="admin-content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import AdminSidebar from './AdminSidebar.vue'

const route = useRoute()
const pageTitle = computed(() => route.meta.title || '管理后台')
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
}

.admin-main {
  flex: 1;
  margin-left: 220px;
  background: var(--gl-bg-page);
}

.admin-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  background: #fff;
  border-bottom: 1px solid var(--gl-border-light);
}

.admin-header h2 {
  font-size: 20px;
  color: var(--gl-ink);
}

.admin-content {
  padding: 24px;
}
</style>
