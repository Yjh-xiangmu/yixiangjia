<template>
  <div class="projects-container">
    <el-tabs v-model="activeTab" @tab-change="fetchDonations">
      <el-tab-pane label="待处理捐赠" name="pending" />
      <el-tab-pane label="已转交记录" name="done" />
    </el-tabs>

    <el-table :data="list" style="width:100%" v-loading="loading" border>
      <el-table-column label="图片" width="70">
        <template #default="scope">
          <el-image :src="scope.row.product.imageUrl" style="width:45px;height:45px;border-radius:4px;" fit="cover">
            <template #error><div style="width:45px;height:45px;background:#f5f7fa;display:flex;align-items:center;justify-content:center;font-size:11px;color:#999;">无</div></template>
          </el-image>
        </template>
      </el-table-column>
      <el-table-column label="品类/品牌" width="130">
        <template #default="scope">
          {{ scope.row.product.category }} / {{ scope.row.product.brand }}
        </template>
      </el-table-column>
      <el-table-column label="新旧程度" width="110">
        <template #default="scope">{{ scope.row.product.conditionLevel }}</template>
      </el-table-column>
      <el-table-column label="捐赠者" width="100">
        <template #default="scope">{{ scope.row.donorName }}</template>
      </el-table-column>
      <el-table-column label="期望去向">
        <template #default="scope">
          <span style="color:#64748b;">{{ scope.row.product.destination || '未填写' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="实际去向/操作" width="240">
        <template #default="scope">
          <!-- 待处理：填写实际去向 -->
          <template v-if="scope.row.product.status === 0">
            <div style="display:flex;gap:8px;align-items:center;">
              <el-input
                v-model="destinationInputs[scope.row.product.id]"
                size="small"
                placeholder="填写实际去向"
                style="flex:1;"
              />
              <el-button
                type="success" size="small"
                :loading="processingId === scope.row.product.id"
                @click="processDonation(scope.row.product.id)"
              >确认</el-button>
            </div>
          </template>
          <!-- 已处理 -->
          <template v-else>
            <el-tag type="success" size="small">{{ scope.row.product.destination }}</el-tag>
          </template>
        </template>
      </el-table-column>
      <el-table-column prop="product.createTime" label="发布时间" width="160">
        <template #default="scope">{{ scope.row.product.createTime }}</template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const activeTab = ref('pending')
const list = ref([])
const destinationInputs = reactive({})
const processingId = ref(null)

const fetchDonations = async () => {
  loading.value = true
  try {
    const status = activeTab.value === 'pending' ? 0 : 1
    const res = await axios.get('/api/admin/donations', { params: { status } })
    if (res.data.code === 200) {
      list.value = res.data.data
      // 初始化输入框，默认填入期望去向
      list.value.forEach(item => {
        if (!destinationInputs[item.product.id]) {
          destinationInputs[item.product.id] = item.product.destination || ''
        }
      })
    } else ElMessage.error(res.data.msg)
  } catch { ElMessage.error('加载失败') }
  finally { loading.value = false }
}

const processDonation = async (productId) => {
  const dest = destinationInputs[productId]
  if (!dest || !dest.trim()) return ElMessage.warning('请填写实际去向')
  processingId.value = productId
  try {
    const res = await axios.post(`/api/admin/donations/${productId}/process`, null, {
      params: { destination: dest.trim() }
    })
    if (res.data.code === 200) {
      ElMessage.success('已处理，捐赠去向已公示')
      fetchDonations()
    } else ElMessage.error(res.data.msg)
  } finally { processingId.value = null }
}

onMounted(fetchDonations)
</script>

<style scoped>
.projects-container { width: 100%; }
</style>
