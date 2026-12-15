<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import { auditRunner, getPendingRunners } from '@/api/admin'
import { getRoleLabel } from '@/utils/dict'

const pendingRunners = ref([])
const loading = ref(false)
const auditingId = ref(null)
const auditingPass = ref(null)

async function loadPending() {
  loading.value = true
  try {
    const res = await getPendingRunners()
    pendingRunners.value = res.data || []
  } catch {
    pendingRunners.value = []
  } finally {
    loading.value = false
  }
}

async function handleAudit(row, pass) {
  if (auditingId.value !== null) {
    return
  }
  const actionText = pass ? '通过' : '驳回'
  const name = row.nickname || row.username

  try {
    await ElMessageBox.confirm(
      pass
        ? `确认通过「${name}」的跑腿员认证申请吗？通过后用户角色将变为跑腿员。`
        : `确认驳回「${name}」的跑腿员认证申请吗？驳回后用户可重新提交申请。`,
      `${actionText}认证申请`,
      {
        confirmButtonText: `确认${actionText}`,
        cancelButtonText: '取消',
        type: pass ? 'info' : 'warning',
      },
    )
  } catch {
    return
  }

  auditingId.value = row.id
  auditingPass.value = pass
  try {
    await auditRunner(row.id, { pass })
    ElMessage.success(`已${actionText}该认证申请`)
    await loadPending()
  } catch {
    // request.js 已统一提示错误
  } finally {
    auditingId.value = null
    auditingPass.value = null
  }
}

onMounted(loadPending)
</script>

<template>
  <div class="admin-page">
    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="card-header">
          <div>
            <h2>待审核申请（{{ pendingRunners.length }}）</h2>
            <p>仅列出认证状态为待审核的普通用户申请。</p>
          </div>
          <el-button size="small" :loading="loading" @click="loadPending">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </template>

      <el-skeleton v-if="loading" :rows="5" animated />

      <el-table
        v-else
        :data="pendingRunners"
        stripe
        row-key="id"
        empty-text="暂无待审核的跑腿员申请"
      >
        <el-table-column prop="id" label="用户 ID" width="90" />
        <el-table-column prop="username" label="用户名" min-width="140" show-overflow-tooltip />
        <el-table-column prop="nickname" label="昵称" min-width="120" show-overflow-tooltip />
        <el-table-column prop="phone" label="手机号" min-width="130" show-overflow-tooltip />
        <el-table-column label="当前角色" width="100">
          <template #default="{ row }">
            <el-tag effect="plain">{{ getRoleLabel(row.role) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="认证状态" width="100">
          <template #default>
            <el-tag type="warning">待审核</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" min-width="165" />
        <el-table-column label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <el-button
              type="success"
              size="small"
              :loading="auditingId === row.id && auditingPass === true"
              :disabled="auditingId !== null && !(auditingId === row.id && auditingPass === true)"
              @click="handleAudit(row, true)"
            >
              通过
            </el-button>
            <el-button
              type="danger"
              size="small"
              plain
              :loading="auditingId === row.id && auditingPass === false"
              :disabled="auditingId !== null && !(auditingId === row.id && auditingPass === false)"
              @click="handleAudit(row, false)"
            >
              驳回
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.table-card {
  border-color: #e5eaf3;
  border-radius: 14px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.card-header h2 {
  margin: 0;
  color: #1f2937;
  font-size: 17px;
  font-weight: 600;
}

.card-header p {
  margin: 6px 0 0;
  color: #6b7280;
  font-size: 13px;
}
</style>
