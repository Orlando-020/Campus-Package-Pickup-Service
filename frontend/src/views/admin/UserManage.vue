<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import { getAdminUsers, updateUserRole, updateUserStatus } from '@/api/admin'
import { useUserStore } from '@/stores/user'
import {
  ROLE_OPTIONS,
  getAccountStatusMeta,
  getCertStatusMeta,
  getRoleLabel,
  getRoleTagType,
} from '@/utils/dict'

const userStore = useUserStore()
const currentUserId = computed(() => userStore.userInfo?.id)

const filters = reactive({
  username: '',
  role: '',
})

const users = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const statusSubmittingId = ref(null)

const roleDialogVisible = ref(false)
const roleSubmitting = ref(false)
const roleForm = reactive({
  id: null,
  username: '',
  role: '',
})

async function loadUsers() {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
    }
    if (filters.username.trim()) {
      params.username = filters.username.trim()
    }
    if (filters.role) {
      params.role = filters.role
    }
    const res = await getAdminUsers(params)
    const page = res.data || {}
    users.value = page.list || []
    total.value = page.total || 0
  } catch {
    users.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadUsers()
}

function handleReset() {
  filters.username = ''
  filters.role = ''
  pageNum.value = 1
  loadUsers()
}

function handlePageChange(page) {
  pageNum.value = page
  loadUsers()
}

function handleSizeChange(size) {
  pageSize.value = size
  pageNum.value = 1
  loadUsers()
}

async function handleToggleStatus(row) {
  if (row.id === currentUserId.value) {
    return
  }
  const nextStatus = row.status === 1 ? 0 : 1
  const actionText = nextStatus === 0 ? '禁用' : '启用'

  try {
    await ElMessageBox.confirm(
      `确定要${actionText}用户「${row.username}」吗？`,
      `${actionText}用户`,
      {
        confirmButtonText: `确认${actionText}`,
        cancelButtonText: '取消',
        type: 'warning',
      },
    )
  } catch {
    return
  }

  statusSubmittingId.value = row.id
  try {
    await updateUserStatus(row.id, { status: nextStatus })
    ElMessage.success(`已${actionText}用户`)
    await loadUsers()
  } catch {
    // request.js 已统一提示错误
  } finally {
    statusSubmittingId.value = null
  }
}

function openRoleDialog(row) {
  if (row.id === currentUserId.value) {
    return
  }
  roleForm.id = row.id
  roleForm.username = row.username
  roleForm.role = row.role
  roleDialogVisible.value = true
}

async function handleRoleSubmit() {
  if (!roleForm.id || !roleForm.role || roleSubmitting.value) {
    return
  }
  roleSubmitting.value = true
  try {
    await updateUserRole(roleForm.id, { role: roleForm.role })
    ElMessage.success('用户角色已更新')
    roleDialogVisible.value = false
    await loadUsers()
  } catch {
    // request.js 已统一提示错误
  } finally {
    roleSubmitting.value = false
  }
}

onMounted(loadUsers)
</script>

<template>
  <div class="admin-page">
    <el-card class="filter-card" shadow="never">
      <el-form :inline="true" :model="filters" class="filter-form" @submit.prevent="handleSearch">
        <el-form-item label="用户名">
          <el-input
            v-model="filters.username"
            placeholder="按用户名关键字搜索"
            clearable
            style="width: 220px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="filters.role" placeholder="全部角色" clearable style="width: 150px">
            <el-option
              v-for="option in ROLE_OPTIONS"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card" shadow="never">
      <el-skeleton v-if="loading" :rows="6" animated />

      <template v-else>
        <el-table :data="users" stripe row-key="id" empty-text="暂无用户数据">
          <el-table-column prop="id" label="ID" width="72" />
          <el-table-column prop="username" label="用户名" min-width="140" show-overflow-tooltip />
          <el-table-column prop="nickname" label="昵称" min-width="110" show-overflow-tooltip />
          <el-table-column prop="phone" label="手机号" min-width="130" show-overflow-tooltip />
          <el-table-column label="角色" width="100">
            <template #default="{ row }">
              <el-tag :type="getRoleTagType(row.role)" effect="plain">
                {{ getRoleLabel(row.role) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="认证状态" width="104">
            <template #default="{ row }">
              <el-tag :type="getCertStatusMeta(row.certStatus).type" effect="plain">
                {{ getCertStatusMeta(row.certStatus).label }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="creditScore" label="信誉分" width="86" />
          <el-table-column label="账号状态" width="96">
            <template #default="{ row }">
              <el-tag :type="getAccountStatusMeta(row.status).type">
                {{ getAccountStatusMeta(row.status).label }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="注册时间" min-width="165" />
          <el-table-column label="操作" width="170" fixed="right">
            <template #default="{ row }">
              <el-button
                link
                type="primary"
                :disabled="row.id === currentUserId"
                :title="row.id === currentUserId ? '不能修改当前登录管理员自己的角色' : ''"
                @click="openRoleDialog(row)"
              >
                改角色
              </el-button>
              <el-button
                link
                :type="row.status === 1 ? 'danger' : 'success'"
                :loading="statusSubmittingId === row.id"
                :disabled="
                  row.id === currentUserId ||
                  (statusSubmittingId !== null && statusSubmittingId !== row.id)
                "
                :title="row.id === currentUserId ? '不能禁用当前登录管理员' : ''"
                @click="handleToggleStatus(row)"
              >
                {{ row.status === 1 ? '禁用' : '启用' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <div v-if="total > 0" class="pagination">
          <el-pagination
            v-model:current-page="pageNum"
            v-model:page-size="pageSize"
            :total="total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            background
            @current-change="handlePageChange"
            @size-change="handleSizeChange"
          />
        </div>
      </template>
    </el-card>

    <el-dialog v-model="roleDialogVisible" title="调整用户角色" width="440px" align-center>
      <el-form label-position="top">
        <el-form-item label="用户">
          <el-input :model-value="roleForm.username" disabled />
        </el-form-item>
        <el-form-item label="目标角色">
          <el-select v-model="roleForm.role" style="width: 100%">
            <el-option
              v-for="option in ROLE_OPTIONS"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <el-alert
        type="info"
        :closable="false"
        show-icon
        title="调整角色会同步认证状态：设为跑腿员时自动通过认证；设为普通用户或管理员时认证状态清空。"
      />
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="roleSubmitting" @click="handleRoleSubmit">
          保存
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.admin-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.filter-card,
.table-card {
  border-color: #e5eaf3;
  border-radius: 14px;
}

.filter-card :deep(.el-card__body) {
  padding: 16px 16px 0;
}

.filter-form :deep(.el-form-item) {
  margin-bottom: 16px;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
