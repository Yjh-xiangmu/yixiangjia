<template>
  <div class="orders-container">
    <el-table :data="orderList" style="width: 100%" v-loading="loading">
      <el-table-column prop="orderNo" label="订单号" width="210" />
      <el-table-column label="买家" width="100">
        <template #default="scope">
          <span style="font-weight:500;font-size:13px;">{{ scope.row.buyerName || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="商品" width="140" show-overflow-tooltip>
        <template #default="scope">
          <span style="font-size:13px;color:#475569;">{{ scope.row.productInfo || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="金额(元)" width="90">
        <template #default="scope">
          <span style="color:#f56c6c;font-weight:bold;">
            {{ scope.row.orderType === 1 ? '捐赠' : ('￥' + scope.row.totalAmount) }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="receiverAddress" label="买家收货地址" show-overflow-tooltip />
      <el-table-column prop="logisticsNo" label="物流单号" width="150">
        <template #default="scope">
          <span v-if="scope.row.logisticsNo">{{ scope.row.logisticsNo }}</span>
          <span v-else style="color:#ccc;">-</span>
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
      <el-table-column prop="createTime" label="下单时间" width="160" />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="scope">
          <el-button v-if="scope.row.status === 0" link type="primary" size="small" @click="confirmOrder(scope.row.id)">确认订单</el-button>
          <el-button v-if="scope.row.status === 1" link type="success" size="small" @click="openShipDialog(scope.row)">去发货</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 发货弹窗 -->
    <el-dialog v-model="shipDialogVisible" title="填写物流信息" width="400px">
      <el-form label-width="90px">
        <el-form-item label="物流单号">
          <el-input v-model="logisticsNo" placeholder="请输入物流单号（可选）" clearable />
        </el-form-item>
        <div style="color:#909399;font-size:12px;margin-left:90px;">不填写单号也可直接确认发货</div>
      </el-form>
      <template #footer>
        <el-button @click="shipDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitShip" :loading="shipping">确认发货</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const currentUser = JSON.parse(localStorage.getItem('user') || '{}')
const loading = ref(false)
const orderList = ref([])
const shipDialogVisible = ref(false)
const logisticsNo = ref('')
const shipping = ref(false)
const currentShipOrderId = ref(null)

const fetchOrders = async () => {
  if (!currentUser.id) return
  loading.value = true
  try {
    const res = await axios.get(`/api/order/mySales?userId=${currentUser.id}`)
    if (res.data.code === 200) orderList.value = res.data.data
  } finally { loading.value = false }
}

const confirmOrder = async (orderId) => {
  const res = await axios.get(`/api/order/confirm?orderId=${orderId}`)
  if (res.data.code === 200) { ElMessage.success(res.data.data); fetchOrders() }
  else ElMessage.error(res.data.msg)
}

const openShipDialog = (order) => {
  currentShipOrderId.value = order.id
  logisticsNo.value = ''
  shipDialogVisible.value = true
}

const submitShip = async () => {
  shipping.value = true
  try {
    const params = { orderId: currentShipOrderId.value }
    if (logisticsNo.value.trim()) params.logisticsNo = logisticsNo.value.trim()
    const res = await axios.get('/api/order/ship', { params })
    if (res.data.code === 200) {
      ElMessage.success('发货成功')
      shipDialogVisible.value = false
      fetchOrders()
    } else ElMessage.error(res.data.msg)
  } finally { shipping.value = false }
}

onMounted(fetchOrders)
</script>

<style scoped>
.orders-container { width: 100%; }
</style>
