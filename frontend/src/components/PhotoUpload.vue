<script setup>
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import { uploadImage } from '@/api/upload'

const props = defineProps({
  modelValue: {
    type: String,
    default: '',
  },
  tip: {
    type: String,
    default: '支持 JPG、PNG、GIF、WebP，单张不超过 5MB；点击图片可预览。',
  },
  maxSizeMb: {
    type: Number,
    default: 5,
  },
})

const emit = defineEmits(['update:modelValue'])

const ACCEPT_TYPES = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']

const fileList = ref([])
const previewVisible = ref(false)
const previewUrl = ref('')

function initialFileList(url) {
  return url ? [{ name: '已上传图片', url, status: 'success' }] : []
}

// 外部通过 modelValue 回填（例如打开详情）或清空（例如重置表单）时同步内部预览列表
watch(
  () => props.modelValue,
  (url) => {
    if (!url) {
      fileList.value = []
      return
    }
    if (!fileList.value.some((item) => item.url === url)) {
      fileList.value = initialFileList(url)
    }
  },
  { immediate: true },
)

function beforeUpload(rawFile) {
  if (!ACCEPT_TYPES.includes(rawFile.type)) {
    ElMessage.error('仅支持 JPG、PNG、GIF、WebP 格式的图片')
    return false
  }
  if (rawFile.size > props.maxSizeMb * 1024 * 1024) {
    ElMessage.error(`图片大小不能超过 ${props.maxSizeMb}MB`)
    return false
  }
  return true
}

// 返回 Promise 后由 el-upload 统一调用 options.onSuccess / options.onError；
// 不要在函数内部重复调用，否则成功回调会触发两次。
function handleUpload(options) {
  return uploadImage(options.file)
}

function handleSuccess(response, uploadFile) {
  const url = response?.data?.url
  if (!url) {
    ElMessage.error('上传响应缺少图片地址')
    fileList.value = []
    emit('update:modelValue', '')
    return
  }
  uploadFile.url = url
  emit('update:modelValue', url)
}

function handleError() {
  fileList.value = []
  emit('update:modelValue', '')
}

function handleRemove() {
  emit('update:modelValue', '')
}

function handlePreview(file) {
  if (!file?.url) {
    ElMessage.warning('暂无可预览的图片')
    return
  }
  previewUrl.value = file.url
  previewVisible.value = true
}

function handleExceed() {
  ElMessage.warning('每个位置只能上传一张图片，请先删除已有图片')
}
</script>

<template>
  <div class="photo-upload" :class="{ 'is-full': fileList.length >= 1 }">
    <el-upload
      v-model:file-list="fileList"
      list-type="picture-card"
      :limit="1"
      :accept="ACCEPT_TYPES.join(',')"
      :before-upload="beforeUpload"
      :http-request="handleUpload"
      :on-success="handleSuccess"
      :on-error="handleError"
      :on-remove="handleRemove"
      :on-preview="handlePreview"
      :on-exceed="handleExceed"
    >
      <el-icon><Plus /></el-icon>
    </el-upload>
    <p class="upload-tip">{{ tip }}</p>

    <el-dialog v-model="previewVisible" title="图片预览" width="640px" append-to-body>
      <img :src="previewUrl" alt="图片预览" class="preview-image" />
    </el-dialog>
  </div>
</template>

<style scoped>
.photo-upload {
  width: 100%;
}

.photo-upload :deep(.el-upload-list--picture-card) {
  margin: 0;
}

.photo-upload :deep(.el-upload--picture-card),
.photo-upload :deep(.el-upload-list--picture-card .el-upload-list__item) {
  width: 112px;
  height: 112px;
}

.photo-upload.is-full :deep(.el-upload--picture-card) {
  display: none;
}

.upload-tip {
  margin: 8px 0 0;
  color: #9ca3af;
  font-size: 12px;
  line-height: 1.6;
}

.preview-image {
  display: block;
  max-width: 100%;
  max-height: 70vh;
  margin: 0 auto;
  border-radius: 8px;
}
</style>
