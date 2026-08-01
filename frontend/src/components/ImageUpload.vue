<template>
  <el-upload
    class="image-uploader"
    :action="uploadUrl"
    :headers="uploadHeaders"
    :show-file-list="false"
    :before-upload="beforeUpload"
    :on-success="handleSuccess"
    :on-error="handleError"
    accept="image/jpeg,image/png,image/gif,image/webp"
  >
    <img v-if="modelValue" :src="getImageUrl(modelValue)" class="uploaded-image" />
    <div v-else class="upload-trigger">
      <el-icon :size="28"><Plus /></el-icon>
      <span>上传图片</span>
    </div>
  </el-upload>
</template>

<script setup>
import { computed } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { getImageUrl } from '@/utils'

const props = defineProps({
  modelValue: String,
})

const emit = defineEmits(['update:modelValue'])

const userStore = useUserStore()

const uploadUrl = '/api/upload/image'

const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`,
}))

function beforeUpload(file) {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

function handleSuccess(response) {
  if (response.code === 200) {
    emit('update:modelValue', response.data)
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

function handleError() {
  ElMessage.error('图片上传失败')
}
</script>

<style scoped>
.image-uploader {
  display: inline-block;
}

.upload-trigger {
  width: 180px;
  height: 180px;
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  cursor: pointer;
  color: #999;
  transition: border-color 0.3s;
}

.upload-trigger:hover {
  border-color: var(--gl-primary);
  color: var(--gl-primary);
}

.uploaded-image {
  width: 180px;
  height: 180px;
  object-fit: cover;
  border-radius: 8px;
}
</style>
