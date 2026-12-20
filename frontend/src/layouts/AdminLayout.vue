<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const pageTitle = computed(() => route.meta.title || '管理后台')

function goFront() {
  router.push('/hall')
}

function handleLogout() {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.replace('/login')
}
</script>

<template>
  <el-container class="admin-shell">
    <el-aside width="220px" class="admin-aside">
      <router-link to="/admin/dashboard" class="admin-brand">
        <span class="admin-brand-mark">跑</span>
        <span>
          <strong>校园跑腿</strong>
          <small>管理后台</small>
        </span>
      </router-link>

      <el-menu :default-active="route.path" router class="admin-menu">
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据看板</span>
        </el-menu-item>
        <el-menu-item index="/admin/users">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/runner-audit">
          <el-icon><UserFilled /></el-icon>
          <span>跑腿员审核</span>
        </el-menu-item>
        <el-menu-item index="/admin/orders">
          <el-icon><List /></el-icon>
          <span>订单总览</span>
        </el-menu-item>
        <el-menu-item index="/admin/contacts">
          <el-icon><ChatDotRound /></el-icon>
          <span>联系消息</span>
        </el-menu-item>
      </el-menu>

      <div class="admin-aside-footer">
        <el-button text class="back-front" @click="goFront">
          <el-icon><House /></el-icon>
          <span>返回前台</span>
        </el-button>
      </div>
    </el-aside>

    <el-container>
      <el-header class="admin-header" height="60px">
        <div class="admin-title">{{ pageTitle }}</div>
        <div class="admin-user">
          <el-tag type="danger" effect="plain" size="small">管理员</el-tag>
          <el-avatar
            :size="28"
            :src="userStore.userInfo?.avatar || undefined"
            class="admin-avatar"
          >
            <el-icon><UserFilled /></el-icon>
          </el-avatar>
          <span class="admin-name">{{ userStore.displayName }}</span>
          <el-button link type="danger" @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>

      <el-main class="admin-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.admin-shell {
  min-height: 100vh;
  background: #f5f7fb;
}

.admin-aside {
  position: sticky;
  top: 0;
  display: flex;
  flex-direction: column;
  height: 100vh;
  padding: 20px 12px 16px;
  background: #0f172a;
  border-right: 1px solid rgba(255, 255, 255, 0.06);
}

.admin-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0 8px 24px;
  color: #ffffff;
}

.admin-brand-mark {
  display: grid;
  flex-shrink: 0;
  width: 36px;
  height: 36px;
  place-items: center;
  color: #ffffff;
  font-size: 18px;
  font-weight: 700;
  background: linear-gradient(135deg, #2563eb, #0ea5e9);
  border-radius: 10px;
}

.admin-brand strong {
  display: block;
  font-size: 15px;
  line-height: 1.4;
}

.admin-brand small {
  color: #94a3b8;
  font-size: 12px;
}

.admin-menu {
  flex: 1;
  border-right: none;
  --el-menu-bg-color: transparent;
  --el-menu-text-color: #cbd5e1;
  --el-menu-active-color: #ffffff;
  --el-menu-hover-bg-color: rgba(255, 255, 255, 0.08);
}

.admin-menu :deep(.el-menu-item) {
  height: 46px;
  margin-bottom: 6px;
  border-radius: 8px;
}

.admin-menu :deep(.el-menu-item.is-active) {
  color: #ffffff;
  font-weight: 600;
  background: linear-gradient(90deg, #2563eb, #0ea5e9);
}

.admin-aside-footer {
  padding-top: 12px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.back-front {
  width: 100%;
  justify-content: flex-start;
  color: #cbd5e1;
}

.back-front:hover {
  color: #ffffff;
  background: rgba(255, 255, 255, 0.08);
}

.admin-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 0 28px;
  background: #ffffff;
  border-bottom: 1px solid #e5eaf3;
}

.admin-title {
  color: #111827;
  font-size: 18px;
  font-weight: 600;
}

.admin-user {
  display: flex;
  align-items: center;
  gap: 10px;
}

.admin-avatar {
  background: #e0ecff;
  color: #2563eb;
}

.admin-name {
  max-width: 120px;
  overflow: hidden;
  color: #374151;
  font-size: 14px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.admin-main {
  padding: 24px 28px 32px;
}

@media (max-width: 900px) {
  .admin-aside {
    width: 72px !important;
    padding-right: 8px;
    padding-left: 8px;
  }

  .admin-brand {
    justify-content: center;
    margin-right: 0;
    margin-left: 0;
  }

  .admin-brand > span:last-child {
    display: none;
  }

  .admin-menu :deep(.el-menu-item) {
    justify-content: center;
    padding: 0;
  }

  .admin-menu :deep(.el-menu-item span) {
    display: none;
  }

  .back-front span {
    display: none;
  }

  .admin-main {
    padding: 18px 14px 24px;
  }
}
</style>
