<template>
  <div>
    <AppHeader />
    <div class="page-container">
      <div class="search-header">
        <h2 class="search-title">搜索 "{{ keyword }}"</h2>
        <el-select
          v-model="query.sortBy"
          style="width: 140px"
          @change="onSortChange"
        >
          <el-option label="最新发布" value="newest" />
          <el-option label="最多浏览" value="popular" />
        </el-select>
      </div>

      <div v-if="loading" class="loading-wrap">
        <el-skeleton :rows="3" animated />
      </div>
      <div v-else-if="recipes.length === 0" class="empty-wrap">
        <el-empty description="未找到相关菜谱" />
      </div>
      <div v-else class="recipe-grid">
        <RecipeCard v-for="recipe in recipes" :key="recipe.id" :recipe="recipe" />
      </div>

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
import { ref, reactive, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getRecipeList } from '@/api/recipe'
import AppHeader from '@/components/layout/AppHeader.vue'
import AppFooter from '@/components/layout/AppFooter.vue'
import RecipeCard from '@/components/RecipeCard.vue'

const route = useRoute()
const keyword = ref(route.query.keyword || '')
const recipes = ref([])
const loading = ref(false)
const total = ref(0)

const query = reactive({ page: 1, size: 12, sortBy: 'newest' })

watch(
  () => route.query.keyword,
  (val) => {
    keyword.value = val || ''
    query.page = 1
    fetchRecipes()
  },
  { immediate: true }
)

async function fetchRecipes() {
  if (!keyword.value) return
  loading.value = true
  try {
    const res = await getRecipeList({ page: query.page, size: query.size, keyword: keyword.value, sortBy: query.sortBy })
    recipes.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
}

function onSortChange() {
  query.page = 1
  fetchRecipes()
}
</script>

<style scoped>
.search-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  flex-wrap: wrap;
  gap: 12px;
}

.search-title {
  font-size: 22px;
  color: var(--gl-ink);
  margin-bottom: 0;
}

.recipe-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

@media (max-width: 1024px) { .recipe-grid { grid-template-columns: repeat(3, 1fr); } }
@media (max-width: 768px) { .recipe-grid { grid-template-columns: repeat(2, 1fr); } }
@media (max-width: 480px) { .recipe-grid { grid-template-columns: 1fr; } }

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
