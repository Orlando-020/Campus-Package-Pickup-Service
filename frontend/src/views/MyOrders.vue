<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import { getMyPublishedOrders, getMyTakenOrders } from '@/api/order'
import { useUserStore } from '@/stores/user'
import { ORDER_STATUS_OPTIONS, getOrderStatusMeta } from '@/utils/dict'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

function resolveTab(tab) {
  if (tab === 'taken' || tab === 'published') {
    return tab
  }
  // 接单方进入“我的订单”默认查看“我接的单”；普通用户/管理员仍默认查看“我发布的”
  return userStore.role === 'RUNNER' ? 'taken' : 'published'
}

const activeTab = ref(resolveTab(route.query.tab))
const tabOrder = computed(() =>
  userStore.role === 'RUNNER' ? ['taken', 'published'] : ['published', 'taken'],
)
const pageDescription = computed(() =>
  userStore.role === 'RUNNER'
    ? '接单方默认展示“我接的单”，可切换到“我发布的”查看自己发布的订单。'
    : '查看我发布的订单与我接的单，跟踪订单从待接单到评价完成的全部状态。',
)
const statusFilter = ref('')
const orders = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const loading = ref(false)

const isCertifiedRunner = computed(
  () => userStore.role === 'RUNNER' && userStore.userInfo?.certStatus === 2,
)

const canQueryCurrentTab = computed(() => {
  if (activeTab.value === 'taken') {
    return isCertifiedRunner.value
  }
  return ['USER', 'RUNNER'].includes(userStore.role)
})

const emptyText = computed(() => {
  if (activeTab.value === 'taken') {
    if (!isCertifiedRunner.value) {
      return '成为已认证跑腿员后可接单，可在右上角头像菜单申请跑腿员'
    }
    return '暂时还没有接单记录'
  }
  if (userStore.role === 'ADMIN') {
    return '管理员账号不参与发布订单'
  }
  return '暂时还没有发布记录'
})

async function loadOrders() {
  if (!canQueryCurrentTab.value) {
    orders.value = []
    total.value = 0
    return
  }
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
    }
    if (statusFilter.value) {
      params.status = statusFilter.value
    }
    const res =
      activeTab.value === 'published'
        ? await getMyPublishedOrders(params)
        : await getMyTakenOrders(params)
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

function handleTabChange(tab) {
  pageNum.value = 1
  statusFilter.value = ''
  if (route.query.tab !== tab) {
    router.replace({ query: { ...route.query, tab } }).catch(() => {})
  }
  loadOrders()
}

watch(
  () => route.query.tab,
  (tab) => {
    const nextTab = resolveTab(tab)
    if (nextTab === activeTab.value) {
      return
    }
    activeTab.value = nextTab
    pageNum.value = 1
    statusFilter.value = ''
    loadOrders()
  },
)

function handleFilterChange() {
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

function goDetail(id) {
  router.push(`/order/${id}`)
}

onMounted(loadOrders)
</script>

<template>
  <div class="page">
    <div class="page-heading">
      <h1>我的订单</h1>
      <p>{{ pageDescription }}</p>
    </div>

    <el-card class="orders-card" shadow="never">
      <el-tabs v-model="activeTab" class="orders-tabs" @tab-change="handleTabChange">
        <el-tab-pane
          v-for="tab in tabOrder"
          :key="tab"
          :label="tab === 'taken' ? '我接的单' : '我发布的'"
          :name="tab"
        />
      </el-tabs>

      <div class="filter-bar">
        <el-select
          v-model="statusFilter"
          placeholder="全部状态"
          clearable
          style="width: 180px"
          @change="handleFilterChange"
        >
          <el-option
            v-for="option in ORDER_STATUS_OPTIONS"
            :key="option.value"
            :label="option.label"
            :value="option.value"
          />
        </el-select>
      </div>

      <el-skeleton v-if="loading" :rows="5" animated />

      <template v-else>
        <el-table :data="orders" stripe row-key="id" :empty-text="emptyText">
          <el-table-column prop="orderNo" label="订单号" min-width="190" />
          <el-table-column prop="taskTypeName" label="任务类型" min-width="95" />
          <el-table-column label="报酬" width="100">
            <template #default="{ row }">
              <span class="reward-text">¥{{ Number(row.reward).toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="pickupAddr" label="取件地址" min-width="150" show-overflow-tooltip />
          <el-table-column prop="deliveryAddr" label="送达地址" min-width="150" show-overflow-tooltip />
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
          <el-table-column
            :label="activeTab === 'published' ? '接单跑腿员' : '发布者'"
            min-width="110"
          >
            <template #default="{ row }">
              {{
                activeTab === 'published'
                  ? row.runnerNickname || '待接单'
                  : row.publisherNickname || '—'
              }}
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="下单时间" min-width="165" />
          <el-table-column label="操作" width="100" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="goDetail(row.id)">查看详情</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div v-if="total > 0" class="page-pagination">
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

.orders-card {
  border-color: #e5eaf3;
  border-radius: 16px;
}

.orders-card :deep(.el-card__body) {
  padding-top: 10px;
}

.orders-tabs :deep(.el-tabs__header) {
  margin-bottom: 12px;
}

.filter-bar {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 12px;
}

.reward-text {
  color: #dc2626;
  font-weight: 600;
}

.page-pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
