<template>
  <div>
    <AppHeader />

    <!-- 桂林山水 Hero 横幅 -->
    <div class="hero-banner">
      <div class="hero-content page-container">
        <div class="hero-text">
          <h1 class="hero-title">桂林山水甲天下</h1>
          <p class="hero-subtitle">品味桂林，从这里开始。发现地道美食，分享烹饪之乐。</p>
          <div class="hero-actions">
            <el-button type="primary" size="large" round @click="$router.push('/publish')">
              <el-icon><Plus /></el-icon> 发布菜谱
            </el-button>
            <el-button type="warning" size="large" round @click="openRecipeGen">
              🤖 AI 生成菜谱
            </el-button>
          </div>
        </div>
        <div class="hero-illustration">
          <svg viewBox="0 0 280 120" class="hero-svg" fill="none">
            <!-- 远山 -->
            <path d="M0,90 L30,30 L55,55 L85,20 L115,50 L140,35 L170,55 L195,25 L225,50 L250,40 L280,70 L280,120 L0,120Z" fill="var(--gl-primary)" opacity="0.12"/>
            <!-- 近山 -->
            <path d="M0,120 L25,70 L50,90 L80,55 L110,85 L135,65 L160,80 L190,60 L220,82 L250,70 L280,100 L280,120 L0,120Z" fill="var(--gl-primary)" opacity="0.25"/>
            <!-- 水面 -->
            <rect x="0" y="108" width="280" height="12" fill="var(--gl-secondary)" opacity="0.15" rx="2"/>
            <!-- 小竹筏 -->
            <g class="raft" opacity="0.5">
              <rect x="100" y="102" width="24" height="3" rx="1.5" fill="var(--gl-accent)"/>
              <line x1="112" y1="99" x2="112" y2="102" stroke="var(--gl-ink)" stroke-width="0.8"/>
            </g>
            <!-- 云雾 -->
            <ellipse cx="180" cy="40" rx="50" ry="10" fill="white" opacity="0.4"/>
            <ellipse cx="100" cy="50" rx="35" ry="7" fill="white" opacity="0.3"/>
          </svg>
        </div>
      </div>
    </div>

    <!-- 分类筛选栏 -->
    <div class="category-bar">
      <div class="page-container category-bar-inner">
        <el-radio-group v-model="activeCategory" size="large" @change="onCategoryChange">
          <el-radio-button :value="null">全部</el-radio-button>
          <el-radio-button
            v-for="cat in categories"
            :key="cat.id"
            :value="cat.id"
          >
            {{ cat.name }}
          </el-radio-button>
        </el-radio-group>
        <el-select
          v-model="query.sortBy"
          style="width: 140px"
          @change="onSortChange"
        >
          <el-option label="最新发布" value="newest" />
          <el-option label="最多浏览" value="popular" />
        </el-select>
      </div>
    </div>

    <!-- 菜谱列表 -->
    <div class="page-container">
      <div v-if="loading" class="loading-wrap">
        <el-skeleton :rows="3" animated />
      </div>

      <div v-else-if="recipes.length === 0" class="empty-wrap">
        <el-empty description="暂无菜谱，快去发布第一篇吧！" />
      </div>

      <div v-else class="recipe-grid">
        <RecipeCard
          v-for="recipe in recipes"
          :key="recipe.id"
          :recipe="recipe"
        />
      </div>

      <!-- 分页 -->
      <div v-if="total > query.size" class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.page"
          :page-size="query.size"
          :total="total"
          layout="prev, pager, next"
          @current-change="fetchRecipes"
        />
      </div>
    </div>

    <AppFooter />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getRecipeList } from '@/api/recipe'
import { getCategoryList } from '@/api/category'
import AppHeader from '@/components/layout/AppHeader.vue'
import AppFooter from '@/components/layout/AppFooter.vue'
import RecipeCard from '@/components/RecipeCard.vue'

const categories = ref([])
const activeCategory = ref(null)
const recipes = ref([])
const loading = ref(false)
const total = ref(0)

const query = reactive({
  page: 1,
  size: 12,
  categoryId: null,
  sortBy: 'newest',
})

async function fetchCategories() {
  try {
    const res = await getCategoryList()
    categories.value = res.data || []
  } catch {}
}

async function fetchRecipes() {
  loading.value = true
  try {
    const res = await getRecipeList({ ...query, categoryId: activeCategory.value })
    recipes.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
}

function onCategoryChange(val) {
  query.categoryId = val
  query.page = 1
  fetchRecipes()
}

function onSortChange() {
  query.page = 1
  fetchRecipes()
}

function openRecipeGen() {
  window.__openRecipeGen?.()
}

onMounted(() => {
  fetchCategories()
  fetchRecipes()
})
</script>

<style scoped>
/* ── Hero 横幅 ── */
.hero-banner {
  background: linear-gradient(160deg, #E8F5EE 0%, #EDF6F8 40%, #F5F0E8 100%);
  padding: 40px 0;
  margin-bottom: 0;
}

.hero-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 32px;
}

.hero-text {
  flex: 1;
}

.hero-title {
  font-family: 'STKaiti', 'KaiTi', 'STSong', serif;
  font-size: 36px;
  font-weight: 700;
  color: var(--gl-primary-dark);
  margin-bottom: 12px;
  letter-spacing: 4px;
}

.hero-subtitle {
  font-size: 16px;
  color: var(--gl-ink-light);
  line-height: 1.6;
}

.hero-illustration {
  flex-shrink: 0;
  width: 280px;
}

.hero-svg {
  width: 100%;
  height: auto;
}

.raft {
  animation: raft-float 4s ease-in-out infinite;
}

@keyframes raft-float {
  0%, 100% { transform: translateX(0) rotate(-0.5deg); }
  50%      { transform: translateX(8px) rotate(0.5deg); }
}

.hero-actions {
  display: flex;
  gap: 12px;
  margin-top: 16px;
}

@media (max-width: 640px) {
  .hero-illustration { display: none; }
  .hero-title { font-size: 26px; }
}

/* ── 分类栏 ── */
.category-bar {
  background: #fff;
  padding: 16px 0;
  box-shadow: 0 1px 4px rgba(45, 139, 94, 0.05);
  margin-bottom: 24px;
}

.category-bar-inner {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.recipe-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

@media (max-width: 1024px) {
  .recipe-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .recipe-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 480px) {
  .recipe-grid {
    grid-template-columns: 1fr;
  }
}

.loading-wrap,
.empty-wrap {
  padding: 80px 0;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  padding: 40px 0;
}
</style>
