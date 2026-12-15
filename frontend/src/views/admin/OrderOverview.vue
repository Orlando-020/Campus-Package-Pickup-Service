<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'

import { getAdminOrders } from '@/api/admin'
import { ORDER_STATUS_OPTIONS, getOrderStatusMeta } from '@/utils/dict'

const router = useRouter()

const statusFilter = ref('')
const dateRange = ref([])
const orders = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const loading = ref(false)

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
          <el-table-column label="操作" width="100" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="viewDetail(row.id)">查看详情</el-button>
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
</style>
