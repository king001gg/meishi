<template>
  <div>
    <AppHeader />
    <div class="page-container">
      <div class="publish-form">
        <h2>{{ isEdit ? '编辑菜谱' : '发布菜谱' }}</h2>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="100px"
          size="large"
        >
          <!-- 标题 -->
          <el-form-item label="菜谱名称" prop="title">
            <el-input v-model="form.title" placeholder="请输入菜谱名称" maxlength="100" show-word-limit />
          </el-form-item>

          <!-- 封面图 -->
          <el-form-item label="封面图">
            <ImageUpload v-model="form.coverImage" />
          </el-form-item>

          <!-- 分类 -->
          <el-form-item label="分类" prop="categoryId">
            <el-select v-model="form.categoryId" placeholder="请选择分类" clearable>
              <el-option
                v-for="cat in categories"
                :key="cat.id"
                :label="cat.name"
                :value="cat.id"
              />
            </el-select>
          </el-form-item>

          <!-- 烹饪信息 -->
          <el-row :gutter="16">
            <el-col :span="8">
              <el-form-item label="烹饪时长">
                <el-input-number v-model="form.cookingTime" :min="0" placeholder="分钟" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="难度">
                <el-rate v-model="form.difficulty" :max="3" show-text :texts="['简单', '中等', '困难']" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="几人份">
                <el-input-number v-model="form.servings" :min="1" />
              </el-form-item>
            </el-col>
          </el-row>

          <!-- 简介 -->
          <el-form-item label="简介">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="3"
              placeholder="简单描述一下这道菜..."
              maxlength="500"
              show-word-limit
            />
          </el-form-item>

          <!-- 烹饪步骤 -->
          <el-form-item label="烹饪步骤">
            <div class="steps-editor">
              <div
                v-for="(step, idx) in form.steps"
                :key="idx"
                class="step-row"
              >
                <span class="step-num">{{ idx + 1 }}</span>
                <el-input v-model="form.steps[idx]" placeholder="输入步骤内容" />
                <el-button type="danger" :icon="Delete" circle @click="removeStep(idx)" />
              </div>
              <el-button type="primary" :icon="Plus" @click="addStep">添加步骤</el-button>
            </div>
          </el-form-item>

          <!-- 食材列表 -->
          <el-form-item label="所需食材">
            <div class="ingredients-editor">
              <div
                v-for="(item, idx) in form.ingredients"
                :key="idx"
                class="ingredient-row"
              >
                <el-select
                  v-model="item.ingredientId"
                  placeholder="选择食材"
                  filterable
                  style="width: 200px"
                >
                  <el-option
                    v-for="(ing, i) in allIngredients"
                    :key="ing.id + '_' + i"
                    :label="ing.name"
                    :value="ing.id"
                  />
                </el-select>
                <el-input v-model="item.amount" placeholder="用量" style="width: 100px" />
                <el-select v-model="item.unit" placeholder="单位" style="width: 100px">
                  <el-option label="克" value="克" />
                  <el-option label="个" value="个" />
                  <el-option label="勺" value="勺" />
                  <el-option label="根" value="根" />
                  <el-option label="片" value="片" />
                  <el-option label="瓣" value="瓣" />
                  <el-option label="适量" value="适量" />
                </el-select>
                <el-button type="danger" :icon="Delete" circle @click="removeIngredient(idx)" />
              </div>
              <el-button type="primary" :icon="Plus" @click="addIngredient">添加食材</el-button>
            </div>
          </el-form-item>

          <el-form-item>
            <el-button type="primary" :loading="submitting" @click="handleSubmit">
              {{ isEdit ? '保存修改' : '发布菜谱' }}
            </el-button>
            <el-button @click="$router.back()">取消</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { createRecipe, updateRecipe, getRecipeDetail } from '@/api/recipe'
import { getCategoryList } from '@/api/category'
import { getIngredientList } from '@/api/ingredient'
import { ElMessage } from 'element-plus'
import { Plus, Delete } from '@element-plus/icons-vue'
import AppHeader from '@/components/layout/AppHeader.vue'
import AppFooter from '@/components/layout/AppFooter.vue'
import ImageUpload from '@/components/ImageUpload.vue'

const route = useRoute()
const router = useRouter()

const formRef = ref(null)
const submitting = ref(false)
const categories = ref([])
const allIngredients = ref([])

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  title: '',
  description: '',
  coverImage: '',
  cookingTime: null,
  difficulty: 1,
  servings: 2,
  categoryId: null,
  steps: [],
  ingredients: [],
})

const rules = {
  title: [{ required: true, message: '请输入菜谱名称', trigger: 'blur' }],
  difficulty: [{ required: true, message: '请选择难度', trigger: 'change' }],
}

function addStep() {
  form.steps.push('')
}

function removeStep(idx) {
  form.steps.splice(idx, 1)
}

function addIngredient() {
  form.ingredients.push({ ingredientId: null, amount: '', unit: '' })
}

function removeIngredient(idx) {
  form.ingredients.splice(idx, 1)
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  // 校验步骤和食材
  const validSteps = form.steps.filter(s => s.trim())
  if (validSteps.length === 0) {
    ElMessage.warning('请至少添加一个烹饪步骤')
    return
  }
  const validIngredients = form.ingredients.filter(i => i.ingredientId)
  if (validIngredients.length === 0) {
    ElMessage.warning('请至少选择一个食材')
    return
  }

  submitting.value = true
  try {
    const data = {
      ...form,
      steps: JSON.stringify(validSteps),
      ingredients: validIngredients,
    }

    if (isEdit.value) {
      await updateRecipe(route.params.id, data)
      ElMessage.success('更新成功')
    } else {
      await createRecipe(data)
      ElMessage.success('发布成功')
    }
    router.push('/')
  } catch {
    // 拦截器已提示
  } finally {
    submitting.value = false
  }
}

async function fetchEditData() {
  try {
    const res = await getRecipeDetail(route.params.id)
    const r = res.data
    Object.assign(form, {
      title: r.title,
      description: r.description || '',
      coverImage: r.coverImage || '',
      cookingTime: r.cookingTime,
      difficulty: r.difficulty,
      servings: r.servings,
      categoryId: r.categoryId,
      steps: typeof r.steps === 'string' ? JSON.parse(r.steps) : (r.steps || []),
      ingredients: (r.ingredients || []).map(ri => ({
        ingredientId: ri.ingredientId,
        amount: ri.amount || '',
        unit: ri.unit || '',
      })),
    })
  } catch {
    // 拦截器已提示
  }
}

onMounted(async () => {
  try {
    const [catRes, ingRes] = await Promise.all([
      getCategoryList(),
      getIngredientList({ page: 1, size: 100 }),
    ])
    categories.value = catRes.data || []
    // 去重: 按 id 过滤重复项
    const seen = new Set()
    allIngredients.value = (ingRes.data?.records || []).filter(ing => {
      if (seen.has(ing.id)) return false
      seen.add(ing.id)
      return true
    })
  } catch {
    // 拦截器已提示
  }

  // 处理 AI 生成的菜谱草稿
  if (route.query.ai === '1') {
    const draft = localStorage.getItem('ai_recipe_draft')
    if (draft) {
      try {
        const data = JSON.parse(draft)
        form.title = data.title || ''
        form.description = data.description || ''
        form.cookingTime = data.cookingTime || null
        form.difficulty = data.difficulty || 1
        form.servings = data.servings || 2
        if (data.steps?.length) {
          form.steps = data.steps
        }
        if (data.aiIngredients?.length) {
          form.ingredients = data.aiIngredients.map(ing => ({
            ingredientId: null,
            amount: ing.amount || '',
            unit: ing.unit || '',
            _name: ing.name || '',
          }))
        }
        localStorage.removeItem('ai_recipe_draft')
        ElMessage.success('AI 生成的菜谱已填充，请完善后发布！')
      } catch {}
    }
  }

  if (isEdit.value) {
    fetchEditData()
  }
})
</script>

<style scoped>
.publish-form {
  max-width: 800px;
  margin: 0 auto;
  background: var(--gl-bg-card);
  padding: 40px;
  border-radius: var(--gl-radius-lg);
  box-shadow: var(--gl-shadow-card);
}

.publish-form h2 {
  font-size: 24px;
  margin-bottom: 32px;
  text-align: center;
}

.steps-editor,
.ingredients-editor {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.step-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.step-num {
  width: 28px;
  height: 28px;
  min-width: 28px;
  background: var(--gl-primary);
  color: #fff;
  clip-path: polygon(50% 0%, 100% 100%, 0% 100%);
  display: flex;
  align-items: flex-end;
  justify-content: center;
  padding-bottom: 2px;
  font-size: 12px;
}

.ingredient-row {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}
</style>
