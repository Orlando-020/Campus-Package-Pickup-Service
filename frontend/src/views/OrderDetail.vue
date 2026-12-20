<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

import PhotoUpload from '@/components/PhotoUpload.vue'
import ContactAdminDialog from '@/components/ContactAdminDialog.vue'
import ReviewDialog from '@/components/ReviewDialog.vue'
import { cancelOrder, confirmOrder, deliverOrder, getOrderDetail } from '@/api/order'
import { getOrderReviews } from '@/api/review'
import { useUserStore } from '@/stores/user'
import { REVIEW_ROLE_TYPE_LABELS, getOrderStatusMeta } from '@/utils/dict'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const order = ref(null)
const reviews = ref([])
const loading = ref(true)
const errorText = ref('')
// 空字符串表示没有操作进行中；否则保存正在执行的操作名称
const actionLoading = ref('')
const reviewDialogVisible = ref(false)
const contactDialogVisible = ref(false)
const deliverDialogVisible = ref(false)
const deliveryPhoto = ref('')

const orderId = computed(() => route.params.id)
const currentUserId = computed(() => userStore.userInfo?.id)

const isPublisher = computed(
  () => Boolean(order.value) && currentUserId.value === order.value.publisherId,
)
const isAssignedRunner = computed(
  () =>
    Boolean(order.value) &&
    order.value.runnerId !== null &&
    order.value.runnerId !== undefined &&
    currentUserId.value === order.value.runnerId,
)
const isPublisherRole = computed(() => ['USER', 'RUNNER'].includes(userStore.role))
const isCertifiedRunner = computed(
  () => userStore.role === 'RUNNER' && userStore.userInfo?.certStatus === 2,
)

// 角色 + 归属 + 状态三重判断；最终仍由后端校验并兜底
const canCancel = computed(
  () =>
    isPublisher.value &&
    isPublisherRole.value &&
    ['PENDING', 'ACCEPTED'].includes(order.value?.status),
)
const canDeliver = computed(
  () =>
    isAssignedRunner.value &&
    isCertifiedRunner.value &&
    order.value?.status === 'ACCEPTED',
)
const canConfirm = computed(() => {
  if (order.value?.status !== 'DELIVERING') {
    return false
  }
  if (isPublisher.value && isPublisherRole.value) {
    return !order.value.publisherConfirmTime
  }
  return isAssignedRunner.value && !order.value.runnerConfirmTime
})
const confirmButtonLabel = computed(() => (isPublisher.value ? '确认收货' : '确认送达'))
const showConfirmations = computed(() =>
  ['DELIVERING', 'DONE', 'REVIEWED'].includes(order.value?.status),
)
const myReview = computed(() =>
  reviews.value.find((review) => review.reviewerId === currentUserId.value),
)
const canReview = computed(
  () =>
    order.value?.status === 'DONE' &&
    isPublisher.value &&
    isPublisherRole.value &&
    !myReview.value,
)
const hasActions = computed(
  () => canCancel.value || canDeliver.value || canConfirm.value || canReview.value,
)
const canContactAdmin = computed(
  () => (isPublisher.value || isAssignedRunner.value) && isPublisherRole.value,
)

async function loadOrder() {
  try {
    const res = await getOrderDetail(orderId.value)
    order.value = res.data || null
    errorText.value = ''
  } catch (error) {
    order.value = null
    errorText.value = error?.message || '订单不存在或无权查看'
  }
}

async function loadReviews() {
  if (!order.value) {
    reviews.value = []
    return
  }
  try {
    const res = await getOrderReviews(orderId.value)
    reviews.value = res.data || []
  } catch {
    reviews.value = []
  }
}

async function refreshPage(showLoading = false) {
  if (showLoading) {
    loading.value = true
  }
  try {
    await loadOrder()
    await loadReviews()
  } finally {
    loading.value = false
  }
}

async function handleCancel() {
  if (!order.value || actionLoading.value) {
    return
  }
  try {
    let reason = ''
    if (order.value.status === 'ACCEPTED') {
      const { value } = await ElMessageBox.prompt('请输入取消原因', '取消已接单订单', {
        confirmButtonText: '确认取消',
        cancelButtonText: '再想想',
        inputType: 'textarea',
        inputPlaceholder: '请填写取消原因（必填，最多 200 个字符）',
        inputValidator: (input) => {
          if (!input || !input.trim()) return '请填写取消原因'
          if (input.trim().length > 200) return '取消原因不能超过 200 个字符'
          return true
        },
        type: 'warning',
      })
      reason = value.trim()
    } else {
      await ElMessageBox.confirm('取消后订单不可恢复，确定取消吗？', '取消订单', {
        confirmButtonText: '确认取消',
        cancelButtonText: '再想想',
        type: 'warning',
      })
    }

    actionLoading.value = 'cancel'
    await cancelOrder(order.value.id, reason ? { reason } : {})
    ElMessage.success('订单已取消')
    await refreshPage()
  } catch {
    // 用户关闭确认框或接口失败；接口错误已由 request.js 统一提示
  } finally {
    actionLoading.value = ''
  }
}

function openDeliverDialog() {
  if (!order.value || actionLoading.value) {
    return
  }
  deliveryPhoto.value = ''
  deliverDialogVisible.value = true
}

async function submitDeliver() {
  if (!order.value || actionLoading.value) {
    return
  }
  actionLoading.value = 'deliver'
  try {
    await deliverOrder(
      order.value.id,
      deliveryPhoto.value ? { delivery_photo: deliveryPhoto.value } : {},
    )
    ElMessage.success('已开始配送')
    deliverDialogVisible.value = false
    await refreshPage()
  } catch {
    // request.js 已统一提示错误
  } finally {
    actionLoading.value = ''
  }
}

async function handleConfirm() {
  if (!order.value || actionLoading.value) {
    return
  }
  const isPublisherAction = isPublisher.value
  const actionLabel = isPublisherAction ? '确认收货' : '确认送达'
  const tip = isPublisherAction
    ? '确认已经收到货物吗？发布方确认收货后即默认送达完成，无需跑腿员再次确认，订单将直接完成。'
    : '确认货物已经送达发布方吗？跑腿员确认送达后，仍需等待发布方确认收货，订单才会完成。'
  try {
    await ElMessageBox.confirm(tip, actionLabel, {
      confirmButtonText: actionLabel,
      cancelButtonText: '取消',
      type: 'warning',
    })
  } catch {
    return
  }

  actionLoading.value = 'confirm'
  try {
    const res = await confirmOrder(order.value.id)
    if (res?.data?.status === 'DONE') {
      ElMessage.success('订单已完成')
    } else {
      ElMessage.success(
        isPublisherAction ? '已确认收货，等待跑腿员确认送达' : '已确认送达，等待发布方确认收货',
      )
    }
    await refreshPage()
  } catch {
    // request.js 已统一提示错误
  } finally {
    actionLoading.value = ''
  }
}

async function handleReviewSubmitted() {
  await refreshPage()
}

onMounted(() => {
  refreshPage(true)
})

watch(
  () => route.params.id,
  () => {
    refreshPage(true)
  },
)
</script>

<template>
  <div class="page">
    <el-skeleton v-if="loading" :rows="8" animated />

    <el-card v-else-if="!order" shadow="never" class="empty-card">
      <el-empty :description="errorText || '订单不存在或无权查看'">
        <el-button type="primary" @click="router.push('/hall')">返回任务大厅</el-button>
      </el-empty>
    </el-card>

    <template v-else>
      <div class="detail-head">
        <div>
          <el-button link class="back-button" @click="router.back()">← 返回</el-button>
          <h1>订单详情</h1>
          <p class="order-no">订单号：{{ order.orderNo }}</p>
        </div>
        <div class="head-summary">
          <el-tag
            :type="getOrderStatusMeta(order.status).type"
            :effect="getOrderStatusMeta(order.status).effect"
            size="large"
          >
            {{ getOrderStatusMeta(order.status).label }}
          </el-tag>
          <div class="head-reward">¥ {{ Number(order.reward).toFixed(2) }}</div>
          <el-button v-if="canContactAdmin" plain size="small" @click="contactDialogVisible = true">
            联系管理员
          </el-button>
        </div>
      </div>

      <div v-if="hasActions" class="action-bar">
        <el-button
          v-if="canCancel"
          type="danger"
          plain
          :loading="actionLoading === 'cancel'"
          :disabled="Boolean(actionLoading) && actionLoading !== 'cancel'"
          @click="handleCancel"
        >
          取消订单
        </el-button>
        <el-button
          v-if="canDeliver"
          type="primary"
          :loading="actionLoading === 'deliver'"
          :disabled="Boolean(actionLoading) && actionLoading !== 'deliver'"
          @click="openDeliverDialog"
        >
          开始配送
        </el-button>
        <el-button
          v-if="canConfirm"
          type="success"
          :loading="actionLoading === 'confirm'"
          :disabled="Boolean(actionLoading) && actionLoading !== 'confirm'"
          @click="handleConfirm"
        >
          {{ confirmButtonLabel }}
        </el-button>
        <el-button v-if="canReview" type="success" @click="reviewDialogVisible = true">
          去评价
        </el-button>
      </div>

      <el-row :gutter="16">
        <el-col :xs="24" :lg="14">
          <el-card class="info-card" shadow="never">
            <template #header>
              <h2>订单信息</h2>
            </template>
            <el-descriptions :column="2" border>
              <el-descriptions-item label="任务类型">
                {{ order.taskTypeName || '—' }}
              </el-descriptions-item>
              <el-descriptions-item label="发布者">
                {{ order.publisherNickname || '—' }}
              </el-descriptions-item>
              <el-descriptions-item label="接单跑腿员">
                {{ order.runnerNickname || '暂未接单' }}
              </el-descriptions-item>
              <el-descriptions-item label="期望完成时间">
                {{ order.expectTime }}
              </el-descriptions-item>
              <el-descriptions-item label="取件地址" :span="2">
                {{ order.pickupAddr }}
              </el-descriptions-item>
              <el-descriptions-item label="送达地址" :span="2">
                {{ order.deliveryAddr }}
              </el-descriptions-item>
              <el-descriptions-item label="联系方式" :span="2">
                {{ order.contact }}
              </el-descriptions-item>
              <el-descriptions-item label="备注" :span="2">
                {{ order.remark || '无' }}
              </el-descriptions-item>
              <el-descriptions-item label="快递单照片" :span="2">
                <el-image
                  v-if="order.waybillPhoto"
                  :src="order.waybillPhoto"
                  :preview-src-list="[order.waybillPhoto]"
                  fit="cover"
                  preview-teleported
                  class="evidence-image"
                />
                <span v-else class="evidence-empty">未上传</span>
              </el-descriptions-item>
              <el-descriptions-item label="送达照片" :span="2">
                <el-image
                  v-if="order.deliveryPhoto"
                  :src="order.deliveryPhoto"
                  :preview-src-list="[order.deliveryPhoto]"
                  fit="cover"
                  preview-teleported
                  class="evidence-image"
                />
                <span v-else class="evidence-empty">未上传</span>
              </el-descriptions-item>
              <el-descriptions-item v-if="showConfirmations" label="送达确认" :span="2">
                <div class="confirm-status">
                  <el-tag :type="order.publisherConfirmTime ? 'success' : 'info'" effect="plain">
                    发布方：{{ order.publisherConfirmTime ? `已确认收货（${order.publisherConfirmTime}）` : '待确认收货' }}
                  </el-tag>
                  <el-tag :type="order.runnerConfirmTime ? 'success' : 'info'" effect="plain">
                    跑腿员：{{ order.runnerConfirmTime ? `已确认送达（${order.runnerConfirmTime}）` : '待确认送达' }}
                  </el-tag>
                </div>
              </el-descriptions-item>
              <el-descriptions-item label="下单时间">
                {{ order.createTime }}
              </el-descriptions-item>
              <el-descriptions-item label="更新时间">
                {{ order.updateTime }}
              </el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>

        <el-col :xs="24" :lg="10">
          <el-card class="timeline-card" shadow="never">
            <template #header>
              <h2>订单轨迹</h2>
            </template>
            <el-timeline v-if="order.tracks && order.tracks.length">
              <el-timeline-item
                v-for="track in order.tracks"
                :key="track.id"
                :timestamp="track.createTime"
                placement="top"
                :type="getOrderStatusMeta(track.toStatus).type"
              >
                <div class="track-header">
                  <strong>{{ track.description }}</strong>
                  <div class="track-status">
                    <el-tag
                      v-if="track.fromStatus"
                      size="small"
                      effect="plain"
                      :type="getOrderStatusMeta(track.fromStatus).type"
                    >
                      {{ getOrderStatusMeta(track.fromStatus).label }}
                    </el-tag>
                    <span v-if="track.fromStatus" class="track-arrow">→</span>
                    <el-tag
                      size="small"
                      :type="getOrderStatusMeta(track.toStatus).type"
                    >
                      {{ getOrderStatusMeta(track.toStatus).label }}
                    </el-tag>
                  </div>
                </div>
                <div class="track-operator">
                  操作人 ID：{{ track.operatorId ?? '系统' }}
                </div>
              </el-timeline-item>
            </el-timeline>
            <el-empty v-else description="暂无订单轨迹" :image-size="72" />
          </el-card>
        </el-col>
      </el-row>

      <el-card class="review-card" shadow="never">
        <template #header>
          <h2>订单评价</h2>
        </template>
        <template v-if="reviews.length">
          <div v-for="review in reviews" :key="review.id" class="review-item">
            <div class="review-head">
              <div class="review-user">
                <strong>{{ review.anonymous ? '匿名用户' : review.reviewerNickname || '匿名用户' }}</strong>
                <el-tag v-if="review.anonymous" size="small" type="info" effect="plain">匿名评价</el-tag>
                <el-tag v-else size="small" type="info" effect="plain">
                  {{ REVIEW_ROLE_TYPE_LABELS[review.roleType] || review.roleType }}
                </el-tag>
              </div>
              <el-rate :model-value="review.score" disabled show-score />
            </div>
            <p class="review-content">
              {{ review.content || '该用户未填写文字评价' }}
            </p>
            <div class="review-meta">{{ review.createTime }}</div>
          </div>
        </template>
        <el-empty v-else description="暂无评价" :image-size="72" />
      </el-card>

      <el-dialog
        v-model="deliverDialogVisible"
        title="开始配送"
        width="480px"
        align-center
        :close-on-click-modal="false"
      >
        <p class="deliver-tip">
          可上传一张送达照片作为配送凭证（选填），上传后可点击缩略图预览。
        </p>
        <PhotoUpload
          v-model="deliveryPhoto"
          tip="选填：支持 JPG、PNG、GIF、WebP，单张不超过 5MB。"
        />
        <template #footer>
          <el-button :disabled="actionLoading === 'deliver'" @click="deliverDialogVisible = false">
            取消
          </el-button>
          <el-button
            type="primary"
            :loading="actionLoading === 'deliver'"
            :disabled="Boolean(actionLoading) && actionLoading !== 'deliver'"
            @click="submitDeliver"
          >
            确认开始配送
          </el-button>
        </template>
      </el-dialog>

      <ReviewDialog
        v-model="reviewDialogVisible"
        :order-id="order.id"
        @submitted="handleReviewSubmitted"
      />
      <ContactAdminDialog
        v-model="contactDialogVisible"
        :order-id="order.id"
        :order-no="order.orderNo"
      />
    </template>
  </div>
</template>

<style scoped>
.detail-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 16px;
}

.back-button {
  margin-bottom: 4px;
  padding-left: 0;
}

.detail-head h1 {
  margin: 0;
  color: #111827;
  font-size: 24px;
}

.order-no {
  margin: 8px 0 0;
  color: #6b7280;
  font-size: 13px;
}

.head-summary {
  display: flex;
  align-items: flex-end;
  gap: 18px;
  flex-shrink: 0;
}

.head-reward {
  color: #dc2626;
  font-size: 24px;
  font-weight: 700;
  line-height: 1;
}

.action-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 16px;
}

.empty-card,
.info-card,
.timeline-card,
.review-card {
  border-color: #e5eaf3;
  border-radius: 16px;
}

.info-card,
.timeline-card {
  margin-bottom: 16px;
}

.info-card h2,
.timeline-card h2,
.review-card h2 {
  margin: 0;
  color: #1f2937;
  font-size: 17px;
  font-weight: 600;
}

.track-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 10px;
  flex-wrap: wrap;
}

.track-status {
  display: flex;
  align-items: center;
  gap: 6px;
}

.track-arrow {
  color: #9ca3af;
  font-size: 12px;
}

.track-operator {
  margin-top: 4px;
  color: #9ca3af;
  font-size: 12px;
}

.review-item + .review-item {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #f0f2f5;
}

.review-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}

.review-user {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #374151;
}

.review-content {
  margin: 10px 0 6px;
  color: #4b5563;
  line-height: 1.7;
}

.review-meta {
  color: #9ca3af;
  font-size: 12px;
}

.evidence-image {
  display: block;
  width: 120px;
  height: 90px;
  border: 1px solid #e5eaf3;
  border-radius: 8px;
}

.evidence-empty {
  color: #9ca3af;
}

.confirm-status {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.deliver-tip {
  margin: 0 0 14px;
  color: #6b7280;
  font-size: 13px;
  line-height: 1.6;
}

@media (max-width: 768px) {
  .detail-head {
    align-items: flex-start;
    flex-direction: column;
  }

  .head-summary {
    align-items: flex-start;
  }
}
</style>
