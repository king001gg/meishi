<template>
  <div v-if="visible" class="recipe-gen-overlay" @click.self="$emit('close')">
    <div class="recipe-gen-dialog">
      <div class="rgn-header">
        <span>🤖 AI 智能菜谱生成</span>
        <el-button :icon="Close" text @click="$emit('close')" />
      </div>

      <div class="rgn-body">
        <!-- 输入阶段 -->
        <div v-show="!result && !loading" class="rgn-input">
          <div class="rgn-icon">
            <svg viewBox="0 0 80 80" width="60" height="60" fill="none">
              <circle cx="40" cy="40" r="38" stroke="var(--gl-primary)" stroke-width="2" opacity="0.15"/>
              <path d="M24 30 L40 14 L56 30" stroke="var(--gl-primary)" stroke-width="2.5" fill="none" stroke-linecap="round"/>
              <circle cx="40" cy="56" r="12" fill="var(--gl-accent)" opacity="0.2"/>
            </svg>
          </div>
          <el-input
            v-model="ingredients"
            type="textarea"
            :rows="3"
            placeholder="例如：鸡蛋、西红柿、面粉、葱..."
            :maxlength="500"
            show-word-limit
          />
          <div class="rgn-actions">
            <el-button @click="$emit('close')">取消</el-button>
            <el-button type="primary" :disabled="!ingredients.trim()" :loading="loading" @click="generate">
              ✨ 开始生成
            </el-button>
          </div>
        </div>

        <!-- 生成中 -->
        <div v-show="loading" class="rgn-streaming">
          <div class="rgn-stream-header">
            <span class="stream-dot"></span> {{ result ? '✅ 菜谱已生成' : 'AI 正在创作菜谱...' }}
          </div>
          <div class="rgn-stream-content">
            <div>{{ streamText || '正在思考...' }}</div>
            <span v-if="loading && !result" class="stream-cursor">|</span>
          </div>
          <div class="rgn-actions" v-if="result">
            <el-button @click="reset">🔄 重新生成</el-button>
            <el-button type="primary" @click="publish">📝 发布到平台</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Close } from '@element-plus/icons-vue'
import { streamGenerateRecipe } from '@/api/agent'
import { useUserStore } from '@/stores/user'

defineProps({ visible: Boolean })
const emit = defineEmits(['close'])
const router = useRouter()
const userStore = useUserStore()

const ingredients = ref('')
const loading = ref(false)
const streamText = ref('')
const result = ref(null)
let ctrl = null

function extractAndParse(text) {
  let json = text.trim()
  if (json.startsWith('```json')) json = json.slice(7)
  if (json.startsWith('```')) json = json.slice(3)
  if (json.endsWith('```')) json = json.slice(0, -3)
  json = json.trim()
  if (json.startsWith('{')) return JSON.parse(json)
  return null
}

async function generate() {
  if (!ingredients.value.trim()) return
  if (!userStore.isLoggedIn) { ElMessage.warning('请先登录'); return }

  loading.value = true
  streamText.value = ''
  result.value = null

  ctrl = streamGenerateRecipe(ingredients.value, '', {
    onChunk(c) { streamText.value += c },
    onDone() {
      loading.value = false
      if (!result.value && streamText.value) {
        try { result.value = extractAndParse(streamText.value) } catch {}
      }
    },
    onError(e) { ElMessage.error(e.message || '生成失败'); loading.value = false },
  })
}

function reset() { result.value = null; streamText.value = ''; generate() }
function publish() {
  if (!result.value) return
  localStorage.setItem('ai_recipe_draft', JSON.stringify({
    title: result.value.title || '',
    description: result.value.description || '',
    cookingTime: result.value.cookingTime || null,
    difficulty: result.value.difficulty || 1,
    servings: result.value.servings || 2,
    steps: result.value.steps || [],
    tips: result.value.tips || '',
    aiIngredients: result.value.ingredients || [],
  }))
  emit('close')
  router.push('/publish?ai=1')
}
</script>

<style scoped>
.recipe-gen-overlay {
  position: fixed; inset: 0; z-index: 2000;
  background: rgba(0,0,0,0.3);
  display: flex; align-items: center; justify-content: center;
}
.recipe-gen-dialog {
  width: 520px; max-height: 80vh;
  background: #fff; border-radius: 16px;
  box-shadow: 0 16px 48px rgba(0,0,0,0.2);
  overflow: hidden; display: flex; flex-direction: column;
}
.rgn-header {
  display: flex; justify-content: space-between; align-items: center;
  padding: 16px 20px; font-size: 16px; font-weight: 600;
  background: linear-gradient(135deg, var(--gl-primary), var(--gl-primary-dark));
  color: #fff;
}
.rgn-body { padding: 20px; overflow-y: auto; }
.rgn-input { text-align: center; }
.rgn-icon { margin-bottom: 16px; }
.rgn-actions { display: flex; justify-content: center; gap: 12px; margin-top: 20px; }

.rgn-streaming { }
.rgn-stream-header { display: flex; align-items: center; gap: 8px; font-weight: 600; color: var(--gl-primary); margin-bottom: 12px; }
.stream-dot { width: 10px; height: 10px; border-radius: 50%; background: var(--gl-accent); animation: pulse 1.5s infinite; }
@keyframes pulse { 0%,100%{opacity:1;transform:scale(1)} 50%{opacity:.5;transform:scale(1.2)} }
.rgn-stream-content { background: var(--gl-bg-page); border-radius: 12px; padding: 16px; min-height: 100px; max-height: 300px; overflow-y: auto; font-size: 14px; line-height: 1.8; white-space: pre-wrap; }
.stream-cursor { animation: blink .8s infinite; color: var(--gl-primary); }
@keyframes blink { 0%,100%{opacity:1} 50%{opacity:0} }
</style>
