<template>
  <div class="donation-container">
    <el-card shadow="never">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center;">
          <span>捐赠公示</span>
          <el-radio-group v-model="statusFilter" @change="fetchDonations" size="small">
            <el-radio-button :value="null">全部</el-radio-button>
            <el-radio-button :value="0">待处理</el-radio-button>
            <el-radio-button :value="1">已转交</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <el-empty v-if="!loading && donationList.length === 0" description="暂无捐赠记录" />

      <el-row :gutter="20" v-loading="loading">
        <el-col :span="8" v-for="item in donationList" :key="item.product.id" style="margin-bottom:20px;">
          <el-card shadow="hover" :body-style="{ padding: '0px' }">
            <el-image :src="item.product.imageUrl" style="width:100%;height:180px;" fit="cover">
              <template #error>
                <div style="height:180px;background:#f5f7fa;display:flex;align-items:center;justify-content:center;color:#999;">暂无图片</div>
              </template>
            </el-image>
            <div style="padding:14px;">
              <div style="display:flex;gap:6px;margin-bottom:8px;">
                <el-tag size="small" type="success">公益捐赠</el-tag>
                <el-tag size="small" type="info">{{ item.product.conditionLevel }}</el-tag>
                <el-tag size="small" :type="item.product.status === 0 ? 'warning' : 'success'">
                  {{ item.product.status === 0 ? '待处理' : '已转交' }}
                </el-tag>
              </div>
              <h4 style="margin:0 0 6px;font-size:14px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;">
                {{ item.product.category }} - {{ item.product.brand }}
              </h4>
              <p style="margin:0 0 6px;font-size:13px;color:#64748b;">
                捐赠者：{{ item.donorName }}
              </p>
              <div v-if="item.product.destination" style="font-size:13px;color:#10b981;font-weight:500;">
                <el-icon><Location /></el-icon>
                去向：{{ item.product.destination }}
              </div>
              <div v-else style="font-size:13px;color:#94a3b8;">
                去向：管理员分配中...
              </div>
              <p style="margin:6px 0 0;font-size:12px;color:#94a3b8;">{{ item.product.createTime }}</p>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Location } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const donationList = ref([])
const statusFilter = ref(null)

const fetchDonations = async () => {
  loading.value = true
  try {
    const params = {}
    if (statusFilter.value !== null) params.status = statusFilter.value
    const res = await axios.get('/api/admin/donations', { params })
    if (res.data.code === 200) donationList.value = res.data.data
    else ElMessage.error(res.data.msg)
  } catch { ElMessage.error('加载失败') }
  finally { loading.value = false }
}

onMounted(fetchDonations)
</script>

<style scoped>
.donation-container { width: 100%; }
</style>
