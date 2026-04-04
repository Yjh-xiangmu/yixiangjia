<template>
  <div class="dashboard-container">
    <!-- 统计卡片 -->
    <el-row :gutter="20" style="margin-bottom:20px;">
      <el-col :span="4" v-for="card in statCards" :key="card.label">
        <el-card class="stat-card" shadow="hover" :style="{ borderLeft: '4px solid ' + card.color }">
          <div class="stat-value" :style="{ color: card.color }">{{ card.value }}</div>
          <div class="stat-label">{{ card.label }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" v-loading="loading">
      <el-col :span="14">
        <el-card shadow="never">
          <template #header><span>近6个月订单量趋势</span></template>
          <div ref="lineChartRef" style="height: 300px;"></div>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card shadow="never">
          <template #header><span>已完成交易品类分布</span></template>
          <div ref="pieChartRef" style="height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const lineChartRef = ref(null)
const pieChartRef = ref(null)
let lineChart = null
let pieChart = null

const statCards = ref([
  { label: '普通用户数', value: '-', color: '#3b82f6' },
  { label: '入驻商家数', value: '-', color: '#10b981' },
  { label: '待审核商家', value: '-', color: '#f59e0b' },
  { label: '平台商品总数', value: '-', color: '#6366f1' },
  { label: '完成交易数', value: '-', color: '#ef4444' },
  { label: '总交易额(元)', value: '-', color: '#8b5cf6' },
])

const loadStats = async () => {
  loading.value = true
  try {
    const res = await axios.get('/api/admin/stats')
    if (res.data.code !== 200) return ElMessage.error(res.data.msg)
    const d = res.data.data

    statCards.value[0].value = d.totalUsers
    statCards.value[1].value = d.totalMerchants
    statCards.value[2].value = d.pendingMerchants
    statCards.value[3].value = d.totalProducts
    statCards.value[4].value = d.completedOrders
    statCards.value[5].value = '¥' + (d.totalGmv || 0)

    // 月度折线图
    const monthly = d.monthlyOrders || []
    lineChart = echarts.init(lineChartRef.value)
    lineChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: monthly.map(m => m.month), boundaryGap: false },
      yAxis: { type: 'value', minInterval: 1 },
      series: [{
        name: '订单量',
        type: 'line',
        data: monthly.map(m => m.count),
        smooth: true,
        areaStyle: { opacity: 0.15 },
        itemStyle: { color: '#3b82f6' },
        lineStyle: { color: '#3b82f6' }
      }],
      grid: { left: 40, right: 20, top: 20, bottom: 30 }
    })

    // 品类饼图
    const category = d.categoryStats || []
    pieChart = echarts.init(pieChartRef.value)
    pieChart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { orient: 'vertical', right: 10, top: 'center' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['40%', '50%'],
        data: category.length > 0 ? category : [{ name: '暂无数据', value: 1 }],
        label: { show: false }
      }]
    })
  } finally {
    loading.value = false
  }
}

onMounted(loadStats)

onBeforeUnmount(() => {
  lineChart?.dispose()
  pieChart?.dispose()
})
</script>

<style scoped>
.dashboard-container { width: 100%; }
.stat-card { text-align: center; padding: 6px 0; }
.stat-value { font-size: 28px; font-weight: bold; line-height: 1.3; }
.stat-label { font-size: 12px; color: #94a3b8; margin-top: 4px; }
</style>
