<template>
  <div class="dashboard-container">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-value">{{ stats.availableProducts }}</div>
          <div class="stat-label">在售商品数</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover" style="border-left: 4px solid #f59e0b;">
          <div class="stat-value" style="color: #f59e0b;">{{ stats.pendingShip }}</div>
          <div class="stat-label">待发货订单</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover" style="border-left: 4px solid #10b981;">
          <div class="stat-value" style="color: #10b981;">{{ stats.completedOrders }}</div>
          <div class="stat-label">已完成交易</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover" style="border-left: 4px solid #6366f1;">
          <div class="stat-value" style="color: #6366f1;">￥{{ stats.totalRevenue }}</div>
          <div class="stat-label">累计收益</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 近期订单 -->
    <el-card style="margin-top: 20px;" shadow="never">
      <template #header><span>最近5笔订单</span></template>
      <el-table :data="recentOrders" style="width: 100%" v-loading="loading">
        <el-table-column prop="orderNo" label="订单号" width="220" />
        <el-table-column prop="totalAmount" label="金额(元)" width="100">
          <template #default="scope">
            <span style="color: #f56c6c; font-weight: bold;">￥{{ scope.row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag type="warning" v-if="scope.row.status === 0" size="small">待确认</el-tag>
            <el-tag type="info" v-else-if="scope.row.status === 1" size="small">待发货</el-tag>
            <el-tag type="primary" v-else-if="scope.row.status === 2" size="small">运输中</el-tag>
            <el-tag type="success" v-else size="small">已完成</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const loading = ref(false)
const currentUser = JSON.parse(localStorage.getItem('user') || '{}')

const stats = ref({
  availableProducts: 0,
  pendingShip: 0,
  completedOrders: 0,
  totalRevenue: '0.00'
})
const recentOrders = ref([])

const loadDashboard = async () => {
  if (!currentUser.id) return
  loading.value = true
  try {
    const [productsRes, ordersRes] = await Promise.all([
      axios.get(`/api/product/myList?userId=${currentUser.id}`),
      axios.get(`/api/order/mySales?userId=${currentUser.id}`)
    ])

    if (productsRes.data.code === 200) {
      const products = productsRes.data.data
      stats.value.availableProducts = products.filter(p => p.status === 0).length
    }

    if (ordersRes.data.code === 200) {
      const orders = ordersRes.data.data
      stats.value.pendingShip = orders.filter(o => o.status === 1).length
      stats.value.completedOrders = orders.filter(o => o.status === 3).length
      const revenue = orders
        .filter(o => o.status === 3 && o.totalAmount)
        .reduce((sum, o) => sum + parseFloat(o.totalAmount), 0)
      stats.value.totalRevenue = revenue.toFixed(2)
      recentOrders.value = orders.slice(0, 5)
    }
  } finally {
    loading.value = false
  }
}

onMounted(loadDashboard)
</script>

<style scoped>
.dashboard-container { width: 100%; }
.stat-row { margin-bottom: 0; }
.stat-card {
  border-left: 4px solid #3b82f6;
  text-align: center;
  padding: 10px 0;
}
.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #3b82f6;
  line-height: 1.2;
}
.stat-label {
  font-size: 13px;
  color: #94a3b8;
  margin-top: 6px;
}
</style>
