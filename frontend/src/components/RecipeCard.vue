<template>
  <div class="recipe-card" @click="$router.push(`/recipe/${recipe.id}`)">
    <div class="card-image">
      <el-image
        :src="getImageUrl(recipe.coverImage)"
        fit="cover"
        class="cover-img"
      >
        <template #error>
          <div class="image-placeholder">
            <el-icon :size="48"><DishDot /></el-icon>
          </div>
        </template>
      </el-image>
    </div>
    <div class="card-body">
      <h3 class="card-title">{{ recipe.title }}</h3>
      <p class="card-desc">{{ recipe.description || '暂无简介' }}</p>
      <div class="card-meta">
        <span v-if="recipe.cookingTime">
          <el-icon><Timer /></el-icon> {{ recipe.cookingTime }}分钟
        </span>
        <span>
          <el-tag :type="difficultyType(recipe.difficulty)" size="small">
            {{ difficultyLabel(recipe.difficulty) }}
          </el-tag>
        </span>
      </div>
      <div class="card-footer">
        <span class="author">
          <el-icon><User /></el-icon> {{ recipe.user?.nickname || '匿名' }}
        </span>
        <span class="stats">
          <span class="stat-item">
            <el-icon><StarFilled /></el-icon> {{ recipe.likeCount || 0 }}
          </span>
          <span class="stat-item">
            <el-icon><View /></el-icon> {{ recipe.viewCount || 0 }}
          </span>
        </span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { getImageUrl, difficultyLabel, difficultyType } from '@/utils'

defineProps({
  recipe: {
    type: Object,
    required: true,
  },
})
</script>

<style scoped>
.recipe-card {
  background: var(--gl-bg-card);
  border-radius: var(--gl-radius-lg);
  overflow: hidden;
  cursor: pointer;
  transition: transform var(--gl-transition), box-shadow var(--gl-transition);
  box-shadow: var(--gl-shadow-card);
  position: relative;
}

/* 壮族纹样顶边 */
.recipe-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg,
    transparent 0%,
    var(--gl-primary) 20%,
    var(--gl-accent) 50%,
    var(--gl-primary) 80%,
    transparent 100%
  );
  opacity: 0;
  transition: opacity var(--gl-transition);
  z-index: 2;
}

.recipe-card:hover::before {
  opacity: 1;
}

.recipe-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--gl-shadow-lg);
}

.card-image {
  width: 100%;
  height: 200px;
  overflow: hidden;
}

.cover-img {
  width: 100%;
  height: 100%;
}

.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, var(--gl-bg-green) 0%, var(--gl-bg-blue) 100%);
  color: var(--gl-primary);
  opacity: 0.6;
}

.card-body {
  padding: 16px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-desc {
  font-size: 13px;
  color: #999;
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 36px;
}

.card-meta {
  display: flex;
  gap: 12px;
  align-items: center;
  font-size: 13px;
  color: #666;
  margin-bottom: 12px;
}

.card-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid var(--gl-border-light);
  font-size: 13px;
  color: var(--gl-ink-lighter);
}

.author {
  display: flex;
  align-items: center;
  gap: 4px;
}

.stats {
  display: flex;
  gap: 12px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
}
</style>
