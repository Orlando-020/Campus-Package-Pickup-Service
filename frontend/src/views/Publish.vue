<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

import { publishOrder } from '@/api/order'
import { getTaskTypeList } from '@/api/taskType'
import PhotoUpload from '@/components/PhotoUpload.vue'

const router = useRouter()

const formRef = ref()
const loading = ref(false)
const taskTypesLoading = ref(false)
const taskTypes = ref([])

const form = reactive({
  taskTypeId: undefined,
  pickupAddr: '',
  deliveryAddr: '',
  reward: 5,
  expectTime: '',
  remark: '',
  contact: '',
  waybillPhoto: '',
})

function validateReward(rule, value, callback) {
  if (value === null || value === undefined || value === '') {
    callback(new Error('请输入报酬'))
  } else if (Number(value) <= 0) {
    callback(new Error('报酬必须大于 0'))
  } else {
    callback()
  }
}

function validateExpectTime(rule, value, callback) {
  if (!value) {
    callback(new Error('请选择期望完成时间'))
    return
  }
  const time = new Date(String(value).replace(/-/g, '/'))
  if (Number.isNaN(time.getTime()) || time.getTime() <= Date.now()) {
    callback(new Error('期望完成时间必须晚于当前时间'))
  } else {
    callback()
  }
}

const rules = {
  taskTypeId: [{ required: true, message: '请选择任务类型', trigger: 'change' }],
  pickupAddr: [
    { required: true, message: '请输入取件地点', trigger: 'blur' },
    { whitespace: true, message: '取件地点不能只有空白字符', trigger: 'blur' },
    { max: 255, message: '取件地点不能超过 255 个字符', trigger: 'blur' },
  ],
  deliveryAddr: [
    { required: true, message: '请输入送达地点', trigger: 'blur' },
    { whitespace: true, message: '送达地点不能只有空白字符', trigger: 'blur' },
    { max: 255, message: '送达地点不能超过 255 个字符', trigger: 'blur' },
  ],
  reward: [{ validator: validateReward, trigger: 'change' }],
  expectTime: [{ validator: validateExpectTime, trigger: 'change' }],
  contact: [
    { required: true, message: '请输入联系方式', trigger: 'blur' },
    { whitespace: true, message: '联系方式不能只有空白字符', trigger: 'blur' },
    { max: 50, message: '联系方式不能超过 50 个字符', trigger: 'blur' },
  ],
  remark: [{ max: 500, message: '备注不能超过 500 个字符', trigger: 'blur' }],
}

function disablePastDate(date) {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return date.getTime() < today.getTime()
}

async function loadTaskTypes() {
  taskTypesLoading.value = true
  try {
    const res = await getTaskTypeList()
    taskTypes.value = res.data || []
  } catch {
    taskTypes.value = []
  } finally {
    taskTypesLoading.value = false
  }
}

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
    await publishOrder({
      task_type_id: form.taskTypeId,
      pickup_addr: form.pickupAddr.trim(),
      delivery_addr: form.deliveryAddr.trim(),
      reward: Number(form.reward),
      expect_time: form.expectTime,
      remark: form.remark.trim() || undefined,
      contact: form.contact.trim(),
      waybill_photo: form.waybillPhoto || undefined,
    })
    ElMessage.success('发布成功')
    await router.push({ path: '/my', query: { tab: 'published' } })
  } catch {
    // request.js 已统一提示错误
  } finally {
    loading.value = false
  }
}

function handleReset() {
  formRef.value?.resetFields()
}

onMounted(loadTaskTypes)
</script>

<template>
  <div class="page">
    <div class="page-heading">
      <h1>发布任务</h1>
      <p>填写取送信息与报酬，发布后等待跑腿员接单。</p>
    </div>

    <el-card class="form-card" shadow="never">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        @submit.prevent="handleSubmit"
      >
        <el-form-item label="任务类型" prop="taskTypeId">
          <el-select
            v-model="form.taskTypeId"
            placeholder="请选择任务类型"
            :loading="taskTypesLoading"
            style="width: 100%"
          >
            <el-option
              v-for="type in taskTypes"
              :key="type.id"
              :label="type.name"
              :value="type.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="取件地址" prop="pickupAddr">
          <el-input
            v-model="form.pickupAddr"
            placeholder="例如：菜鸟驿站 3 号楼"
            maxlength="255"
            clearable
          />
        </el-form-item>

        <el-form-item label="送达地址" prop="deliveryAddr">
          <el-input
            v-model="form.deliveryAddr"
            placeholder="例如：1 号宿舍楼 502"
            maxlength="255"
            clearable
          />
        </el-form-item>

        <div class="form-row">
          <el-form-item label="报酬（元）" prop="reward">
            <el-input-number
              v-model="form.reward"
              :min="0.01"
              :max="99999999.99"
              :step="1"
              :precision="2"
              controls-position="right"
              class="reward-input"
            />
          </el-form-item>

          <el-form-item label="期望完成时间" prop="expectTime">
            <el-date-picker
              v-model="form.expectTime"
              type="datetime"
              placeholder="请选择期望完成时间"
              format="YYYY-MM-DD HH:mm:ss"
              value-format="YYYY-MM-DD HH:mm:ss"
              :disabled-date="disablePastDate"
              style="width: 100%"
            />
          </el-form-item>
        </div>

        <el-form-item label="联系方式" prop="contact">
          <el-input
            v-model="form.contact"
            placeholder="手机号、微信号或其他可联系到你的方式"
            maxlength="50"
            clearable
          />
        </el-form-item>

        <el-form-item label="备注（选填）" prop="remark">
          <el-input
            v-model="form.remark"
            type="textarea"
            :rows="4"
            placeholder="取件码、物品说明、特殊要求等"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="快递单照片（选填）" prop="waybillPhoto">
          <PhotoUpload
            v-model="form.waybillPhoto"
            tip="支持 JPG、PNG、GIF、WebP，单张不超过 5MB；点击缩略图可查看大图。"
          />
        </el-form-item>

        <div class="form-actions">
          <el-button type="primary" :loading="loading" @click="handleSubmit">
            发布任务
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.page-heading {
  margin-bottom: 18px;
}

.page-heading h1 {
  margin: 0;
  color: #111827;
  font-size: 24px;
}

.page-heading p {
  margin: 8px 0 0;
  color: #6b7280;
  font-size: 14px;
}

.form-card {
  max-width: 780px;
  border-color: #e5eaf3;
  border-radius: 16px;
}

.form-card :deep(.el-card__body) {
  padding: 28px;
}

.form-row {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1.35fr);
  gap: 18px;
}

.reward-input {
  width: 100%;
}

.form-actions {
  display: flex;
  gap: 12px;
  margin-top: 8px;
}

.form-actions .el-button {
  min-width: 110px;
}

@media (max-width: 768px) {
  .form-row {
    grid-template-columns: 1fr;
    gap: 0;
  }

  .form-card :deep(.el-card__body) {
    padding: 20px 16px;
  }
}
</style>
