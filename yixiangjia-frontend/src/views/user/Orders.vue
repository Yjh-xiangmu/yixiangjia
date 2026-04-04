<template>
  <div class="orders-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的订单与物流</span>
        </div>
      </template>

      <el-table :data="orderList" style="width: 100%" v-loading="loading">
        <el-table-column prop="orderNo" label="订单号" width="220"></el-table-column>
        <el-table-column prop="totalAmount" label="金额(元)" width="100">
          <template #default="scope">
            <span style="color: #f56c6c; font-weight: bold;">￥{{ scope.row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="订单类型" width="120">
          <template #default="scope">
            <el-tag :type="scope.row.orderType === 0 ? 'primary' : 'success'">
              {{ scope.row.orderType === 0 ? '二手交易' : '公益捐赠' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="当前状态" width="120">
          <template #default="scope">
            <el-tag type="warning" v-if="scope.row.status === 0">待确认</el-tag>
            <el-tag type="info" v-if="scope.row.status === 1">待发货</el-tag>
            <el-tag type="primary" v-if="scope.row.status === 2">运输中</el-tag>
            <el-tag type="success" v-if="scope.row.status === 3">已完成</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间"></el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="scope">
            <el-button link type="primary" size="small" v-if="scope.row.status === 2">确认收货</el-button>
            <el-button link type="primary" size="small" v-if="scope.row.status === 3">评价反馈</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const orderList = ref([])
const loading = ref(false)

const fetchOrders = async () => {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  if (!user.id) return

  loading.value = true
  try {
    const res = await axios.get(`/api/order/myOrders?userId=${user.id}`)
    if (res.data.code === 200) {
      orderList.value = res.data.data
    } else {
      ElMessage.error(res.data.msg)
    }
  } catch (error) {
    ElMessage.error('获取订单列表失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.orders-container { width: 100%; }
</style>