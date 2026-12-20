<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

import { applyRunner as applyRunnerApi } from '@/api/user'
import { getHallOrders, grabOrder } from '@/api/order'
import { getTaskTypeList } from '@/api/taskType'
import { useUserStore } from '@/stores/user'
import { getOrderStatusMeta } from '@/utils/dict'
import { askRunnerPhone } from '@/utils/runnerApply'

const userStore = useUserStore()
const router = useRouter()

const taskTypes = ref([])
const orders = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(6)
const activeType = ref('all')
const sortMode = ref('time')
const loading = ref(false)
const grabbingId = ref(null)
const applying = ref(false)
const currentUserId = computed(() => userStore.userInfo?.id)

const isCertifiedRunner = computed(
  () =>
    userStore.role === 'RUNNER' &&
    userStore.userInfo?.certStatus === 2 &&
    userStore.userInfo?.status === 1,
)

const isLowCredit = computed(
  () => userStore.role === 'RUNNER' && Number(userStore.userInfo?.creditScore ?? 100) < 60,
)
const canGrab = computed(() => isCertifiedRunner.value && !isLowCredit.value)

const canApplyRunner = computed(
  () => userStore.role === 'USER' && [0, 3].includes(userStore.userInfo?.certStatus),
)

const isPendingCertification = computed(() => userStore.userInfo?.certStatus === 1)

const certTip = computed(() => {
  if (userStore.role === 'USER') {
    if (isPendingCertification.value) {
      return '跑腿员认证审核中，请耐心等待管理员审核。'
    }
    return '当前可以浏览任务；申请成为跑腿员并通过审核后即可抢单。'
  }
  if (userStore.role === 'RUNNER') {
    return '当前跑腿员认证尚未通过，暂时无法抢单。'
  }
  return '当前账号不是跑腿员，仅可浏览任务；抢单需要已认证的跑腿员账号。'
})

async function loadTaskTypes() {
  const res = await getTaskTypeList()
  taskTypes.value = res.data || []
}

async function loadOrders() {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      sortBy: sortMode.value,
      sortOrder: 'desc',
    }
    if (activeType.value !== 'all') {
      params.task_type_id = Number(activeType.value)
    }
    const res = await getHallOrders(params)
    const page = res.data || {}
    orders.value = page.list || []
    total.value = page.total || 0

    // 抢单后当前页可能为空，自动回到上一页
    if (orders.value.length === 0 && pageNum.value > 1) {
      pageNum.value -= 1
      await loadOrders()
    }
  } catch {
    orders.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function handleTypeChange() {
  pageNum.value = 1
  loadOrders()
}

function handleSortChange() {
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

function creditTone(score) {
  if (score === null || score === undefined) {
    return ''
  }
  if (score >= 90) {
    return 'credit-high'
  }
  if (score >= 60) {
    return 'credit-medium'
  }
  return 'credit-low'
}

function getGrabTip() {
  if (isLowCredit.value) {
    return '信誉分低于 60，已暂停接单'
  }
  if (isPendingCertification.value) {
    return '跑腿员认证审核中，请耐心等待管理员审核'
  }
  if (userStore.role === 'USER') {
    return '请先申请成为跑腿员并通过审核后再抢单'
  }
  return '仅已认证跑腿员可以抢单'
}

async function handleGrab(order) {
  if (!canGrab.value) {
    ElMessage.warning(getGrabTip())
    return
  }
  if (grabbingId.value !== null) {
    return
  }
  grabbingId.value = order.id
  try {
    await grabOrder(order.id)
    ElMessage.success('抢单成功，可在“我的订单 - 我接的单”中查看')
    await loadOrders()
  } catch {
    // request.js 已统一提示错误
  } finally {
    grabbingId.value = null
  }
}

function goOrderDetail(orderId) {
  router.push(`/order/${orderId}`)
}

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

onMounted(async () => {
  // 信誉分可能因评价或超时扣分变化，进入大厅时刷新当前用户信息，避免展示过期状态
  await userStore.getUserInfo().catch(() => {})
  try {
    await loadTaskTypes()
  } catch {
    // 任务类型加载失败时仍可查看全部任务
  }
  await loadOrders()
})
</script>

<template>
  <div class="page">
    <div class="page-heading">
      <div>
        <h1>任务大厅</h1>
        <p>浏览进行中的校园跑腿任务；待接单可抢单，接单后信息仍保留，双方确认完成后自动退出大厅。</p>
      </div>
      <div class="sort-control">
        <span class="sort-label">排序</span>
        <el-radio-group v-model="sortMode" @change="handleSortChange">
          <el-radio-button value="time">最新发布</el-radio-button>
          <el-radio-button value="reward">报酬最高</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <div v-if="!isCertifiedRunner" class="cert-banner">
      <div class="cert-banner-text">
        <el-icon><InfoFilled /></el-icon>
        <span>{{ certTip }}</span>
      </div>
      <el-button
        v-if="canApplyRunner"
        type="primary"
        size="small"
        :loading="applying"
        @click="handleApplyRunner"
      >
        申请跑腿员
      </el-button>
      <el-tag v-else-if="isPendingCertification" type="warning" effect="plain">
        审核中
      </el-tag>
    </div>

    <el-alert
      v-if="isLowCredit"
      class="credit-banner"
      type="error"
      :closable="false"
      show-icon
      :title="`信誉分低于 60 分（当前 ${userStore.userInfo?.creditScore ?? '—'} 分），已暂停接单`"
    />

    <el-tabs v-model="activeType" class="type-tabs" @tab-change="handleTypeChange">
      <el-tab-pane label="全部" name="all" />
      <el-tab-pane
        v-for="type in taskTypes"
        :key="type.id"
        :label="type.name"
        :name="String(type.id)"
      />
    </el-tabs>

    <el-skeleton v-if="loading" :rows="6" animated />

    <el-empty v-else-if="orders.length === 0" description="暂时没有符合条件的任务" />

    <el-row v-else :gutter="16">
      <el-col
        v-for="order in orders"
        :key="order.id"
        :xs="24"
        :sm="12"
        :lg="8"
        class="task-col"
      >
        <el-card class="task-card" shadow="hover">
          <div class="card-top">
            <div class="card-tags">
              <el-tag type="primary" effect="plain">{{ order.taskTypeName }}</el-tag>
              <el-tag
                :type="getOrderStatusMeta(order.status).type"
                :effect="getOrderStatusMeta(order.status).effect"
              >
                {{ getOrderStatusMeta(order.status).label }}
              </el-tag>
            </div>
            <div class="reward">
              <span class="currency">¥</span>{{ Number(order.reward).toFixed(2) }}
            </div>
          </div>

          <div class="address-list">
            <div class="address-row">
              <span class="address-badge pickup">取</span>
              <span class="address-text">{{ order.pickupAddr }}</span>
            </div>
            <div class="address-row">
              <span class="address-badge delivery">送</span>
              <span class="address-text">{{ order.deliveryAddr }}</span>
            </div>
          </div>

          <div class="meta-list">
            <span>
              <el-icon><Timer /></el-icon>
              期望完成：{{ order.expectTime }}
            </span>
            <span>
              <el-icon><User /></el-icon>
              发布者：{{ order.publisherNickname || '—' }}
            </span>
            <span>
              <el-icon><Star /></el-icon>
              发布者信誉分：
              <strong class="credit-score" :class="creditTone(order.publisherCreditScore)">
                {{ order.publisherCreditScore ?? '—' }}
              </strong>
            </span>
          </div>

          <div class="card-footer">
            <span class="order-no">订单号：{{ order.orderNo }}</span>
            <el-button
              v-if="order.status === 'PENDING'"
              type="primary"
              :loading="grabbingId === order.id"
              :disabled="isLowCredit || (grabbingId !== null && grabbingId !== order.id)"
              @click="handleGrab(order)"
            >
              抢单
            </el-button>
            <el-button
              v-else-if="order.runnerId === currentUserId"
              type="primary"
              plain
              @click="goOrderDetail(order.id)"
            >
              查看我的接单
            </el-button>
            <span v-else class="closed-tip">当前不可抢单</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <div v-if="!loading && total > 0" class="page-pagination">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[6, 9, 12]"
        layout="total, sizes, prev, pager, next, jumper"
        background
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
      />
    </div>
  </div>
</template>

<style scoped>
.page-heading {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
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

.sort-control {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.sort-label {
  color: #6b7280;
  font-size: 14px;
}

.cert-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
  padding: 12px 16px;
  color: #92400e;
  font-size: 14px;
  background: #fffbeb;
  border: 1px solid #fde68a;
  border-radius: 10px;
}

.cert-banner-text {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
  line-height: 1.6;
}

.credit-banner {
  margin-bottom: 16px;
}

.type-tabs {
  margin-bottom: 8px;
}

.task-col {
  margin-bottom: 16px;
}

.task-card {
  height: 100%;
  border-color: #e5eaf3;
  border-radius: 16px;
}

.task-card :deep(.el-card__body) {
  display: flex;
  flex-direction: column;
  height: 100%;
  padding: 20px;
}

.card-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.card-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.reward {
  flex-shrink: 0;
  color: #dc2626;
  font-size: 24px;
  font-weight: 700;
  line-height: 1;
}

.reward .currency {
  margin-right: 2px;
  font-size: 15px;
  font-weight: 600;
}

.address-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin: 20px 0 16px;
}

.address-row {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  min-width: 0;
}

.address-badge {
  display: inline-grid;
  flex-shrink: 0;
  width: 22px;
  height: 22px;
  place-items: center;
  color: #ffffff;
  font-size: 12px;
  font-weight: 600;
  border-radius: 6px;
}

.address-badge.pickup {
  background: #2563eb;
}

.address-badge.delivery {
  background: #0f766e;
}

.address-text {
  color: #374151;
  line-height: 1.6;
  word-break: break-word;
}

.meta-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 18px;
  color: #6b7280;
  font-size: 13px;
}

.meta-list span {
  display: flex;
  align-items: center;
  gap: 6px;
}

.credit-score {
  font-weight: 700;
  color: #374151;
}

.credit-score.credit-high {
  color: #15803d;
}

.credit-score.credit-medium {
  color: #b45309;
}

.credit-score.credit-low {
  color: #b91c1c;
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: auto;
  padding-top: 14px;
  border-top: 1px solid #f0f2f5;
}

.order-no {
  overflow: hidden;
  color: #9ca3af;
  font-size: 12px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.closed-tip {
  flex-shrink: 0;
  color: #9ca3af;
  font-size: 12px;
}

.page-pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 12px;
}

@media (max-width: 768px) {
  .page-heading {
    align-items: flex-start;
    flex-direction: column;
  }

  .cert-banner {
    align-items: flex-start;
    flex-direction: column;
  }

  .card-footer {
    align-items: flex-start;
    flex-direction: column;
  }

  .card-footer .el-button {
    width: 100%;
  }
}
</style>
