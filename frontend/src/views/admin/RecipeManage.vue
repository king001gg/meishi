<template>
  <div class="manage-page">
    <div class="manage-toolbar">
      <el-input
        v-model="keyword"
        placeholder="搜索菜谱..."
        clearable
        style="width: 240px"
        @input="onSearchInput"
      />
    </div>

    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="180" />
      <el-table-column prop="title" label="标题" width="200" />
      <el-table-column label="封面" width="100">
        <template #default="{ row }">
          <el-image
            v-if="row.coverImage"
            :src="getImageUrl(row.coverImage)"
            style="width: 60px; height: 60px; border-radius: 6px"
            fit="cover"
          />
        </template>
      </el-table-column>
      <el-table-column prop="user.nickname" label="发布者" width="120">
        <template #default="{ row }">
          {{ row.user?.nickname || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="difficulty" label="难度" width="80">
        <template #default="{ row }">
          <el-tag :type="difficultyType(row.difficulty)">{{ difficultyLabel(row.difficulty) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="viewCount" label="浏览" width="80" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'PUBLISHED' ? 'success' : 'info'">
            {{ row.status === 'PUBLISHED' ? '已发布' : '草稿' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="发布时间" width="180" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="$router.push(`/recipe/${row.id}`)">查看</el-button>
          <el-popconfirm :title="`确定删除菜谱「${row.title}」？`" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button size="small" type="danger">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="page"
        :page-size="size"
        :total="total"
        layout="prev, pager, next"
        @current-change="fetchData"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { getRecipeList, deleteRecipe } from '@/api/recipe'
import { ElMessage } from 'element-plus'
import { getImageUrl, difficultyLabel, difficultyType } from '@/utils'

const tableData = ref([])
const loading = ref(false)
const keyword = ref('')
const page = ref(1)
const size = ref(10)
const total = ref(0)

let searchTimer = null

function onSearchInput() {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    page.value = 1
    fetchData()
  }, 300)
}

onBeforeUnmount(() => {
  clearTimeout(searchTimer)
})

async function fetchData() {
  loading.value = true
  try {
    const res = await getRecipeList({ page: page.value, size: size.value, keyword: keyword.value })
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
}

async function handleDelete(id) {
  try {
    await deleteRecipe(id)
    ElMessage.success('删除成功')
    fetchData()
  } catch {
    // 拦截器已提示
  }
}

onMounted(fetchData)
</script>

<style scoped>
.manage-page {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
}

.manage-toolbar {
  margin-bottom: 16px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
