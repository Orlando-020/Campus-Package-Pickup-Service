<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'

import { getAdminContacts, replyAdminContact } from '@/api/admin'
import { getRoleLabel } from '@/utils/dict'

const statusFilter = ref('')
const messages = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const loading = ref(false)

const replyVisible = ref(false)
const replyingMessage = ref(null)
const replyContent = ref('')
const submittingReply = ref(false)

async function loadContacts() {
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize: pageSize.value }
    if (statusFilter.value) {
      params.status = statusFilter.value
    }
    const res = await getAdminContacts(params)
    const page = res.data || {}
    messages.value = page.list || []
    total.value = page.total || 0
  } catch {
    messages.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function handleStatusChange() {
  pageNum.value = 1
  loadContacts()
}

function handlePageChange(page) {
  pageNum.value = page
  loadContacts()
}

function handleSizeChange(size) {
  pageSize.value = size
  pageNum.value = 1
  loadContacts()
}

function openReply(row) {
  replyingMessage.value = row
  replyContent.value = row.reply || ''
  replyVisible.value = true
}

async function submitReply() {
  if (!replyingMessage.value || submittingReply.value) {
    return
  }
  const text = replyContent.value.trim()
  if (!text) {
    ElMessage.warning('请填写回复内容')
    return
  }
  if (text.length > 500) {
    ElMessage.warning('回复内容不能超过 500 个字符')
    return
  }
  submittingReply.value = true
  try {
    await replyAdminContact(replyingMessage.value.id, { reply: text })
    ElMessage.success('回复已发送')
    replyVisible.value = false
    await loadContacts()
  } catch {
    // request.js 已统一提示错误
  } finally {
    submittingReply.value = false
  }
}

onMounted(loadContacts)
</script>

<template>
  <div class="admin-page">
    <el-card class="filter-card" shadow="never">
      <div class="card-header">
        <div>
          <h2>联系管理员消息</h2>
          <p>查看发布方、接单跑腿员的留言并回复；待回复消息优先展示。</p>
        </div>
        <div class="header-filter">
          <el-select
            v-model="statusFilter"
            placeholder="全部状态"
            clearable
            style="width: 150px"
            @change="handleStatusChange"
          >
            <el-option label="待回复" value="PENDING" />
            <el-option label="已回复" value="REPLIED" />
          </el-select>
          <el-button :loading="loading" @click="loadContacts">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </div>
    </el-card>

    <el-card class="table-card" shadow="never">
      <el-skeleton v-if="loading" :rows="6" animated />
      <template v-else>
        <el-table :data="messages" stripe row-key="id" empty-text="暂无联系消息">
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column label="留言人" min-width="140">
            <template #default="{ row }">
              <strong>{{ row.nickname || row.username }}</strong>
              <div class="sub-text">@{{ row.username }} · {{ getRoleLabel(row.userRole) }}</div>
            </template>
          </el-table-column>
          <el-table-column label="关联订单" min-width="180">
            <template #default="{ row }">
              <span v-if="row.orderId">{{ row.orderNo || `#${row.orderId}` }}</span>
              <span v-else class="sub-text">一般咨询</span>
            </template>
          </el-table-column>
          <el-table-column label="留言内容" min-width="240">
            <template #default="{ row }">
              <div class="message-content">{{ row.content }}</div>
            </template>
          </el-table-column>
          <el-table-column label="管理员回复" min-width="240">
            <template #default="{ row }">
              <div v-if="row.reply" class="message-content">{{ row.reply }}</div>
              <span v-else class="sub-text">待回复</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 'REPLIED' ? 'success' : 'warning'" size="small">
                {{ row.status === 'REPLIED' ? '已回复' : '待回复' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="留言时间" min-width="165" />
          <el-table-column label="操作" width="95" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openReply(row)">
                {{ row.reply ? '修改回复' : '回复' }}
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

    <el-dialog
      v-model="replyVisible"
      :title="`回复留言 · ${replyingMessage?.nickname || replyingMessage?.username || ''}`"
      width="520px"
      align-center
      :close-on-click-modal="false"
    >
      <div v-if="replyingMessage" class="original-message">
        <div class="sub-text">用户留言（{{ replyingMessage.createTime }}）</div>
        <p>{{ replyingMessage.content }}</p>
      </div>
      <el-input
        v-model="replyContent"
        type="textarea"
        :rows="4"
        maxlength="500"
        show-word-limit
        placeholder="请填写给用户的回复内容"
      />
      <template #footer>
        <el-button :disabled="submittingReply" @click="replyVisible = false">取消</el-button>
        <el-button type="primary" :loading="submittingReply" @click="submitReply">发送回复</el-button>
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

.header-filter {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.sub-text {
  margin-top: 3px;
  color: #9ca3af;
  font-size: 12px;
  line-height: 1.5;
}

.message-content {
  color: #374151;
  font-size: 13px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.original-message {
  margin-bottom: 14px;
  padding: 12px;
  background: #f8fafc;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
}

.original-message p {
  margin: 8px 0 0;
  color: #374151;
  font-size: 14px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
}
</style>
