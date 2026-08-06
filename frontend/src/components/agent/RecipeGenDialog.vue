<template>
  <el-dialog
    v-model="visible"
    title="🤖 AI 智能菜谱生成"
    width="560px"
    :close-on-click-modal="false"
    destroy-on-close
    class="recipe-gen-dialog"
  >
    <!-- 输入阶段 -->
    <div v-if="!generatedRecipe && !isGenerating" class="gen-input-stage">
      <div class="gen-icon-wrap">
        <svg viewBox="0 0 80 80" width="80" height="80" fill="none">
          <circle cx="40" cy="40" r="38" stroke="var(--gl-primary)" stroke-width="2" opacity="0.15"/>
          <path d="M24,30 L40,14 L56,30" stroke="var(--gl-primary)" stroke-width="2.5" fill="none" stroke-linecap="round"/>
          <path d="M28,34 L40,22 L52,34" stroke="var(--gl-accent)" stroke-width="2" fill="none" stroke-linecap="round" opacity="0.6"/>
          <circle cx="40" cy="56" r="12" fill="var(--gl-accent)" opacity="0.2"/>
          <path d="M34,56 L38,60 L48,50" stroke="var(--gl-accent)" stroke-width="2.5" fill="none" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
      </div>

      <el-form label-position="top">
        <el-form-item label="请输入你有的食材（用逗号或空格分隔）">
          <el-input
            v-model="ingredients"
            type="textarea"
            :rows="3"
            placeholder="例如：鸡蛋、西红柿、面粉、葱..."
            :maxlength="500"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="烹饪偏好（可选）">
          <el-select
            v-model="preferences"
            placeholder="选择偏好"
            clearable
            style="width: 100%"
          >
            <el-option label="无特别偏好" value="" />
            <el-option label="🌶️ 辣味" value="辣味" />
            <el-option label="🥬 素食" value="素食" />
            <el-option label="🍖 荤菜" value="荤菜" />
            <el-option label="🥗 低脂健康" value="低脂健康" />
            <el-option label="🍜 汤羹" value="汤羹" />
            <el-option label="🧁 甜品" value="甜品" />
            <el-option label="🍰 烘焙" value="烘焙" />
          </el-select>
        </el-form-item>
      </el-form>

      <div class="gen-actions">
        <el-button @click="visible = false">取消</el-button>
        <el-button
          type="primary"
          :disabled="!ingredients.trim()"
          :loading="isGenerating"
          @click="handleGenerate"
        >
          {{ isGenerating ? '生成中...' : '✨ 开始生成' }}
        </el-button>
      </div>
    </div>

    <!-- 生成中 -->
    <div v-else-if="isGenerating" class="gen-streaming">
      <div class="gen-streaming-header">
        <span class="streaming-dot"></span> AI 正在创作菜谱...
      </div>
      <div class="gen-streaming-content">
        <div class="streaming-text">{{ streamingText || '正在思考...' }}</div>
        <span v-if="!generatedRecipe" class="streaming-cursor">|</span>
      </div>
      <div class="gen-actions">
        <el-button @click="stopGeneration" :disabled="!!generatedRecipe">
          {{ generatedRecipe ? '已完成' : '停止' }}
        </el-button>
        <el-button
          v-if="generatedRecipe"
          type="primary"
          @click="handlePublishRecipe"
        >
          📝 发布到平台
        </el-button>
      </div>
    </div>

    <!-- 结果预览 -->
    <div v-if="generatedRecipe" class="gen-result">
      <div class="gen-recipe-card">
        <h2 class="gen-recipe-title">{{ generatedRecipe.title }}</h2>
        <p class="gen-recipe-desc">{{ generatedRecipe.description }}</p>

        <div class="gen-recipe-meta">
          <el-tag :type="difficultyTagType(generatedRecipe.difficulty)" effect="light">
            {{ difficultyText(generatedRecipe.difficulty) }}
          </el-tag>
          <span>⏱ {{ generatedRecipe.cookingTime }}分钟</span>
          <span>🍽 {{ generatedRecipe.servings }}人份</span>
        </div>

        <div class="gen-recipe-section" v-if="generatedRecipe.ingredients?.length">
          <h4>📋 食材清单</h4>
          <div class="gen-ingredients">
            <el-tag
              v-for="(ing, i) in generatedRecipe.ingredients"
              :key="i"
              size="large"
              effect="plain"
            >
              {{ ing.name }} {{ ing.amount }}{{ ing.unit }}
            </el-tag>
          </div>
        </div>

        <div class="gen-recipe-section" v-if="generatedRecipe.steps?.length">
          <h4>👨‍🍳 烹饪步骤</h4>
          <div class="gen-steps">
            <div
              v-for="(step, i) in generatedRecipe.steps"
              :key="i"
              class="gen-step-item"
            >
              <span class="gen-step-num">{{ i + 1 }}</span>
              <span>{{ step }}</span>
            </div>
          </div>
        </div>

        <div class="gen-recipe-tips" v-if="generatedRecipe.tips">
          <h4>💡 小贴士</h4>
          <p>{{ generatedRecipe.tips }}</p>
        </div>
      </div>

      <div class="gen-actions">
        <el-button @click="handleRegenerate">🔄 重新生成</el-button>
        <el-button type="primary" @click="handlePublishRecipe">📝 发布到平台</el-button>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { streamGenerateRecipe } from '@/api/agent'
import { useUserStore } from '@/stores/user'

const visible = defineModel('visible', { default: false })
const router = useRouter()
const userStore = useUserStore()

const ingredients = ref('')
const preferences = ref('')
const isGenerating = ref(false)
const streamingText = ref('')
const generatedRecipe = ref(null)
let abortCtrl = null

function difficultyText(d) {
  return d === 1 ? '简单' : d === 2 ? '中等' : '困难'
}

function difficultyTagType(d) {
  return d === 1 ? 'success' : d === 2 ? 'warning' : 'danger'
}

async function handleGenerate() {
  if (!ingredients.value.trim()) return

  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录后再使用菜谱生成功能')
    return
  }

  isGenerating.value = true
  streamingText.value = ''
  generatedRecipe.value = null

  abortCtrl = streamGenerateRecipe(ingredients.value, preferences.value, {
    onChunk: (chunk) => {
      streamingText.value += chunk
    },
    onDone: () => {
      isGenerating.value = false
    },
    onError: (err) => {
      ElMessage.error(err.message || '生成失败')
      isGenerating.value = false
    },
    onRecipe: (json) => {
      try {
        generatedRecipe.value = JSON.parse(json)
      } catch {
        // 解析失败，但流式文本已经显示了
      }
    },
  })
}

function stopGeneration() {
  abortCtrl?.abort()
  isGenerating.value = false
}

function handleRegenerate() {
  generatedRecipe.value = null
  streamingText.value = ''
  handleGenerate()
}

function handlePublishRecipe() {
  if (!generatedRecipe.value) return
  // 将生成的菜谱存到 localStorage，跳转到发布页
  localStorage.setItem('ai_recipe_draft', JSON.stringify({
    title: generatedRecipe.value.title || '',
    description: generatedRecipe.value.description || '',
    cookingTime: generatedRecipe.value.cookingTime || null,
    difficulty: generatedRecipe.value.difficulty || 1,
    servings: generatedRecipe.value.servings || 2,
    steps: generatedRecipe.value.steps || [],
    tips: generatedRecipe.value.tips || '',
    aiIngredients: generatedRecipe.value.ingredients || [],
  }))
  visible.value = false
  router.push('/publish?ai=1')
  ElMessage.success('AI 菜谱已就绪，请完善后发布！')
}
</script>

<style scoped>
.gen-input-stage {
  text-align: center;
}

.gen-icon-wrap {
  margin-bottom: 20px;
}

.gen-actions {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin-top: 20px;
}

/* 流式生成 */
.gen-streaming {
  padding: 12px 0;
}

.gen-streaming-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  color: var(--gl-primary);
  font-weight: 600;
}

.streaming-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: var(--gl-accent);
  animation: pulse 1.5s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.5; transform: scale(1.2); }
}

.gen-streaming-content {
  background: var(--gl-bg-page, #F5F0E8);
  border-radius: 12px;
  padding: 16px;
  min-height: 120px;
  max-height: 300px;
  overflow-y: auto;
  font-size: 14px;
  line-height: 1.8;
  white-space: pre-wrap;
}

.streaming-cursor {
  display: inline-block;
  animation: blink 0.8s infinite;
  color: var(--gl-primary);
}

/* 结果预览 */
.gen-recipe-card {
  background: var(--gl-bg-card, #FAF8F3);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 16px;
}

.gen-recipe-title {
  font-size: 22px;
  color: var(--gl-ink);
  margin-bottom: 6px;
}

.gen-recipe-desc {
  color: var(--gl-ink-light);
  font-size: 14px;
  margin-bottom: 12px;
}

.gen-recipe-meta {
  display: flex;
  gap: 12px;
  align-items: center;
  margin-bottom: 16px;
  font-size: 13px;
  color: var(--gl-ink-light);
}

.gen-recipe-section {
  margin-bottom: 14px;
}

.gen-recipe-section h4,
.gen-recipe-tips h4 {
  font-size: 14px;
  margin-bottom: 8px;
  color: var(--gl-primary-dark);
}

.gen-ingredients {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.gen-steps {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.gen-step-item {
  display: flex;
  gap: 10px;
  font-size: 13px;
  line-height: 1.6;
}

.gen-step-num {
  width: 22px;
  height: 22px;
  min-width: 22px;
  background: var(--gl-primary);
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: bold;
}

.gen-recipe-tips {
  background: var(--gl-bg-green, #E8F5EE);
  border-radius: 8px;
  padding: 12px;
}

.gen-recipe-tips p {
  font-size: 13px;
  color: var(--gl-ink-light);
}

@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0; }
}
</style>
