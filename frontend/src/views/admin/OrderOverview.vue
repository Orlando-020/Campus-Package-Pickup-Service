<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import { getAdminOrders, updateAdminOrderStatus } from '@/api/admin'
import { ORDER_STATUS_OPTIONS, getOrderStatusMeta } from '@/utils/dict'

const router = useRouter()

const statusFilter = ref('')
const dateRange = ref([])
const orders = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const statusDialogVisible = ref(false)
const editingRow = ref(null)
const targetStatus = ref('')
const updatingStatus = ref(false)

async function loadOrders() {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
    }
    if (statusFilter.value) {
      params.status = statusFilter.value
    }
    if (Array.isArray(dateRange.value) && dateRange.value.length === 2) {
      params.startTime = dateRange.value[0]
      params.endTime = dateRange.value[1]
    }
    const res = await getAdminOrders(params)
    const page = res.data || {}
    orders.value = page.list || []
    total.value = page.total || 0
  } catch {
    orders.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadOrders()
}

function handleReset() {
  statusFilter.value = ''
  dateRange.value = []
  pageNum.value = 1
  loadOrders()
}

function handlePageChange(page) {
  pageNum.value = page
  loadOrders()
}

function handleSizeChange(size) {
  pageSize.value = size
  pageNum.value = 1
  loadOrders()
}

function viewDetail(id) {
  router.push(`/order/${id}`)
}

function openStatusDialog(row) {
  editingRow.value = row
  targetStatus.value = row.status
  statusDialogVisible.value = true
}

async function submitStatusChange() {
  if (!editingRow.value || updatingStatus.value) {
    return
  }
  if (!targetStatus.value) {
    ElMessage.warning('请选择目标状态')
    return
  }
  if (targetStatus.value === editingRow.value.status) {
    ElMessage.info('订单状态未发生变化')
    return
  }
  updatingStatus.value = true
  try {
    await updateAdminOrderStatus(editingRow.value.id, { status: targetStatus.value })
    ElMessage.success(`订单状态已调整为“${getOrderStatusMeta(targetStatus.value).label}”`)
    statusDialogVisible.value = false
    await loadOrders()
  } catch {
    // request.js 已统一提示错误
  } finally {
    updatingStatus.value = false
  }
}

onMounted(loadOrders)
</script>

<template>
  <div class="admin-page">
    <el-card class="filter-card" shadow="never">
      <el-form :inline="true" class="filter-form" @submit.prevent="handleSearch">
        <el-form-item label="订单状态">
          <el-select
            v-model="statusFilter"
            placeholder="全部状态"
            clearable
            style="width: 150px"
          >
            <el-option
              v-for="option in ORDER_STATUS_OPTIONS"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="下单时间">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            value-format="YYYY-MM-DD"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            unlink-panels
            style="width: 260px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            查询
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
        <el-table :data="orders" stripe row-key="id" empty-text="暂无符合条件的订单">
          <el-table-column prop="orderNo" label="订单号" min-width="190" show-overflow-tooltip />
          <el-table-column prop="taskTypeName" label="任务类型" min-width="95" />
          <el-table-column prop="publisherNickname" label="发布者" min-width="105" show-overflow-tooltip />
          <el-table-column label="接单跑腿员" min-width="110">
            <template #default="{ row }">
              {{ row.runnerNickname || '暂未接单' }}
            </template>
          </el-table-column>
          <el-table-column label="报酬" width="100">
            <template #default="{ row }">
              <span class="reward-text">¥{{ Number(row.reward).toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag
                :type="getOrderStatusMeta(row.status).type"
                :effect="getOrderStatusMeta(row.status).effect"
              >
                {{ getOrderStatusMeta(row.status).label }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="下单时间" min-width="165" />
          <el-table-column label="操作" width="145" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="viewDetail(row.id)">查看</el-button>
              <el-button link type="warning" @click="openStatusDialog(row)">改状态</el-button>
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

    <el-dialog
      v-model="statusDialogVisible"
      title="更改订单状态"
      width="490px"
      align-center
      :close-on-click-modal="false"
    >
      <el-alert
        type="warning"
        :closable="false"
        show-icon
        title="管理员可强制修改订单状态，不受普通状态流转限制；变更会写入管理员操作的订单轨迹。"
      />
      <el-descriptions v-if="editingRow" :column="1" border style="margin-top: 14px">
        <el-descriptions-item label="订单号">{{ editingRow.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="当前状态">
          {{ getOrderStatusMeta(editingRow.status).label }}（{{ editingRow.status }}）
        </el-descriptions-item>
      </el-descriptions>
      <el-form label-width="90px" style="margin-top: 16px">
        <el-form-item label="目标状态">
          <el-select v-model="targetStatus" style="width: 100%">
            <el-option
              v-for="option in ORDER_STATUS_OPTIONS"
              :key="option.value"
              :label="`${option.label}（${option.value}）`"
              :value="option.value"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <p class="status-tip">
        设为 DONE 或 REVIEWED 时会自动补齐双方确认时间；不会自动生成评价或修改信誉分。
      </p>
      <template #footer>
        <el-button :disabled="updatingStatus" @click="statusDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="updatingStatus" @click="submitStatusChange">
          确认修改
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

.reward-text {
  color: #dc2626;
  font-weight: 600;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.status-tip {
  margin: 12px 0 0 90px;
  color: #6b7280;
  font-size: 12px;
  line-height: 1.6;
}
</style>
