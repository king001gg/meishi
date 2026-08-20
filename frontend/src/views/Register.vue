<template>
  <div class="auth-page">
    <div class="auth-card">
      <h2>注册</h2>
      <p class="subtitle">创建你的Delicious账号</p>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="0"
        size="large"
        @submit.prevent="handleRegister"
      >
        <el-form-item prop="nickname">
          <el-input v-model="form.nickname" placeholder="请输入昵称" :prefix-icon="User" />
        </el-form-item>

        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" :prefix-icon="Avatar" />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码 (至少6位)"
            :prefix-icon="Lock"
            show-password
            @input="checkPasswordStrength"
          />
          <div v-if="form.password" class="password-strength">
            <div class="strength-bar">
              <div :class="['strength-fill', strengthClass]"></div>
            </div>
            <span :class="['strength-text', strengthClass]">{{ strengthText }}</span>
          </div>
        </el-form-item>

        <el-form-item prop="confirmPassword">
          <el-input
            v-model="form.confirmPassword"
            type="password"
            placeholder="请确认密码"
            :prefix-icon="Lock"
            show-password
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" native-type="submit" :loading="loading" class="submit-btn">
            注册
          </el-button>
        </el-form-item>
      </el-form>

      <p class="switch-text">
        已有账号？
        <router-link to="/login">立即登录</router-link>
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { User, Lock, Avatar } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)
const strengthClass = ref('')
const strengthText = ref('')

const form = reactive({
  nickname: '',
  username: '',
  password: '',
  confirmPassword: '',
})

function checkPasswordStrength() {
  const pwd = form.password
  if (!pwd) {
    strengthClass.value = ''
    strengthText.value = ''
    return
  }
  let score = 0
  if (pwd.length >= 8) score++
  if (/[a-z]/.test(pwd) && /[A-Z]/.test(pwd)) score++
  if (/\d/.test(pwd)) score++
  if (/[^a-zA-Z0-9]/.test(pwd)) score++

  if (score <= 1) {
    strengthClass.value = 'weak'
    strengthText.value = '弱'
  } else if (score === 2) {
    strengthClass.value = 'medium'
    strengthText.value = '中'
  } else {
    strengthClass.value = 'strong'
    strengthText.value = '强'
  }
}

const validateConfirm = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次密码输入不一致'))
  } else {
    callback()
  }
}

const rules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, message: '用户名至少3位', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' },
  ],
}

async function handleRegister() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.register({
      nickname: form.nickname,
      username: form.username,
      password: form.password,
    })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(160deg, #E8F5EE 0%, #EDF6F8 30%, #D4E8DC 70%, #F5F0E8 100%);
}

.auth-card {
  width: 400px;
  background: #fff;
  padding: 48px 40px;
  border-radius: var(--gl-radius-lg);
  box-shadow: var(--gl-shadow-lg);
}

.auth-card h2 {
  font-size: 28px;
  color: var(--gl-ink);
  text-align: center;
  margin-bottom: 8px;
}

.subtitle {
  text-align: center;
  color: #999;
  margin-bottom: 32px;
}

.submit-btn {
  width: 100%;
}

.switch-text {
  text-align: center;
  color: var(--gl-ink-lighter);
  font-size: 14px;
}

.switch-text a {
  color: var(--gl-primary);
}

.password-strength {
  margin-top: 8px;
}

.strength-bar {
  height: 4px;
  background: #ebeef5;
  border-radius: 2px;
  overflow: hidden;
}

.strength-fill {
  height: 100%;
  border-radius: 2px;
  transition: width 0.3s, background 0.3s;
  width: 0;
}

.strength-fill.weak { width: 33%; background: #f56c6c; }
.strength-fill.medium { width: 66%; background: #e6a23c; }
.strength-fill.strong { width: 100%; background: #67c23a; }

.strength-text {
  font-size: 12px;
  margin-top: 4px;
  display: inline-block;
}

.strength-text.weak { color: #f56c6c; }
.strength-text.medium { color: #e6a23c; }
.strength-text.strong { color: #67c23a; }
</style>
