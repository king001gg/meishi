<template>
  <div class="admin-sidebar">
    <div class="sidebar-header">
      <router-link to="/" class="sidebar-logo">
        <el-icon :size="24"><DishDot /></el-icon>
        <span>美食管理</span>
      </router-link>
    </div>

    <el-menu
      :default-active="activeMenu"
      router
      background-color="#2C3E3A"
      text-color="#bfcbd9"
      active-text-color="#4CA878"
    >
      <el-menu-item index="/admin">
        <el-icon><DataAnalysis /></el-icon>
        <span>数据概览</span>
      </el-menu-item>
      <el-menu-item index="/admin/recipes">
        <el-icon><Document /></el-icon>
        <span>菜谱管理</span>
      </el-menu-item>
      <el-menu-item index="/admin/ingredients">
        <el-icon><Apple /></el-icon>
        <span>食材管理</span>
      </el-menu-item>
      <el-menu-item index="/admin/categories">
        <el-icon><Grid /></el-icon>
        <span>分类管理</span>
      </el-menu-item>
      <el-menu-item index="/admin/users">
        <el-icon><UserFilled /></el-icon>
        <span>用户管理</span>
      </el-menu-item>
    </el-menu>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const activeMenu = computed(() => route.path)
</script>

<style scoped>
.admin-sidebar {
  position: fixed;
  top: 0;
  left: 0;
  width: 220px;
  height: 100vh;
  background: var(--gl-bg-dark);
  overflow-y: auto;
}

.sidebar-header {
  padding: 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.sidebar-logo {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
}

/* 覆盖 Element Plus menu 样式 */
.el-menu {
  border-right: none;
}
</style>
