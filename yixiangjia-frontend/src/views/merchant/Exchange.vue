<template>
  <div>
    <el-card>
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center;">
          <span>积分兑换订单管理</span>
          <el-radio-group v-model="activeStatus" @change="fetchOrders" size="small">
            <el-radio-button :label="null">全部</el-radio-button>
            <el-radio-button :label="0">待发货</el-radio-button>
            <el-radio-button :label="1">已发货</el-radio-button>
            <el-radio-button :label="2">已完成</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <el-table :data="orders" style="width:100%;" v-loading="loading" border>
        <el-table-column label="用户" width="100">
          <template #default="scope">{{ scope.row.username }}</template>
        </el-table-column>
        <el-table-column label="商品图片" width="80">
          <template #default="scope">
            <el-image
              v-if="scope.row.goods?.imageUrl"
              :src="scope.row.goods.imageUrl"
              style="width:40px;height:40px;border-radius:4px;"
              fit="cover"
              :preview-src-list="[scope.row.goods.imageUrl]"
            />
            <span v-else style="color:#ccc;font-size:12px;">无图</span>
          </template>
        </el-table-column>
        <el-table-column label="商品名称">
          <template #default="scope">{{ scope.row.goods?.name || '-' }}</template>
        </el-table-column>
        <el-table-column label="消耗积分" width="100">
          <template #default="scope">
            <span style="color:#f59e0b;font-weight:bold;">{{ scope.row.exchange.pointsCost }}</span>
          </template>
        </el-table-column>
        <el-table-column label="收货地址">
          <template #default="scope">
            <span style="font-size:13px;">{{ scope.row.exchange.receiverAddress }}</span>
          </template>
        </el-table-column>
        <el-table-column label="物流单号" width="160">
          <template #default="scope">
            <span v-if="scope.row.exchange.logisticsNo" style="font-size:12px;">{{ scope.row.exchange.logisticsNo }}</span>
            <span v-else style="color:#ccc;font-size:12px;">-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="scope">
            <el-tag v-if="scope.row.exchange.status === 0" type="warning">待发货</el-tag>
            <el-tag v-else-if="scope.row.exchange.status === 1" type="primary">已发货</el-tag>
            <el-tag v-else type="success">已完成</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="兑换时间" width="160">
          <template #default="scope">{{ scope.row.exchange.createTime }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="scope">
            <el-button
              v-if="scope.row.exchange.status === 0"
              link type="primary" size="small"
              @click="openShip(scope.row)"
            >发货</el-button>
            <span v-else style="color:#ccc;font-size:12px;">已处理</span>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && orders.length === 0" description="暂无订单" style="margin-top:20px;" />
    </el-card>

    <!-- 发货弹窗 -->
    <el-dialog v-model="shipDialogVisible" title="填写物流信息" width="380px">
      <el-form label-width="80px">
        <el-form-item label="物流单号">
          <el-input v-model="logisticsNo" placeholder="请输入物流单号（选填）" clearable />
        </el-form-item>
        <el-form-item label="收货地址">
          <el-input :value="currentRow?.exchange?.receiverAddress" readonly style="color:#64748b;" />
        </el-form-item>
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

const orders = ref([])
const loading = ref(false)
const activeStatus = ref(null)
const shipDialogVisible = ref(false)
const logisticsNo = ref('')
const shipping = ref(false)
const currentRow = ref(null)

const fetchOrders = async () => {
  loading.value = true
  try {
    const params = activeStatus.value !== null ? { status: activeStatus.value } : {}
    const res = await axios.get('/api/points/exchangeOrders', { params })
    if (res.data.code === 200) orders.value = res.data.data
    else ElMessage.error(res.data.msg)
  } catch { ElMessage.error('加载失败') }
  finally { loading.value = false }
}

const openShip = (row) => {
  currentRow.value = row
  logisticsNo.value = ''
  shipDialogVisible.value = true
}

const submitShip = async () => {
  shipping.value = true
  try {
    const params = { exchangeId: currentRow.value.exchange.id }
    if (logisticsNo.value.trim()) params.logisticsNo = logisticsNo.value.trim()
    const res = await axios.post('/api/points/ship', null, { params })
    if (res.data.code === 200) {
      ElMessage.success('发货成功')
      shipDialogVisible.value = false
      fetchOrders()
    } else ElMessage.error(res.data.msg)
  } finally { shipping.value = false }
}

onMounted(fetchOrders)
</script>
