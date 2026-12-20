<script setup>
import { computed, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import { createContactMessage, getMyContactMessages } from '@/api/contact'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  orderId: { type: Number, default: null },
  orderNo: { type: String, default: '' },
})
const emit = defineEmits(['update:modelValue'])

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value),
})
const content = ref('')
const messages = ref([])
const loading = ref(false)
const submitting = ref(false)

async function loadMessages() {
  loading.value = true
  try {
    const params = props.orderId != null ? { orderId: props.orderId } : {}
    const res = await getMyContactMessages(params)
    messages.value = res.data || []
  } catch {
    messages.value = []
  } finally {
    loading.value = false
  }
}

watch(
  () => props.modelValue,
  (open) => {
    if (open) {
      content.value = ''
      loadMessages()
    }
  },
)

async function submitMessage() {
  if (submitting.value) {
    return
  }
  const text = content.value.trim()
  if (!text) {
    ElMessage.warning('请填写留言内容')
    return
  }
  if (text.length > 500) {
    ElMessage.warning('留言内容不能超过 500 个字符')
    return
  }
  submitting.value = true
  try {
    const data = { content: text }
    if (props.orderId != null) {
      data.orderId = props.orderId
    }
    await createContactMessage(data)
    ElMessage.success('留言已提交，请等待管理员回复')
    content.value = ''
    await loadMessages()
  } catch {
    // request.js 已统一提示错误
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <el-dialog
    v-model="visible"
    :title="orderNo ? `联系管理员 · 订单 ${orderNo}` : '联系管理员'"
    width="620px"
    align-center
    :close-on-click-modal="false"
  >
    <el-alert
      type="info"
      :closable="false"
      show-icon
      title="发布方和接单方都可以联系管理员；留言后管理员会在后台查看并回复。"
    />

    <div class="history-section">
      <h3>我的留言记录</h3>
      <el-skeleton v-if="loading" :rows="2" animated />
      <el-empty v-else-if="!messages.length" description="暂无留言记录" :image-size="56" />
      <div v-else class="message-list">
        <div v-for="item in messages" :key="item.id" class="message-item">
          <div class="message-meta">
            <span>{{ item.createTime }}</span>
            <el-tag :type="item.status === 'REPLIED' ? 'success' : 'warning'" size="small">
              {{ item.status === 'REPLIED' ? '已回复' : '待回复' }}
            </el-tag>
          </div>
          <p class="message-content">{{ item.content }}</p>
          <div v-if="item.reply" class="admin-reply">
            <span class="reply-label">管理员回复：</span>{{ item.reply }}
            <div class="reply-meta">
              {{ item.repliedByName || '管理员' }} · {{ item.repliedAt }}
            </div>
          </div>
        </div>
      </div>
    </div>

    <h3 class="form-title">填写留言</h3>
    <el-input
      v-model="content"
      type="textarea"
      :rows="3"
      maxlength="500"
      show-word-limit
      placeholder="请描述您遇到的问题，方便管理员核实处理"
    />

    <template #footer>
      <el-button :disabled="submitting" @click="visible = false">关闭</el-button>
      <el-button type="primary" :loading="submitting" @click="submitMessage">提交留言</el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.history-section {
  margin-top: 18px;
}

h3 {
  margin: 0 0 10px;
  color: #1f2937;
  font-size: 15px;
}

.message-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  max-height: 280px;
  overflow-y: auto;
}

.message-item {
  padding: 12px;
  background: #f8fafc;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
}

.message-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  color: #9ca3af;
  font-size: 12px;
}

.message-content {
  margin: 8px 0 0;
  color: #374151;
  font-size: 14px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
}

.admin-reply {
  margin-top: 10px;
  padding: 9px 10px;
  color: #1e40af;
  font-size: 13px;
  line-height: 1.6;
  background: #eff6ff;
  border-radius: 8px;
  white-space: pre-wrap;
  word-break: break-word;
}

.reply-label {
  font-weight: 600;
}

.reply-meta {
  margin-top: 4px;
  color: #6b7280;
  font-size: 12px;
}

.form-title {
  margin-top: 18px;
}
</style>
