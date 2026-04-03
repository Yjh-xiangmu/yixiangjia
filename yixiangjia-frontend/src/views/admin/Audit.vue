<template>
  <div class="audit-container">
    <h3>商家资质审核</h3>
    <el-table :data="tableData" border style="width: 100%" v-loading="loading">
      <el-table-column prop="id" label="商家ID" width="100" align="center" />
      <el-table-column prop="username" label="申请账号" align="center" />
      <el-table-column prop="createTime" label="注册时间" align="center" />
      <el-table-column label="营业执照/公益资质" align="center">
        <template #default="scope">
          <el-image
              style="width: 80px; height: 80px; border-radius: 4px;"
              :src="scope.row.licenseUrl"
              :preview-src-list="[scope.row.licenseUrl]"
              fit="cover"
              preview-teleported
          >
            <template #error>
              <div class="image-slot">暂无图片</div>
            </template>
          </el-image>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" align="center">
        <template #default="scope">
          <el-button type="success" size="small" @click="handleAudit(scope.row.id, 1)">予以通过</el-button>
          <el-button type="danger" size="small" @click="handleAudit(scope.row.id, -1)">拒绝申请</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const tableData = ref([])
const loading = ref(false)

const fetchPendingMerchants = async () => {
  loading.value = true
  try {
    const res = await axios.get('/api/admin/merchants/pending')
    if (res.data.code === 200) {
      tableData.value = res.data.data
    } else {
      ElMessage.error(res.data.msg || '数据加载失败')
    }
  } catch (error) {
    ElMessage.error('服务器连接异常')
  } finally {
    loading.value = false
  }
}

const handleAudit = (userId, status) => {
  const actionText = status === 1 ? '通过' : '拒绝'
  ElMessageBox.confirm(`确认要${actionText}该商家的入驻申请吗？`, '审核确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: status === 1 ? 'success' : 'warning',
  }).then(async () => {
    try {
      const res = await axios.post('/api/admin/merchants/audit', null, {
        params: { userId, status }
      })
      if (res.data.code === 200) {
        ElMessage.success(`已${actionText}`)
        fetchPendingMerchants() // 操作完成后刷新表格
      } else {
        ElMessage.error(res.data.msg)
      }
    } catch (error) {
      ElMessage.error('网络请求失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchPendingMerchants()
})
</script>

<style scoped>
.audit-container {
  background-color: #ffffff;
  padding: 24px;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}

h3 {
  margin-top: 0;
  margin-bottom: 24px;
  color: #1e293b;
  font-weight: 600;
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
  font-size: 12px;
}
</style>