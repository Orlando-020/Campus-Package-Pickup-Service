<script setup>
import { computed, nextTick, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import { submitReview } from '@/api/review'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false,
  },
  orderId: {
    type: [Number, String],
    required: true,
  },
})

const emit = defineEmits(['update:modelValue', 'submitted'])

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value),
})

const formRef = ref()
const loading = ref(false)
const form = reactive({
  score: 0,
  content: '',
  anonymous: false,
})

function validateScore(rule, value, callback) {
  if (!value || value < 1) {
    callback(new Error('请选择评分'))
  } else {
    callback()
  }
}

const rules = {
  score: [{ validator: validateScore, trigger: 'change' }],
  content: [{ max: 500, message: '评价内容不能超过 500 个字符', trigger: 'blur' }],
}

watch(
  () => props.modelValue,
  (opened) => {
    if (opened) {
      form.score = 0
      form.content = ''
      form.anonymous = false
      nextTick(() => formRef.value?.clearValidate())
    }
  },
)

async function handleSubmit() {
  if (loading.value) {
    return
  }
  loading.value = true
  try {
    const valid = await formRef.value.validate().catch(() => false)
    if (!valid) {
      return
    }
    const res = await submitReview({
      order_id: props.orderId,
      score: form.score,
      content: form.content.trim() || undefined,
      anonymous: form.anonymous,
    })
    ElMessage.success('评价提交成功')
    emit('submitted', res.data)
    visible.value = false
  } catch {
    // request.js 已统一提示错误
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <el-dialog
    v-model="visible"
    title="评价跑腿员"
    width="460px"
    align-center
    :close-on-click-modal="false"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
      <el-form-item label="评分" prop="score">
        <el-rate
          v-model="form.score"
          :max="5"
          show-score
          score-template="{value} 星"
        />
      </el-form-item>
      <el-form-item label="文字评价（选填）" prop="content">
        <el-input
          v-model="form.content"
          type="textarea"
          :rows="4"
          maxlength="500"
          show-word-limit
          placeholder="说说这次配送服务的体验吧"
        />
      </el-form-item>
      <el-form-item label="匿名评价">
        <el-checkbox v-model="form.anonymous">匿名发布评价</el-checkbox>
        <div class="anonymous-tip">勾选后评价人显示为“匿名用户”，不展示你的昵称与用户 ID。</div>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="loading" @click="handleSubmit">
        提交评价
      </el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.anonymous-tip {
  width: 100%;
  margin-top: 4px;
  color: #6b7280;
  font-size: 12px;
  line-height: 1.6;
}
</style>
