<template>
  <div class="disputes-container">
    <el-tabs v-model="activeTab" @tab-change="fetchRefunds">
      <el-tab-pane label="待处理" name="0" />
      <el-tab-pane label="已处理" name="done" />
    </el-tabs>

    <el-table :data="list" style="width:100%" v-loading="loading" border>
      <el-table-column label="申请ID" prop="refund.id" width="70" />
      <el-table-column label="订单号" width="190">
        <template #default="scope">
          <span style="font-size:12px;">{{ scope.row.order?.orderNo }}</span>
        </template>
      </el-table-column>
      <el-table-column label="金额" width="90">
        <template #default="scope">
          <span style="color:#f56c6c;">￥{{ scope.row.order?.totalAmount }}</span>
        </template>
      </el-table-column>
      <el-table-column label="买家" width="90">
        <template #default="scope">{{ scope.row.buyerName }}</template>
      </el-table-column>
      <el-table-column label="退款原因">
        <template #default="scope">{{ scope.row.refund.reason }}</template>
      </el-table-column>
      <el-table-column label="凭证" width="200">
        <template #default="scope">
          <div v-if="scope.row.allEvidences && scope.row.allEvidences.length > 0" style="display:flex;flex-wrap:wrap;gap:4px;">
            <el-image
              v-for="(ev, idx) in scope.row.allEvidences"
              :key="idx"
              :src="ev.url"
              style="width:36px;height:36px;border-radius:4px;cursor:pointer;"
              fit="cover"
              :preview-src-list="scope.row.allEvidences.map(e => e.url)"
              :initial-index="idx"
            >
              <template #error>
                <div style="width:36px;height:36px;background:#f1f5f9;border-radius:4px;" />
              </template>
            </el-image>
            <el-button
              link type="info" size="small"
              style="font-size:11px;"
              @click="viewAllEvidences(scope.row)"
            >全部({{ scope.row.allEvidences.length }})</el-button>
          </div>
          <span v-else style="color:#ccc;font-size:12px;">无凭证</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="scope">
          <el-tag type="warning" v-if="scope.row.refund.status === 0">待处理</el-tag>
          <el-tag type="success" v-else-if="scope.row.refund.status === 1">已通过</el-tag>
          <el-tag type="danger" v-else>已拒绝</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="申请时间" width="155">
        <template #default="scope">{{ scope.row.refund.createTime }}</template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="scope">
          <template v-if="scope.row.refund.status === 0">
            <el-button link type="success" size="small" @click="handleRefund(scope.row.refund.id, 1)">通过</el-button>
            <el-button link type="danger" size="small" @click="handleRefund(scope.row.refund.id, 2)">拒绝</el-button>
            <el-button link type="primary" size="small" @click="contactBuyer(scope.row)">联系买家</el-button>
          </template>
          <span v-else style="color:#ccc;font-size:12px;">已处理</span>
        </template>
      </el-table-column>
    </el-table>

    <!-- 凭证详情弹窗 -->
    <el-dialog v-model="evidenceDialogVisible" title="退款凭证详情" width="560px">
      <div v-if="currentEvidences.length === 0" style="text-align:center;padding:20px;color:#94a3b8;">暂无凭证</div>
      <div v-for="(ev, idx) in currentEvidences" :key="idx" style="margin-bottom:16px;padding:12px;background:#f8fafc;border-radius:8px;">
        <div style="display:flex;gap:12px;align-items:flex-start;">
          <el-image
            :src="ev.url"
            style="width:120px;height:100px;border-radius:6px;flex-shrink:0;"
            fit="cover"
            :preview-src-list="currentEvidences.map(e => e.url)"
            :initial-index="idx"
          />
          <div>
            <div style="font-size:13px;font-weight:500;color:#334155;">{{ ev.note || ('凭证 ' + (idx + 1)) }}</div>
            <div style="font-size:12px;color:#94a3b8;margin-top:4px;">{{ ev.time }}</div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const loading = ref(false)
const activeTab = ref('0')
const list = ref([])
const evidenceDialogVisible = ref(false)
const currentEvidences = ref([])

const fetchRefunds = async () => {
  loading.value = true
  try {
    // 切换到已处理时，传 status: -1
    const params = activeTab.value === 'done' ? { status: -1 } : { status: 0 }
    const res = await axios.get('/api/admin/refunds', { params })
    if (res.data.code === 200) {
      const items = res.data.data
      // 为每条记录加载补充凭证
      for (const item of items) {
        const allEvidences = []
        // 初始凭证（存在 refund.evidenceUrl）
        if (item.refund.evidenceUrl) {
          allEvidences.push({ url: item.refund.evidenceUrl, note: '初始申请凭证', time: item.refund.createTime })
        }
        // 补充凭证（来自 refund_evidence 表）
        try {
          const evRes = await axios.get(`/api/refund/evidences?refundId=${item.refund.id}`)
          if (evRes.data.code === 200) {
            evRes.data.data.forEach(ev => {
              allEvidences.push({ url: ev.evidenceUrl, note: ev.note, time: ev.createTime })
            })
          }
        } catch {}
        item.allEvidences = allEvidences
      }
      list.value = items
    } else ElMessage.error(res.data.msg)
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

const viewAllEvidences = (row) => {
  currentEvidences.value = row.allEvidences || []
  evidenceDialogVisible.value = true
}

// 管理员联系买家：先发一条消息，然后跳转到消息中心打开该会话
const contactBuyer = async (row) => {
  const adminUser = JSON.parse(localStorage.getItem('user') || '{}')
  const buyerId = row.refund.buyerId
  await axios.post('/api/message/send', {
    senderId: adminUser.id,
    receiverId: buyerId,
    content: `您好，关于您的退款申请（订单：${row.order?.orderNo}），请问您方便补充说明情况吗？`,
    msgType: 0
  })
  router.push(`/admin/messages?contactId=${buyerId}&contactName=${row.buyerName}`)
}

onMounted(fetchRefunds)
</script>

<style scoped>
.disputes-container { width: 100%; }
</style>
