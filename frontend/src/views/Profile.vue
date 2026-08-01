<template>
  <div>
    <AppHeader />
    <div class="page-container">
      <div class="profile-page">
        <div class="profile-header">
          <el-avatar :size="80" :src="getImageUrl(userStore.user?.avatar)">
            {{ userStore.user?.nickname?.charAt(0) }}
          </el-avatar>
          <div class="profile-info">
            <h2>{{ userStore.user?.nickname }}</h2>
            <p class="profile-role">{{ userStore.isAdmin ? '管理员' : '美食爱好者' }}</p>
          </div>
        </div>

        <el-tabs v-model="activeTab" type="card" @tab-change="onTabChange">
          <!-- 我的菜谱 -->
          <el-tab-pane label="我的菜谱" name="recipes">
            <div v-loading="loadingRecipes">
              <div v-if="!loadingRecipes && myRecipes.length === 0" class="empty-wrap">
                <el-empty description="你还没有发布过菜谱" />
                <el-button type="primary" @click="$router.push('/publish')">去发布</el-button>
              </div>
              <div v-else class="recipe-grid">
                <RecipeCard v-for="r in myRecipes" :key="r.id" :recipe="r" />
              </div>
            </div>
          </el-tab-pane>

          <!-- 我的收藏 -->
          <el-tab-pane label="我的收藏" name="favorites">
            <div v-loading="loadingFavorites">
              <div v-if="!loadingFavorites && favorites.length === 0" class="empty-wrap">
                <el-empty description="还没有收藏菜谱" />
              </div>
              <div v-else class="recipe-grid">
                <RecipeCard v-for="f in favorites" :key="f.id" :recipe="f.recipe" />
              </div>
            </div>
          </el-tab-pane>

          <!-- 我的点赞 -->
          <el-tab-pane label="我的点赞" name="likes">
            <div v-loading="loadingLikes">
              <div v-if="!loadingLikes && likes.length === 0" class="empty-wrap">
                <el-empty description="还没有点赞菜谱" />
              </div>
              <div v-else class="recipe-grid">
                <RecipeCard v-for="l in likes" :key="l.id" :recipe="l.recipe" />
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useUserStore } from '@/stores/user'
import { getRecipeList } from '@/api/recipe'
import { getMyFavorites } from '@/api/favorite'
import { getMyLikes } from '@/api/like'
import { getImageUrl } from '@/utils'
import AppHeader from '@/components/layout/AppHeader.vue'
import AppFooter from '@/components/layout/AppFooter.vue'
import RecipeCard from '@/components/RecipeCard.vue'

const userStore = useUserStore()
const activeTab = ref('recipes')
const myRecipes = ref([])
const favorites = ref([])
const likes = ref([])
const loadingRecipes = ref(false)
const loadingFavorites = ref(false)
const loadingLikes = ref(false)

// 记录已加载过的 tab，避免重复请求
const loadedTabs = new Set()

async function fetchMyRecipes() {
  if (loadedTabs.has('recipes')) return
  loadingRecipes.value = true
  try {
    const res = await getRecipeList({ userId: userStore.user.id, size: 50 })
    myRecipes.value = res.data?.records || []
    loadedTabs.add('recipes')
  } catch {
    // 拦截器已提示
  } finally {
    loadingRecipes.value = false
  }
}

async function fetchFavorites() {
  if (loadedTabs.has('favorites')) return
  loadingFavorites.value = true
  try {
    const res = await getMyFavorites({ page: 1, size: 50 })
    favorites.value = res.data?.records || []
    loadedTabs.add('favorites')
  } catch {
    // 拦截器已提示
  } finally {
    loadingFavorites.value = false
  }
}

async function fetchLikes() {
  if (loadedTabs.has('likes')) return
  loadingLikes.value = true
  try {
    const res = await getMyLikes({ page: 1, size: 50 })
    likes.value = res.data?.records || []
    loadedTabs.add('likes')
  } catch {
    // 拦截器已提示
  } finally {
    loadingLikes.value = false
  }
}

function onTabChange(name) {
  if (name === 'recipes') fetchMyRecipes()
  else if (name === 'favorites') fetchFavorites()
  else if (name === 'likes') fetchLikes()
}

// 首次进入加载第一个 tab
fetchMyRecipes()
</script>

<style scoped>
.profile-page {
  background: #fff;
  border-radius: 12px;
  padding: 32px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.profile-header {
  display: flex;
  align-items: center;
  gap: 20px;
  padding-bottom: 24px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 24px;
}

.profile-header h2 {
  font-size: 24px;
}

.profile-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.profile-role {
  font-size: 14px;
  color: #999;
}

.recipe-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-top: 16px;
}

@media (max-width: 1024px) { .recipe-grid { grid-template-columns: repeat(3, 1fr); } }
@media (max-width: 768px) { .recipe-grid { grid-template-columns: repeat(2, 1fr); } }
@media (max-width: 480px) { .recipe-grid { grid-template-columns: 1fr; } }

.empty-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60px 0;
}
</style>
