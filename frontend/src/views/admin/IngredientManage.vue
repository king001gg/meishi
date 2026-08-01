<template>
  <div class="manage-page">
    <div class="manage-toolbar">
      <el-input v-model="keyword" placeholder="搜索食材..." clearable style="width: 240px" @input="onSearchInput" />
      <el-button type="primary" style="margin-left: 12px" @click="showDialog()">添加食材</el-button>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="180" />
      <el-table-column prop="name" label="名称" width="150" />
      <el-table-column label="图片" width="100">
        <template #default="{ row }">
          <el-image v-if="row.image" :src="getImageUrl(row.image)" style="width: 50px; height: 50px; border-radius: 6px" fit="cover" />
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述" show-overflow-tooltip />
      <el-table-column prop="createdAt" label="创建时间" width="180" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="showDialog(row)">编辑</el-button>
          <el-popconfirm :title="`确定删除食材「${row.name}」？`" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button size="small" type="danger">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination v-model:current-page="page" :page-size="size" :total="total" layout="prev, pager, next" @current-change="fetchData" />
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑食材' : '添加食材'" width="500px" @closed="resetForm">
      <el-form ref="dialogFormRef" :model="form" :rules="dialogRules" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="食材名称" />
        </el-form-item>
        <el-form-item label="图片">
          <ImageUpload v-model="form.image" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getIngredientList, createIngredient, updateIngredient, deleteIngredient } from '@/api/ingredient'
import { ElMessage } from 'element-plus'
import { getImageUrl } from '@/utils'
import ImageUpload from '@/components/ImageUpload.vue'

const tableData = ref([])
const loading = ref(false)
const keyword = ref('')
const page = ref(1)
const size = ref(10)
const total = ref(0)

const dialogVisible = ref(false)
const dialogFormRef = ref(null)
const editingId = ref(null)
const saving = ref(false)
const form = reactive({ name: '', image: '', description: '' })

const dialogRules = {
  name: [{ required: true, message: '请输入食材名称', trigger: 'blur' }],
}

let searchTimer = null

function onSearchInput() {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    page.value = 1
    fetchData()
  }, 300)
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getIngredientList({ page: page.value, size: size.value, keyword: keyword.value })
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
}

function showDialog(row) {
  if (row) {
    editingId.value = row.id
    form.name = row.name
    form.image = row.image || ''
    form.description = row.description || ''
  } else {
    editingId.value = null
    resetForm()
  }
  dialogVisible.value = true
}

function resetForm() {
  form.name = ''
  form.image = ''
  form.description = ''
  dialogFormRef.value?.resetFields()
}

async function handleSave() {
  const valid = await dialogFormRef.value?.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    if (editingId.value) {
      await updateIngredient(editingId.value, { ...form })
      ElMessage.success('更新成功')
    } else {
      await createIngredient({ ...form })
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}

async function handleDelete(id) {
  try {
    await deleteIngredient(id)
    ElMessage.success('删除成功')
    fetchData()
  } catch {
    // 拦截器已提示
  }
}

onMounted(fetchData)
</script>

<style scoped>
.manage-page { background: #fff; padding: 20px; border-radius: 8px; }
.manage-toolbar { margin-bottom: 16px; display: flex; }
.pagination-wrap { display: flex; justify-content: center; margin-top: 20px; }
</style>
