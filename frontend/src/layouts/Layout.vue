<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import ContactAdminDialog from '@/components/ContactAdminDialog.vue'
import { applyRunner as applyRunnerApi } from '@/api/user'
import { useUserStore } from '@/stores/user'
import { askRunnerPhone } from '@/utils/runnerApply'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const profileVisible = ref(false)
const contactDialogVisible = ref(false)
const applying = ref(false)

const activeMenu = computed(() => {
  if (route.path.startsWith('/order/')) {
    return '/my'
  }
  return route.path
})

const roleText = computed(() => {
  const roleMap = { USER: '普通用户', RUNNER: '跑腿员', ADMIN: '管理员' }
  return roleMap[userStore.role] || '未知角色'
})

const certStatusText = computed(() => {
  const statusMap = { 0: '未认证', 1: '待审核', 2: '已通过', 3: '已驳回' }
  return statusMap[userStore.userInfo?.certStatus] || '未知'
})

const accountStatusText = computed(() => {
  if (userStore.userInfo?.status === 1) return '正常'
  if (userStore.userInfo?.status === 0) return '已禁用'
  return '未知'
})

const canApplyRunner = computed(
  () => userStore.role === 'USER' && [0, 3].includes(userStore.userInfo?.certStatus),
)

onMounted(async () => {
  if (userStore.token && !userStore.userInfo) {
    try {
      await userStore.getUserInfo()
    } catch {
      // request.js 已统一提示错误；401 时会清理登录态并跳转登录页
    }
  }
})

async function handleApplyRunner() {
  if (!canApplyRunner.value || applying.value) {
    return
  }
  const phone = await askRunnerPhone(userStore)
  if (!phone) {
    return
  }
  applying.value = true
  try {
    await applyRunnerApi({ phone })
    await userStore.getUserInfo()
    ElMessage.success('跑腿员申请已提交，请等待管理员审核')
  } catch {
    // request.js 已统一提示错误
  } finally {
    applying.value = false
  }
}

function handleCommand(command) {
  if (command === 'profile') {
    profileVisible.value = true
  } else if (command === 'me') {
    router.push('/me')
  } else if (command === 'contactAdmin') {
    contactDialogVisible.value = true
  } else if (command === 'applyRunner') {
    handleApplyRunner()
  } else if (command === 'logout') {
    userStore.logout()
    ElMessage.success('已退出登录')
    router.replace('/login')
  }
}
</script>

<template>
  <el-container class="layout">
    <el-header class="app-header" height="64px">
      <div class="header-inner">
        <router-link to="/hall" class="brand" aria-label="校园跑腿首页">
          <span class="brand-mark">跑</span>
          <span class="brand-text">校园跑腿</span>
        </router-link>

        <el-menu
          :default-active="activeMenu"
          mode="horizontal"
          router
          :ellipsis="false"
          class="nav-menu"
        >
          <el-menu-item index="/hall">
            <el-icon><House /></el-icon>
            <span>任务大厅</span>
          </el-menu-item>
          <el-menu-item index="/publish">
            <el-icon><Plus /></el-icon>
            <span>发单</span>
          </el-menu-item>
          <el-menu-item index="/my">
            <el-icon><List /></el-icon>
            <span>我的订单</span>
          </el-menu-item>
          <el-menu-item index="/me">
            <el-icon><User /></el-icon>
            <span>我的</span>
          </el-menu-item>
          <el-menu-item v-if="userStore.isAdmin" index="/admin/dashboard">
            <el-icon><DataAnalysis /></el-icon>
            <span>管理后台</span>
          </el-menu-item>
        </el-menu>

        <div class="header-right">
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-trigger" tabindex="0">
              <el-avatar
                :size="32"
                :src="userStore.userInfo?.avatar || undefined"
                class="user-avatar"
              >
                <el-icon><UserFilled /></el-icon>
              </el-avatar>
              <span class="user-name">{{ userStore.displayName }}</span>
              <el-icon class="user-arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  个人信息
                </el-dropdown-item>
                <el-dropdown-item
                  command="applyRunner"
                  :disabled="!canApplyRunner || applying"
                >
                  <el-icon><Promotion /></el-icon>
                  申请跑腿员
                </el-dropdown-item>
                <el-dropdown-item command="me">
                  <el-icon><User /></el-icon>
                  我的
                </el-dropdown-item>
                <el-dropdown-item v-if="!userStore.isAdmin" command="contactAdmin">
                  <el-icon><ChatDotRound /></el-icon>
                  联系管理员
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>
                  退出
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </el-header>

    <el-main class="app-main">
      <router-view />
    </el-main>

    <el-dialog v-model="profileVisible" title="个人信息" width="480px" align-center>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="用户名">
          {{ userStore.userInfo?.username || '—' }}
        </el-descriptions-item>
        <el-descriptions-item label="昵称">
          {{ userStore.userInfo?.nickname || '—' }}
        </el-descriptions-item>
        <el-descriptions-item label="手机号">
          {{ userStore.userInfo?.phone || '—' }}
        </el-descriptions-item>
        <el-descriptions-item label="角色">
          {{ roleText }}
        </el-descriptions-item>
        <el-descriptions-item label="跑腿员认证">
          {{ certStatusText }}
        </el-descriptions-item>
        <el-descriptions-item label="信誉分">
          {{ userStore.userInfo?.creditScore ?? '—' }}
        </el-descriptions-item>
        <el-descriptions-item label="账号状态">
          {{ accountStatusText }}
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button type="primary" @click="profileVisible = false">关闭</el-button>
      </template>
    </el-dialog>
    <ContactAdminDialog v-model="contactDialogVisible" />
  </el-container>
</template>

<style scoped>
.layout {
  min-height: 100vh;
}

.app-header {
  position: sticky;
  top: 0;
  z-index: 20;
  padding: 0 24px;
  background: rgba(255, 255, 255, 0.94);
  border-bottom: 1px solid #e5eaf3;
  backdrop-filter: blur(12px);
}

.header-inner {
  display: flex;
  align-items: center;
  gap: 24px;
  width: 100%;
  max-width: 1200px;
  height: 64px;
  margin: 0 auto;
}

.brand {
  display: inline-flex;
  align-items: center;
  flex-shrink: 0;
  gap: 10px;
  color: #1e3a8a;
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 0.02em;
}

.brand-mark {
  display: grid;
  width: 34px;
  height: 34px;
  place-items: center;
  color: #ffffff;
  font-size: 17px;
  font-weight: 700;
  background: linear-gradient(135deg, #2563eb, #0ea5e9);
  border-radius: 10px;
  box-shadow: 0 6px 16px rgba(37, 99, 235, 0.25);
}

.nav-menu {
  flex: 1;
  min-width: 0;
  height: 64px;
  background: transparent;
  border-bottom: none;
  --el-menu-bg-color: transparent;
  --el-menu-hover-bg-color: transparent;
  --el-menu-active-color: #2563eb;
}

.nav-menu :deep(.el-menu-item) {
  height: 64px;
  color: #4b5563;
  font-size: 15px;
  border-bottom: none;
}

.nav-menu :deep(.el-menu-item:hover) {
  color: #2563eb;
}

.nav-menu :deep(.el-menu-item.is-active) {
  color: #2563eb;
  font-weight: 600;
  border-bottom: 2px solid #2563eb;
}

.nav-menu :deep(.el-menu-item .el-icon) {
  margin-right: 4px;
}

.header-right {
  flex-shrink: 0;
}

.user-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  outline: none;
  cursor: pointer;
}

.user-avatar {
  background: #e0ecff;
  color: #2563eb;
}

.user-name {
  max-width: 100px;
  overflow: hidden;
  color: #374151;
  font-size: 14px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-arrow {
  color: #9ca3af;
  font-size: 12px;
}

.app-main {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
}

@media (max-width: 768px) {
  .app-header {
    padding: 0 12px;
  }

  .header-inner {
    gap: 8px;
  }

  .brand-text,
  .user-name {
    display: none;
  }

  .app-main {
    padding: 16px 12px;
  }
}
</style>
