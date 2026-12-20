<script setup>
import { computed, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'

import { register } from '@/api/user'
import SliderCaptcha from '@/components/SliderCaptcha.vue'
import { evaluatePasswordSecurity } from '@/utils/password'

const router = useRouter()

const formRef = ref()
const captchaRef = ref(null)
const loading = ref(false)
const captchaAnswer = ref({ captchaId: '', captchaX: 0 })
const form = reactive({
  username: '',
  nickname: '',
  phone: '',
  password: '',
  confirmPassword: '',
})

function validateConfirmPassword(rule, value, callback) {
  if (!value) {
    callback(new Error('请再次输入密码'))
  } else if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { whitespace: true, message: '用户名不能只有空白字符', trigger: 'blur' },
    { max: 50, message: '用户名长度不能超过 50 个字符', trigger: 'blur' },
  ],
  nickname: [{ max: 50, message: '昵称长度不能超过 50 个字符', trigger: 'blur' }],
  phone: [{ max: 20, message: '手机号长度不能超过 20 个字符', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少为 6 位', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: ['blur', 'change'] },
  ],
}

function handlePasswordInput() {
  if (form.confirmPassword && formRef.value) {
    formRef.value.validateField('confirmPassword').catch(() => {})
  }
}

const passwordSecurity = computed(() => evaluatePasswordSecurity(form.password))

async function handleRegister() {
  if (loading.value) {
    return
  }
  if (!captchaAnswer.value.captchaId) {
    ElMessage.warning('验证码正在加载，请稍后重试')
    return
  }
  if (!captchaAnswer.value.captchaX) {
    ElMessage.warning('请先拖动滑块完成图像验证')
    return
  }

  loading.value = true
  let submitted = false
  try {
    const valid = await formRef.value.validate().catch(() => false)
    if (!valid) {
      return
    }
    submitted = true
    const res = await register({
      username: form.username.trim(),
      password: form.password,
      nickname: form.nickname.trim() || undefined,
      phone: form.phone.trim() || undefined,
      captchaId: captchaAnswer.value.captchaId,
      captchaX: captchaAnswer.value.captchaX,
    })
    const security = res.data?.passwordSecurity
    if (security?.weak) {
      await ElMessageBox.alert(`${security.message} 登录后可在“我的”中修改密码。`, '密码安全性提醒', {
        confirmButtonText: '去登录',
        type: 'warning',
      }).catch(() => {})
    }
    ElMessage.success('注册成功，请登录')
    await router.push({
      path: '/login',
      query: { username: form.username.trim() },
    })
  } catch {
    // request.js 已统一展示错误提示
    if (submitted) {
      // 验证码在服务端已被消费（无论成功或失败），失败后必须换一张
      captchaRef.value?.refresh()
    }
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="auth-page">
    <div class="auth-card auth-card--wide">
      <div class="auth-brand">
        <span class="auth-brand-mark">跑</span>
        <span class="auth-brand-name">校园跑腿</span>
      </div>

      <h1 class="auth-title">创建账号</h1>
      <p class="auth-subtitle">注册普通用户账号后，可发布任务或在个人菜单中申请成为跑腿员。</p>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        size="large"
        @submit.prevent="handleRegister"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入用户名"
            autocomplete="username"
            clearable
            @keyup.enter="handleRegister"
          >
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item label="昵称（选填）" prop="nickname">
          <el-input
            v-model="form.nickname"
            placeholder="不填则默认使用用户名"
            autocomplete="nickname"
            clearable
          />
        </el-form-item>

        <el-form-item label="手机号（选填）" prop="phone">
          <el-input
            v-model="form.phone"
            placeholder="用于订单联系"
            autocomplete="tel"
            clearable
          />
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码（至少 6 位）"
            show-password
            autocomplete="new-password"
            @input="handlePasswordInput"
            @keyup.enter="handleRegister"
          >
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
          <div v-if="form.password" class="password-hint" :class="{ 'is-weak': passwordSecurity.weak }">
            <template v-if="passwordSecurity.weak">
              密码安全性较低，建议修改为包含大小写字母、数字和特殊字符，且长度至少 8 位。
            </template>
            <template v-else>密码强度较高，符合安全建议。</template>
          </div>
        </el-form-item>

        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="form.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            show-password
            autocomplete="new-password"
            @keyup.enter="handleRegister"
          >
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item label="图像滑动验证">
          <SliderCaptcha ref="captchaRef" v-model="captchaAnswer" :disabled="loading" />
        </el-form-item>

        <el-button
          type="primary"
          size="large"
          class="auth-submit"
          :loading="loading"
          @click="handleRegister"
        >
          注册
        </el-button>
      </el-form>

      <div class="auth-footer">
        已有账号？
        <router-link to="/login">返回登录</router-link>
      </div>
    </div>
  </div>
</template>

<style scoped>
.password-hint {
  width: 100%;
  margin-top: 6px;
  color: #6b7280;
  font-size: 12px;
  line-height: 1.6;
}

.password-hint.is-weak {
  color: #b45309;
}
</style>
