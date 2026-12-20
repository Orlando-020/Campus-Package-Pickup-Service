<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import { changePassword, deleteAccount } from '@/api/user'
import SliderCaptcha from '@/components/SliderCaptcha.vue'
import { useUserStore } from '@/stores/user'
import { getAccountStatusMeta, getCertStatusMeta, getRoleLabel } from '@/utils/dict'
import { evaluatePasswordSecurity } from '@/utils/password'

const router = useRouter()
const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo || {})
const canSelfDelete = computed(() => ['USER', 'RUNNER'].includes(userStore.role))

const passwordDialogVisible = ref(false)
const passwordFormRef = ref()
const passwordSubmitting = ref(false)
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

function validateConfirmPassword(rule, value, callback) {
  if (!value) {
    callback(new Error('请再次输入新密码'))
  } else if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的新密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '新密码长度至少为 6 位', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: ['blur', 'change'] },
  ],
}

const newPasswordSecurity = computed(() => evaluatePasswordSecurity(passwordForm.newPassword))

function openPasswordDialog() {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordDialogVisible.value = true
  nextTick(() => passwordFormRef.value?.clearValidate())
}

function validateConfirmPasswordField() {
  if (passwordForm.confirmPassword) {
    passwordFormRef.value?.validateField('confirmPassword').catch(() => {})
  }
}

async function submitPasswordChange() {
  if (passwordSubmitting.value) return
  const valid = await passwordFormRef.value?.validate().catch(() => false)
  if (!valid) return
  passwordSubmitting.value = true
  try {
    const res = await changePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword,
    })
    if (res.data?.weak) {
      ElMessage.warning('密码已修改，但安全性较低，建议继续更换为更强的密码')
    } else {
      ElMessage.success('密码修改成功')
    }
    passwordDialogVisible.value = false
  } catch {
    // request.js 已统一提示错误
  } finally {
    passwordSubmitting.value = false
  }
}

const deleteDialogVisible = ref(false)
const deleteFormRef = ref()
const deleteCaptchaRef = ref(null)
const deleteSubmitting = ref(false)
const deleteForm = reactive({ password: '' })
const deleteCaptchaAnswer = ref({ captchaId: '', captchaX: 0 })
const deleteRules = {
  password: [{ required: true, message: '请输入登录密码', trigger: 'blur' }],
}

function openDeleteDialog() {
  if (!canSelfDelete.value) return
  deleteForm.password = ''
  deleteCaptchaAnswer.value = { captchaId: '', captchaX: 0 }
  deleteDialogVisible.value = true
  nextTick(() => deleteFormRef.value?.clearValidate())
}

async function submitDeleteAccount() {
  if (deleteSubmitting.value) return
  const valid = await deleteFormRef.value?.validate().catch(() => false)
  if (!valid) return
  if (!deleteCaptchaAnswer.value.captchaId) {
    ElMessage.warning('验证码正在加载，请稍后重试')
    return
  }
  if (!deleteCaptchaAnswer.value.captchaX) {
    ElMessage.warning('请先拖动滑块完成图像验证')
    return
  }
  deleteSubmitting.value = true
  let submitted = false
  try {
    submitted = true
    await deleteAccount({
      password: deleteForm.password,
      captchaId: deleteCaptchaAnswer.value.captchaId,
      captchaX: deleteCaptchaAnswer.value.captchaX,
    })
    deleteDialogVisible.value = false
    ElMessage.success('账户已注销')
    userStore.logout()
    await router.replace('/login')
  } catch {
    // request.js 已统一提示错误；验证码已消费，需要刷新
    if (submitted) deleteCaptchaRef.value?.refresh()
  } finally {
    deleteSubmitting.value = false
  }
}

onMounted(async () => {
  try {
    await userStore.getUserInfo()
  } catch {
    // 401 时 request.js 会清理本地登录态并跳转登录页
  }
})
</script>

<template>
  <div class="page">
    <div class="page-heading">
      <h1>我的</h1>
      <p>查看账号信息，管理登录密码与账户注销。</p>
    </div>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="13">
        <el-card class="profile-card" shadow="never">
          <template #header>
            <h2>账号信息</h2>
          </template>
          <div class="profile-head">
            <el-avatar :size="64" :src="userInfo.avatar || undefined" class="profile-avatar">
              <el-icon><UserFilled /></el-icon>
            </el-avatar>
            <div>
              <h3>{{ userInfo.nickname || userInfo.username || '—' }}</h3>
              <p>@{{ userInfo.username || '—' }}</p>
            </div>
          </div>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="用户名">
              {{ userInfo.username || '—' }}
            </el-descriptions-item>
            <el-descriptions-item label="昵称">
              {{ userInfo.nickname || '—' }}
            </el-descriptions-item>
            <el-descriptions-item label="手机号">
              {{ userInfo.phone || '—' }}
            </el-descriptions-item>
            <el-descriptions-item label="角色">
              {{ getRoleLabel(userInfo.role) }}
            </el-descriptions-item>
            <el-descriptions-item label="跑腿员认证">
              {{ getCertStatusMeta(userInfo.certStatus).label }}
            </el-descriptions-item>
            <el-descriptions-item label="信誉分">
              {{ userInfo.creditScore ?? '—' }}
            </el-descriptions-item>
            <el-descriptions-item label="账号状态">
              {{ getAccountStatusMeta(userInfo.status).label }}
            </el-descriptions-item>
          </el-descriptions>
          <div class="card-actions">
            <el-button type="primary" plain @click="router.push('/my')">查看我的订单</el-button>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="11">
        <el-card class="security-card" shadow="never">
          <template #header>
            <h2>账户安全</h2>
          </template>
          <div class="security-item">
            <div>
              <h3>登录密码</h3>
              <p>建议使用大小写字母、数字和特殊字符组合，长度至少 8 位。</p>
            </div>
            <el-button type="primary" plain @click="openPasswordDialog">修改密码</el-button>
          </div>
          <el-divider />
          <div class="security-item">
            <div>
              <h3>注销账户</h3>
              <p>注销后个人资料将匿名化并清除，旧登录凭证立即失效，原用户名可重新注册；历史订单与评价以“已注销用户”保留。</p>
            </div>
            <el-button type="danger" plain :disabled="!canSelfDelete" @click="openDeleteDialog">
              注销账户
            </el-button>
          </div>
          <p v-if="!canSelfDelete" class="admin-note">管理员账号不支持自助注销。</p>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog
      v-model="passwordDialogVisible"
      title="修改密码"
      width="460px"
      align-center
      :close-on-click-modal="false"
    >
      <el-form
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="passwordRules"
        label-position="top"
        @submit.prevent="submitPasswordChange"
      >
        <el-form-item label="原密码" prop="oldPassword">
          <el-input
            v-model="passwordForm.oldPassword"
            type="password"
            show-password
            autocomplete="current-password"
            placeholder="请输入当前登录密码"
          />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            show-password
            autocomplete="new-password"
            placeholder="请输入新密码（至少 6 位）"
            @input="validateConfirmPasswordField"
          />
          <div v-if="passwordForm.newPassword" class="password-hint" :class="{ 'is-weak': newPasswordSecurity.weak }">
            <template v-if="newPasswordSecurity.weak">
              新密码安全性较低，建议使用大小写字母、数字和特殊字符，且长度至少 8 位。
            </template>
            <template v-else>新密码强度较高，符合安全建议。</template>
          </div>
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input
            v-model="passwordForm.confirmPassword"
            type="password"
            show-password
            autocomplete="new-password"
            placeholder="请再次输入新密码"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button :disabled="passwordSubmitting" @click="passwordDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="passwordSubmitting" @click="submitPasswordChange">
          确认修改
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="deleteDialogVisible"
      title="注销账户"
      width="520px"
      align-center
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-alert
        type="warning"
        :closable="false"
        show-icon
        title="注销后个人资料将匿名化并清除，原用户名可重新注册，历史订单与评价以“已注销用户”保留；存在进行中的订单时无法注销。"
      />
      <el-form
        ref="deleteFormRef"
        :model="deleteForm"
        :rules="deleteRules"
        label-position="top"
        class="delete-form"
        @submit.prevent="submitDeleteAccount"
      >
        <el-form-item label="确认登录密码" prop="password">
          <el-input
            v-model="deleteForm.password"
            type="password"
            show-password
            autocomplete="current-password"
            placeholder="请输入当前登录密码以确认身份"
          />
        </el-form-item>
        <el-form-item label="图像滑动验证">
          <SliderCaptcha
            ref="deleteCaptchaRef"
            v-model="deleteCaptchaAnswer"
            :disabled="deleteSubmitting"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button :disabled="deleteSubmitting" @click="deleteDialogVisible = false">取消</el-button>
        <el-button type="danger" :loading="deleteSubmitting" @click="submitDeleteAccount">
          确认注销
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page {
  max-width: 1120px;
  margin: 0 auto;
  padding: 24px 20px 48px;
}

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

.profile-card,
.security-card {
  border: 1px solid #e5eaf3;
  border-radius: 14px;
  margin-bottom: 16px;
}

.profile-card h2,
.security-card h2 {
  margin: 0;
  color: #111827;
  font-size: 16px;
}

.profile-head {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 16px;
}

.profile-avatar {
  flex-shrink: 0;
  background: #eef2ff;
  color: #4f46e5;
}

.profile-head h3 {
  margin: 0 0 4px;
  color: #111827;
  font-size: 18px;
}

.profile-head p {
  margin: 0;
  color: #6b7280;
  font-size: 13px;
}

.card-actions {
  margin-top: 16px;
}

.security-item {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.security-item h3 {
  margin: 0 0 6px;
  color: #111827;
  font-size: 15px;
}

.security-item p {
  margin: 0;
  color: #6b7280;
  font-size: 13px;
  line-height: 1.7;
}

.security-item .el-button {
  flex-shrink: 0;
}

.admin-note {
  margin: 12px 0 0;
  color: #9ca3af;
  font-size: 12px;
}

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

.delete-form {
  margin-top: 16px;
}

@media (max-width: 768px) {
  .security-item {
    flex-direction: column;
  }
}
</style>
