<template>
  <div class="manage-page">
    <div class="manage-toolbar">
      <el-button type="primary" @click="showDialog()">添加分类</el-button>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="200" />
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="sortOrder" label="排序" width="100" />
      <el-table-column prop="createdAt" label="创建时间" width="180" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="showDialog(row)">编辑</el-button>
          <el-popconfirm :title="`确定删除分类「${row.name}」？`" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button size="small" type="danger">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑分类' : '添加分类'" width="400px" @closed="resetForm">
      <el-form ref="dialogFormRef" :model="form" :rules="dialogRules" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="分类名称" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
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
import { getCategoryList, createCategory, updateCategory, deleteCategory } from '@/api/category'
import { ElMessage } from 'element-plus'

const tableData = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const dialogFormRef = ref(null)
const editingId = ref(null)
const saving = ref(false)
const form = reactive({ name: '', sortOrder: 0 })

const dialogRules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getCategoryList()
    tableData.value = res.data || []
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
    form.sortOrder = row.sortOrder || 0
  } else {
    editingId.value = null
    resetForm()
  }
  dialogVisible.value = true
}

function resetForm() {
  form.name = ''
  form.sortOrder = 0
  dialogFormRef.value?.resetFields()
}

async function handleSave() {
  const valid = await dialogFormRef.value?.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    if (editingId.value) {
      await updateCategory(editingId.value, { ...form })
      ElMessage.success('更新成功')
    } else {
      await createCategory({ ...form })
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
    await deleteCategory(id)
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
.manage-toolbar { margin-bottom: 16px; }
</style>
