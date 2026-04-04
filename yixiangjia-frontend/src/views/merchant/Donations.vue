<template>
  <div class="donations-container">
    <el-card shadow="never">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center;">
          <span>公共捐赠池</span>
          <span style="font-size:13px;color:#94a3b8;">以下为用户提交的公益捐赠物品，商家可认领接收</span>
        </div>
      </template>

      <el-empty v-if="!loading && donationList.length === 0" description="暂无可认领的捐赠物品" />

      <el-row :gutter="20" v-loading="loading">
        <el-col :span="6" v-for="item in donationList" :key="item.id" style="margin-bottom: 20px;">
          <el-card class="item-card" :body-style="{ padding: '0px' }" shadow="hover">
            <el-image :src="item.imageUrl" class="item-img" fit="cover">
              <template #error><div class="img-err">暂无图片</div></template>
            </el-image>
            <div class="item-info">
              <div class="item-tags">
                <el-tag size="small" type="success">公益捐赠</el-tag>
                <el-tag size="small" type="info">{{ item.conditionLevel }}</el-tag>
              </div>
              <h4 class="item-desc" :title="item.description">{{ item.description }}</h4>
              <div v-if="item.destination" style="font-size:12px;color:#67c23a;margin-bottom:8px;">
                期望去向：{{ item.destination }}
              </div>
              <el-button
                type="success" size="small" style="width:100%;"
                :loading="claimingId === item.id"
                @click="claimDonation(item)"
              >认领此物品</el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <!-- 认领确认弹窗 -->
    <el-dialog v-model="claimDialogVisible" title="确认认领" width="400px">
      <p>您即将认领「{{ claimTarget?.category }} - {{ claimTarget?.brand }}」</p>
      <el-form label-width="80px" style="margin-top:12px;">
        <el-form-item label="接收地址">
          <el-input v-model="receiverAddress" type="textarea" placeholder="请填写您的实际接收地址" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="claimDialogVisible = false">取消</el-button>
        <el-button type="success" @click="confirmClaim" :loading="claiming">确认认领</el-button>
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
const donationList = ref([])
const claimingId = ref(null)
const claimDialogVisible = ref(false)
const claimTarget = ref(null)
const receiverAddress = ref(currentUser.address || '')
const claiming = ref(false)

const fetchDonations = async () => {
  loading.value = true
  try {
    const res = await axios.get('/api/product/list', { params: { publishType: 1 } })
    if (res.data.code === 200) donationList.value = res.data.data
  } finally {
    loading.value = false
  }
}

const claimDonation = (item) => {
  if (!currentUser.id) return ElMessage.warning('请先登录')
  claimTarget.value = item
  claimDialogVisible.value = true
}

const confirmClaim = async () => {
  if (!receiverAddress.value) return ElMessage.warning('请填写接收地址')
  claiming.value = true
  try {
    const res = await axios.post('/api/order/create', {
      productId: claimTarget.value.id,
      buyerId: currentUser.id,
      receiverAddress: receiverAddress.value
    })
    if (res.data.code === 200) {
      ElMessage.success('认领成功！请等待捐赠者确认并发货')
      claimDialogVisible.value = false
      fetchDonations()
    } else {
      ElMessage.error(res.data.msg)
    }
  } finally {
    claiming.value = false
  }
}

onMounted(fetchDonations)
</script>

<style scoped>
.donations-container { width: 100%; }
.item-card { cursor: default; }
.item-img { width: 100%; height: 180px; display: block; }
.item-info { padding: 12px; }
.item-tags { display: flex; gap: 6px; margin-bottom: 8px; }
.item-desc { margin: 0 0 8px 0; font-size: 13px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.img-err { display: flex; justify-content: center; align-items: center; width: 100%; height: 100%; background: #f5f7fa; color: #909399; font-size: 12px; }
</style>
