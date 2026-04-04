<template>
  <div class="disputes-container">
    <el-tabs v-model="activeTab" @tab-change="fetchRefunds">
      <el-tab-pane label="待处理" name="0" />
      <el-tab-pane label="已处理" name="done" />
    </el-tabs>

    <el-table :data="list" style="width:100%" v-loading="loading" border>
      <el-table-column label="申请ID" prop="refund.id" width="80" />
      <el-table-column label="订单号" width="200">
        <template #default="scope">
          <span style="font-size:12px;">{{ scope.row.order?.orderNo }}</span>
        </template>
      </el-table-column>
      <el-table-column label="订单金额" width="100">
        <template #default="scope">
          <span style="color:#f56c6c;">￥{{ scope.row.order?.totalAmount }}</span>
        </template>
      </el-table-column>
      <el-table-column label="买家" width="100">
        <template #default="scope">{{ scope.row.buyerName }}</template>
      </el-table-column>
      <el-table-column label="退款原因">
        <template #default="scope">{{ scope.row.refund.reason }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="scope">
          <el-tag type="warning" v-if="scope.row.refund.status === 0">待处理</el-tag>
          <el-tag type="success" v-else-if="scope.row.refund.status === 1">已通过</el-tag>
          <el-tag type="danger" v-else>已拒绝</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="申请时间" width="160">
        <template #default="scope">{{ scope.row.refund.createTime }}</template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="scope">
          <template v-if="scope.row.refund.status === 0">
            <el-button link type="success" size="small" @click="handleRefund(scope.row.refund.id, 1)">通过</el-button>
            <el-button link type="danger" size="small" @click="handleRefund(scope.row.refund.id, 2)">拒绝</el-button>
          </template>
          <span v-else style="color:#ccc;font-size:12px;">已处理</span>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const activeTab = ref('0')
const list = ref([])

const fetchRefunds = async () => {
  loading.value = true
  try {
    const params = activeTab.value === 'done' ? {} : { status: 0 }
    const res = await axios.get('/api/admin/refunds', { params })
    if (res.data.code === 200) list.value = res.data.data
    else ElMessage.error(res.data.msg)
  } catch { ElMessage.error('加载失败') }
  finally { loading.value = false }
}

const handleRefund = async (refundId, status) => {
  const action = status === 1 ? '通过' : '拒绝'
  await ElMessageBox.confirm(`确认${action}该退款申请？`, '确认操作', { type: 'warning' })
  const res = await axios.post('/api/admin/refunds/handle', null, { params: { refundId, status } })
  if (res.data.code === 200) {
    ElMessage.success(res.data.data)
    fetchRefunds()
  } else ElMessage.error(res.data.msg)
}

onMounted(fetchRefunds)
</script>

<style scoped>
.disputes-container { width: 100%; }
</style>
