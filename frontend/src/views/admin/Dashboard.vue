<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts/core'
import { BarChart, LineChart, PieChart } from 'echarts/charts'
import {
  GridComponent,
  LegendComponent,
  TitleComponent,
  TooltipComponent,
} from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

import {
  getDailyOrders,
  getRunnerRank,
  getStatsOverview,
  getTaskTypeDistribution,
} from '@/api/admin'

echarts.use([
  BarChart,
  LineChart,
  PieChart,
  GridComponent,
  LegendComponent,
  TitleComponent,
  TooltipComponent,
  CanvasRenderer,
])

const overview = ref({})
const taskTypeDist = ref([])
const dailyOrders = ref([])
const runnerRank = ref([])
const loading = ref(false)

const pieRef = ref()
const lineRef = ref()
const barRef = ref()

let pieChart = null
let lineChart = null
let barChart = null

const metrics = computed(() => {
  const data = overview.value || {}
  const completed = Number(data.completedOrderCount || 0)
  const total = Number(data.totalOrderCount || 0)
  return [
    {
      label: '总用户数',
      value: `${Number(data.userCount || 0)} 人`,
      hint: '全部注册账号',
    },
    {
      label: '跑腿员数',
      value: `${Number(data.runnerCount || 0)} 人`,
      hint: '已认证且启用',
    },
    {
      label: '今日订单',
      value: `${Number(data.todayOrderCount || 0)} 单`,
      hint: '今日新建订单',
    },
    {
      label: '待接单数',
      value: `${Number(data.pendingOrderCount || 0)} 单`,
      hint: '当前待接单',
    },
    {
      label: '完成率',
      value: `${(Number(data.completionRate || 0) * 100).toFixed(2)}%`,
      hint: `已完成 ${completed} / 总订单 ${total}`,
    },
    {
      label: '平台交易额',
      value: `¥ ${Number(data.totalAmount || 0).toFixed(2)}`,
      hint: '已完成订单报酬合计',
    },
  ]
})

function emptyTitle(text) {
  return {
    text,
    left: 'center',
    top: 'middle',
    textStyle: {
      color: '#9ca3af',
      fontSize: 14,
      fontWeight: 'normal',
    },
  }
}

function renderPieChart() {
  if (!pieChart) return
  const data = taskTypeDist.value.map((item) => ({
    name: item.taskTypeName,
    value: Number(item.orderCount || 0),
  }))
  const hasData = data.some((item) => item.value > 0)
  pieChart.setOption(
    {
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c} 单 ({d}%)',
      },
      legend: {
        show: hasData,
        bottom: 0,
        icon: 'circle',
        itemWidth: 10,
        itemHeight: 10,
        textStyle: { color: '#4b5563' },
      },
      color: ['#2563eb', '#0ea5e9', '#14b8a6', '#f59e0b', '#8b5cf6', '#ef4444', '#64748b'],
      title: hasData ? undefined : emptyTitle('暂无订单数据'),
      series: [
        {
          name: '任务类型',
          type: 'pie',
          radius: ['38%', '68%'],
          center: ['50%', '44%'],
          avoidLabelOverlap: true,
          label: {
            show: hasData,
            formatter: '{b}\n{c} 单',
          },
          data: hasData ? data : [],
        },
      ],
    },
    true,
  )
}

function renderLineChart() {
  if (!lineChart) return
  const dates = dailyOrders.value.map((item) => item.date)
  const counts = dailyOrders.value.map((item) => Number(item.orderCount || 0))
  lineChart.setOption(
    {
      tooltip: { trigger: 'axis' },
      grid: { left: 44, right: 20, top: 26, bottom: 32 },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: dates,
        axisLabel: { color: '#6b7280' },
      },
      yAxis: {
        type: 'value',
        minInterval: 1,
        axisLabel: { color: '#6b7280' },
        splitLine: { lineStyle: { type: 'dashed', color: '#eef2f7' } },
      },
      series: [
        {
          name: '订单量',
          type: 'line',
          smooth: true,
          symbolSize: 7,
          data: counts,
          lineStyle: { width: 3, color: '#2563eb' },
          itemStyle: { color: '#2563eb' },
          areaStyle: { opacity: 0.12, color: '#3b82f6' },
        },
      ],
    },
    true,
  )
}

function renderBarChart() {
  if (!barChart) return
  const names = runnerRank.value.map(
    (item) => item.runnerNickname || `跑腿员 ${item.runnerId}`,
  )
  const counts = runnerRank.value.map((item) => Number(item.orderCount || 0))
  const hasData = names.length > 0
  barChart.setOption(
    {
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: 44, right: 20, top: 28, bottom: 46 },
      xAxis: {
        type: 'category',
        data: hasData ? names : [],
        axisLabel: {
          interval: 0,
          rotate: names.length > 5 ? 20 : 0,
          color: '#6b7280',
        },
      },
      yAxis: {
        type: 'value',
        minInterval: 1,
        axisLabel: { color: '#6b7280' },
        splitLine: { lineStyle: { type: 'dashed', color: '#eef2f7' } },
      },
      title: hasData ? undefined : emptyTitle('暂无跑腿员接单数据'),
      series: [
        {
          name: '接单量',
          type: 'bar',
          barMaxWidth: 40,
          data: hasData ? counts : [],
          itemStyle: { color: '#2563eb', borderRadius: [6, 6, 0, 0] },
          label: { show: true, position: 'top', color: '#374151' },
        },
      ],
    },
    true,
  )
}

function renderCharts() {
  if (pieRef.value && !pieChart) {
    pieChart = echarts.init(pieRef.value)
  }
  if (lineRef.value && !lineChart) {
    lineChart = echarts.init(lineRef.value)
  }
  if (barRef.value && !barChart) {
    barChart = echarts.init(barRef.value)
  }
  renderPieChart()
  renderLineChart()
  renderBarChart()
}

async function loadDashboard() {
  if (loading.value) {
    return
  }
  loading.value = true
  try {
    const [overviewRes, distRes, dailyRes, rankRes] = await Promise.allSettled([
      getStatsOverview(),
      getTaskTypeDistribution(),
      getDailyOrders(7),
      getRunnerRank(10),
    ])
    overview.value =
      overviewRes.status === 'fulfilled' ? overviewRes.value.data || {} : {}
    taskTypeDist.value =
      distRes.status === 'fulfilled' ? distRes.value.data || [] : []
    dailyOrders.value =
      dailyRes.status === 'fulfilled' ? dailyRes.value.data || [] : []
    runnerRank.value =
      rankRes.status === 'fulfilled' ? rankRes.value.data || [] : []

    await nextTick()
    renderCharts()
  } finally {
    loading.value = false
  }
}

function handleResize() {
  pieChart?.resize()
  lineChart?.resize()
  barChart?.resize()
}

onMounted(async () => {
  window.addEventListener('resize', handleResize)
  await loadDashboard()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  pieChart?.dispose()
  lineChart?.dispose()
  barChart?.dispose()
  pieChart = null
  lineChart = null
  barChart = null
})
</script>

<template>
  <div class="dashboard">
    <div class="dashboard-toolbar">
      <span class="toolbar-hint">
        统计口径：完成率 =（待评价 + 已评价）/ 订单总数；交易额为已完成订单报酬合计。
      </span>
      <el-button :loading="loading" @click="loadDashboard">
        <el-icon><Refresh /></el-icon>
        刷新数据
      </el-button>
    </div>

    <div class="metrics-grid">
      <el-card
        v-for="metric in metrics"
        :key="metric.label"
        class="metric-card"
        shadow="never"
      >
        <div class="metric-label">{{ metric.label }}</div>
        <div class="metric-value">{{ metric.value }}</div>
        <div class="metric-hint">{{ metric.hint }}</div>
      </el-card>
    </div>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="10">
        <el-card class="chart-card" shadow="never">
          <template #header>
            <h3>任务类型占比</h3>
          </template>
          <div ref="pieRef" class="chart" />
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="14">
        <el-card class="chart-card" shadow="never">
          <template #header>
            <h3>近 7 天订单量</h3>
          </template>
          <div ref="lineRef" class="chart" />
        </el-card>
      </el-col>
    </el-row>

    <el-card class="chart-card" shadow="never">
      <template #header>
        <h3>跑腿员接单排行（Top 10）</h3>
      </template>
      <div ref="barRef" class="chart chart--bar" />
    </el-card>
  </div>
</template>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.dashboard-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
}

.toolbar-hint {
  color: #6b7280;
  font-size: 13px;
  line-height: 1.6;
}

.metrics-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(170px, 1fr));
  gap: 16px;
}

.metric-card {
  border-color: #e5eaf3;
  border-radius: 14px;
}

.metric-card :deep(.el-card__body) {
  padding: 18px;
}

.metric-label {
  color: #6b7280;
  font-size: 13px;
}

.metric-value {
  margin-top: 8px;
  color: #111827;
  font-size: 24px;
  font-weight: 700;
  line-height: 1.3;
}

.metric-hint {
  margin-top: 6px;
  color: #9ca3af;
  font-size: 12px;
}

.chart-card {
  margin-bottom: 16px;
  border-color: #e5eaf3;
  border-radius: 14px;
}

.chart-card h3 {
  margin: 0;
  color: #1f2937;
  font-size: 16px;
  font-weight: 600;
}

.chart {
  width: 100%;
  height: 320px;
}

.chart--bar {
  height: 340px;
}
</style>
