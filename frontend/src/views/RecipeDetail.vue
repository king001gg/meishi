<template>
  <div>
    <AppHeader />

    <div class="page-container" v-loading="loading">
      <div v-if="recipe" class="recipe-detail">
        <!-- 封面 -->
        <div class="cover-section">
          <el-image
            v-if="recipe.coverImage"
            :src="getImageUrl(recipe.coverImage)"
            fit="cover"
            class="detail-cover"
          />
        </div>

        <!-- 标题区 -->
        <div class="title-section">
          <h1>{{ recipe.title }}</h1>
          <div class="title-meta">
            <span>
              <el-icon><User /></el-icon> {{ recipe.user?.nickname || '匿名' }}
            </span>
            <span v-if="recipe.cookingTime">
              <el-icon><Timer /></el-icon> {{ recipe.cookingTime }}分钟
            </span>
            <span>
              <el-tag :type="difficultyType(recipe.difficulty)">
                {{ difficultyLabel(recipe.difficulty) }}
              </el-tag>
            </span>
            <span v-if="recipe.servings">{{ recipe.servings }}人份</span>
            <span><el-icon><View /></el-icon> {{ recipe.viewCount }}</span>
          </div>

          <!-- 操作按钮 -->
          <div class="action-buttons">
            <el-button
              :type="recipe.isLiked ? 'danger' : 'default'"
              @click="handleLike"
              :icon="StarFilled"
              round
            >
              {{ recipe.isLiked ? '已点赞' : '点赞' }} ({{ recipe.likeCount || 0 }})
            </el-button>
            <el-button
              :type="recipe.isFavorited ? 'warning' : 'default'"
              @click="handleFavorite"
              :icon="CollectionTag"
              round
            >
              {{ recipe.isFavorited ? '已收藏' : '收藏' }}
            </el-button>
            <el-button
              v-if="isOwner"
              type="primary"
              @click="$router.push(`/publish/${recipe.id}`)"
              round
            >
              编辑
            </el-button>
            <el-button
              type="success"
              @click="openRecipeQA"
              round
            >
              🤖 问 AI
            </el-button>
          </div>
        </div>

        <!-- 食材清单 -->
        <div class="section" v-if="recipe.ingredients?.length">
          <h2>食材清单</h2>
          <div class="ingredient-list">
            <div
              v-for="item in recipe.ingredients"
              :key="item.id"
              class="ingredient-item"
            >
              <el-tag>{{ item.ingredient?.name }}</el-tag>
              <span>{{ item.amount }} {{ item.unit }}</span>
            </div>
          </div>
        </div>

        <!-- 烹饪步骤 -->
        <div class="section" v-if="steps.length">
          <h2>烹饪步骤</h2>
          <div class="steps-list">
            <div v-for="(step, idx) in steps" :key="idx" class="step-item">
              <div class="step-number">{{ idx + 1 }}</div>
              <div class="step-content">{{ step }}</div>
            </div>
          </div>
        </div>

        <!-- 简介 -->
        <div class="section" v-if="recipe.description">
          <h2>简介</h2>
          <p class="description">{{ recipe.description }}</p>
        </div>
      </div>
    </div>

    <AppFooter />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getRecipeDetail } from '@/api/recipe'
import { toggleFavorite } from '@/api/favorite'
import { toggleLike } from '@/api/like'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { getImageUrl, difficultyLabel, difficultyType } from '@/utils'
import { StarFilled, CollectionTag } from '@element-plus/icons-vue'
import AppHeader from '@/components/layout/AppHeader.vue'
import AppFooter from '@/components/layout/AppFooter.vue'

const route = useRoute()
const userStore = useUserStore()

const recipe = ref(null)
const loading = ref(false)

const isOwner = computed(() => String(userStore.user?.id) === recipe.value?.userId)

const steps = computed(() => {
  if (!recipe.value?.steps) return []
  try {
    const s = typeof recipe.value.steps === 'string'
      ? JSON.parse(recipe.value.steps)
      : recipe.value.steps
    return Array.isArray(s) ? s : []
  } catch {
    return [recipe.value.steps]
  }
})

async function fetchDetail() {
  loading.value = true
  try {
    const res = await getRecipeDetail(route.params.id)
    recipe.value = res.data
  } catch {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
}

async function handleLike() {
  if (!requireAuth()) return
  try {
    const res = await toggleLike(recipe.value.id)
    recipe.value.isLiked = res.data
    recipe.value.likeCount += res.data ? 1 : -1
    ElMessage.success(res.message)
  } catch {
    // 拦截器已提示
  }
}

async function handleFavorite() {
  if (!requireAuth()) return
  try {
    const res = await toggleFavorite(recipe.value.id)
    recipe.value.isFavorited = res.data
    ElMessage.success(res.message)
  } catch {
    // 拦截器已提示
  }
}

function requireAuth() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return false
  }
  return true
}

function openRecipeQA() {
  const question = `关于「${recipe.value?.title}」这道菜，`
  window.__openChat?.(question)
}

onMounted(fetchDetail)
</script>

<style scoped>
.recipe-detail {
  max-width: 800px;
  margin: 0 auto;
  background: var(--gl-bg-card);
  border-radius: var(--gl-radius-lg);
  overflow: hidden;
  box-shadow: var(--gl-shadow-card);
}

.cover-section {
  width: 100%;
  max-height: 400px;
  overflow: hidden;
}

.detail-cover {
  width: 100%;
  height: 400px;
}

.title-section {
  padding: 24px 32px;
  border-bottom: 1px solid var(--gl-border-light);
}

.title-section h1 {
  font-size: 28px;
  margin-bottom: 12px;
  color: var(--gl-ink);
}

.title-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  color: var(--gl-ink-light);
  font-size: 14px;
  margin-bottom: 16px;
}

.title-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.action-buttons {
  display: flex;
  gap: 12px;
}

.section {
  padding: 24px 32px;
  border-bottom: 1px solid var(--gl-border-light);
}

.section h2 {
  font-size: 20px;
  margin-bottom: 16px;
  color: var(--gl-ink);
  position: relative;
  padding-left: 14px;
}

/* 水墨笔触标题装饰 */
.section h2::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 20px;
  background: var(--gl-primary);
  border-radius: 2px;
}

.ingredient-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.ingredient-item {
  display: flex;
  align-items: center;
  gap: 8px;
  background: var(--gl-bg-green);
  padding: 8px 16px;
  border-radius: var(--gl-radius-sm);
  border-left: 3px solid var(--gl-primary-light);
}

.steps-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.step-item {
  display: flex;
  gap: 16px;
}

/* 山峰形状步骤编号 */
.step-number {
  width: 36px;
  height: 32px;
  min-width: 36px;
  background: var(--gl-primary);
  color: #fff;
  clip-path: polygon(50% 0%, 100% 100%, 0% 100%);
  display: flex;
  align-items: flex-end;
  justify-content: center;
  padding-bottom: 2px;
  font-size: 13px;
  font-weight: bold;
}

.step-content {
  flex: 1;
  padding-top: 4px;
  line-height: 1.8;
  font-size: 15px;
}

.description {
  line-height: 1.8;
  color: var(--gl-ink-light);
  font-size: 15px;
}

.description {
  line-height: 1.8;
  color: #666;
  font-size: 15px;
}
</style>
