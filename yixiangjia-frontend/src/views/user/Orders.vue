<template>
  <div class="orders-container">
    <el-card>
      <template #header><div class="card-header"><span>订单与物流</span></div></template>

      <el-tabs v-model="activeTab" @tab-change="fetchOrders">
        <el-tab-pane label="我买到的" name="buy" />
        <el-tab-pane label="我卖出的" name="sell" />
      </el-tabs>

      <el-table :data="orderList" style="width: 100%" v-loading="loading">
        <el-table-column prop="orderNo" label="订单号" width="210" />
        <el-table-column label="金额" width="90">
          <template #default="scope">
            <span style="color:#f56c6c;font-weight:bold;">
              {{ scope.row.orderType === 1 ? '捐赠' : ('￥' + scope.row.totalAmount) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="物流单号" width="140">
          <template #default="scope">
            <span v-if="scope.row.logisticsNo" style="font-size:12px;">{{ scope.row.logisticsNo }}</span>
            <span v-else style="color:#ccc;font-size:12px;">-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag type="warning" v-if="scope.row.status === 0">待确认</el-tag>
            <el-tag type="info" v-else-if="scope.row.status === 1">待发货</el-tag>
            <el-tag type="primary" v-else-if="scope.row.status === 2">运输中</el-tag>
            <el-tag type="success" v-else>已完成</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" width="160" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <!-- 买家操作 -->
            <template v-if="activeTab === 'buy'">
              <el-button v-if="scope.row.status === 2" link type="primary" size="small" @click="receive(scope.row.id)">确认收货</el-button>
              <template v-if="scope.row.status === 3">
                <el-button v-if="!reviewedOrderIds.has(scope.row.id)" link type="warning" size="small" @click="openReviewDialog(scope.row)">去评价</el-button>
                <span v-else style="color:#67c23a;font-size:12px;">已评价</span>
              </template>
              <!-- 退款按钮：已付款或运输中的非捐赠订单 -->
              <template v-if="scope.row.orderType === 0 && (scope.row.status === 1 || scope.row.status === 2)">
                <template v-if="refundMap[scope.row.id]">
                  <el-tag size="small" type="warning" v-if="refundMap[scope.row.id].status === 0">退款中</el-tag>
                  <el-tag size="small" type="success" v-else-if="refundMap[scope.row.id].status === 1">已退款</el-tag>
                  <el-tag size="small" type="danger" v-else>退款拒绝</el-tag>
                </template>
                <el-button v-else link type="danger" size="small" @click="openRefundDialog(scope.row)">申请退款</el-button>
              </template>
            </template>
            <!-- 卖家操作 -->
            <template v-if="activeTab === 'sell'">
              <el-button v-if="scope.row.status === 0" link type="primary" size="small" @click="confirmOrder(scope.row.id)">确认订单</el-button>
              <el-button v-if="scope.row.status === 1" link type="success" size="small" @click="openShipDialog(scope.row)">去发货</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 发货弹窗 -->
    <el-dialog v-model="shipDialogVisible" title="填写物流信息" width="400px">
      <el-form label-width="90px">
        <el-form-item label="物流单号">
          <el-input v-model="logisticsNo" placeholder="请输入物流单号（可选）" clearable />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitShip" :loading="shipping">确认发货</el-button>
      </template>
    </el-dialog>

    <!-- 评价弹窗 -->
    <el-dialog v-model="reviewDialogVisible" title="评价商品" width="440px">
      <el-form label-width="80px" style="margin-top:8px;">
        <el-form-item label="综合评分">
          <el-rate v-model="reviewForm.score" :texts="['很差','较差','一般','不错','很棒']" show-text />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="reviewForm.content" type="textarea" :rows="4" placeholder="请分享您对商品的真实体验..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReview" :loading="submittingReview">提交评价</el-button>
      </template>
    </el-dialog>

    <!-- 退款申请弹窗 -->
    <el-dialog v-model="refundDialogVisible" title="申请退款" width="440px">
      <el-form label-width="80px" style="margin-top:8px;">
        <el-form-item label="退款原因">
          <el-input v-model="refundReason" type="textarea" :rows="4" placeholder="请描述退款原因..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="refundDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="submitRefund" :loading="submittingRefund">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const orderList = ref([])
const loading = ref(false)
const activeTab = ref('buy')
const reviewedOrderIds = ref(new Set())
const refundMap = ref({}) // orderId → refund 对象

const shipDialogVisible = ref(false)
const logisticsNo = ref('')
const shipping = ref(false)
const currentShipOrderId = ref(null)

const reviewDialogVisible = ref(false)
const submittingReview = ref(false)
const reviewForm = reactive({ orderId: null, score: 5, content: '' })

const refundDialogVisible = ref(false)
const submittingRefund = ref(false)
const refundReason = ref('')
const currentRefundOrder = ref(null)

const fetchOrders = async () => {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  if (!user.id) return
  loading.value = true
  try {
    const url = activeTab.value === 'buy'
      ? `/api/order/myOrders?userId=${user.id}`
      : `/api/order/mySales?userId=${user.id}`
    const res = await axios.get(url)
    if (res.data.code === 200) orderList.value = res.data.data
    else ElMessage.error(res.data.msg)
  } catch { ElMessage.error('获取列表失败') }
  finally { loading.value = false }
}

const loadReviewedOrderIds = async () => {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  if (!user.id) return
  const res = await axios.get(`/api/review/myReviewedOrderIds?userId=${user.id}`)
  if (res.data.code === 200) reviewedOrderIds.value = new Set(res.data.data)
}

const loadRefunds = async () => {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  if (!user.id) return
  const res = await axios.get(`/api/refund/myList?userId=${user.id}`)
  if (res.data.code === 200) {
    const map = {}
    res.data.data.forEach(r => { map[r.orderId] = r })
    refundMap.value = map
  }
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

const receive = async (orderId) => {
  const res = await axios.get(`/api/order/receive?orderId=${orderId}`)
  if (res.data.code === 200) {
    ElMessage.success(res.data.data || '收货成功，积分已到账')
    const user = JSON.parse(localStorage.getItem('user') || '{}')
    const userRes = await axios.get(`/api/user/info?id=${user.id}`)
    if (userRes.data.code === 200) localStorage.setItem('user', JSON.stringify(userRes.data.data))
    fetchOrders()
  } else ElMessage.error(res.data.msg)
}

const openReviewDialog = (order) => {
  reviewForm.orderId = order.id
  reviewForm.score = 5
  reviewForm.content = ''
  reviewDialogVisible.value = true
}

const submitReview = async () => {
  if (!reviewForm.content.trim()) return ElMessage.warning('请填写评价内容')
  submittingReview.value = true
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  try {
    const res = await axios.post('/api/review/submit', {
      orderId: reviewForm.orderId,
      reviewerId: user.id,
      score: reviewForm.score,
      content: reviewForm.content
    })
    if (res.data.code === 200) {
      ElMessage.success('评价成功，感谢您的反馈！')
      reviewDialogVisible.value = false
      reviewedOrderIds.value.add(reviewForm.orderId)
    } else ElMessage.error(res.data.msg)
  } finally { submittingReview.value = false }
}

const openRefundDialog = (order) => {
  currentRefundOrder.value = order
  refundReason.value = ''
  refundDialogVisible.value = true
}

const submitRefund = async () => {
  if (!refundReason.value.trim()) return ElMessage.warning('请填写退款原因')
  submittingRefund.value = true
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  try {
    const res = await axios.post('/api/refund/apply', {
      orderId: currentRefundOrder.value.id,
      buyerId: user.id,
      reason: refundReason.value
    })
    if (res.data.code === 200) {
      ElMessage.success(res.data.data)
      refundDialogVisible.value = false
      loadRefunds()
    } else ElMessage.error(res.data.msg)
  } finally { submittingRefund.value = false }
}

onMounted(() => {
  fetchOrders()
  loadReviewedOrderIds()
  loadRefunds()
})
</script>

<style scoped>
.orders-container { width: 100%; }
</style>
