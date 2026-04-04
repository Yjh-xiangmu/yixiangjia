<template>
  <div class="points-container">
    <!-- 积分信息栏 -->
    <el-card style="margin-bottom:16px;" body-style="padding:16px 20px;">
      <div style="display:flex;align-items:center;gap:16px;">
        <el-avatar size="44" style="background:#f59e0b;font-size:18px;">{{ currentUser.username?.[0] }}</el-avatar>
        <div>
          <div style="font-weight:bold;font-size:15px;color:#334155;">{{ currentUser.username }}</div>
          <div style="margin-top:4px;">
            <span style="color:#94a3b8;font-size:13px;">当前积分：</span>
            <span style="color:#f59e0b;font-size:20px;font-weight:bold;">{{ currentUser.points || 0 }}</span>
            <span style="color:#94a3b8;font-size:12px;margin-left:6px;">分</span>
          </div>
          <div style="color:#94a3b8;font-size:12px;margin-top:2px;">完成交易或捐赠可获得积分</div>
        </div>
      </div>
    </el-card>

    <el-tabs v-model="activeTab" @tab-change="onTabChange">
      <!-- 积分商城 -->
      <el-tab-pane label="积分商城" name="shop">
        <div v-loading="loadingGoods">
          <el-row :gutter="16" style="margin-top:12px;">
            <el-col :span="6" v-for="goods in goodsList" :key="goods.id" style="margin-bottom:16px;">
              <el-card shadow="hover" class="goods-card">
                <el-image
                  :src="goods.imageUrl || 'https://via.placeholder.com/200x160?text=商品'"
                  style="width:100%;height:160px;border-radius:4px;"
                  fit="cover"
                  :preview-src-list="goods.imageUrl ? [goods.imageUrl] : []"
                />
                <div style="padding:10px 0 0;">
                  <div style="font-weight:bold;font-size:14px;color:#1e293b;margin-bottom:4px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;">{{ goods.name }}</div>
                  <div style="color:#f59e0b;font-weight:bold;font-size:16px;margin-bottom:2px;">{{ goods.requiredPoints }} 积分</div>
                  <div style="color:#94a3b8;font-size:12px;margin-bottom:10px;">库存：{{ goods.stock }}</div>
                  <el-button
                    type="primary"
                    size="small"
                    style="width:100%;"
                    :disabled="(currentUser.points || 0) < goods.requiredPoints"
                    @click="openExchange(goods)"
                  >
                    {{ (currentUser.points || 0) < goods.requiredPoints ? '积分不足' : '立即兑换' }}
                  </el-button>
                </div>
              </el-card>
            </el-col>
          </el-row>
          <el-empty v-if="!loadingGoods && goodsList.length === 0" description="暂无可兑换商品，敬请期待" style="margin-top:40px;" />
        </div>
      </el-tab-pane>

      <!-- 我的兑换记录 -->
      <el-tab-pane label="我的兑换记录" name="records">
        <el-table :data="myExchanges" style="width:100%;margin-top:12px;" v-loading="loadingRecords" border>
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
          <el-table-column label="状态" width="100">
            <template #default="scope">
              <el-tag v-if="scope.row.exchange.status === 0" type="warning">待发货</el-tag>
              <el-tag v-else-if="scope.row.exchange.status === 1" type="primary">已发货</el-tag>
              <el-tag v-else type="success">已完成</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="兑换时间" width="160">
            <template #default="scope">{{ scope.row.exchange.createTime }}</template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="scope">
              <el-button
                  v-if="scope.row.exchange.status === 1"
                  type="success"
                  size="small"
                  @click="handleReceive(scope.row.exchange.id)"
              >
                确认收货
              </el-button>
              <span v-else style="color:#ccc;font-size:12px;">无可用操作</span>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="!loadingRecords && myExchanges.length === 0" description="暂无兑换记录" style="margin-top:40px;" />
      </el-tab-pane>
    </el-tabs>

    <!-- 兑换确认弹窗 -->
    <el-dialog v-model="exchangeDialogVisible" title="确认兑换" width="420px">
      <div v-if="selectedGoods">
        <div style="display:flex;align-items:center;gap:16px;margin-bottom:16px;padding:12px;background:#fffbeb;border-radius:8px;">
          <el-image
            :src="selectedGoods.imageUrl || 'https://via.placeholder.com/60x60?text=商品'"
            style="width:64px;height:64px;border-radius:6px;flex-shrink:0;"
            fit="cover"
          />
          <div>
            <div style="font-weight:bold;font-size:15px;color:#1e293b;">{{ selectedGoods.name }}</div>
            <div style="color:#f59e0b;font-weight:bold;margin-top:4px;">需消耗：{{ selectedGoods.requiredPoints }} 积分</div>
            <div style="color:#94a3b8;font-size:12px;margin-top:2px;">
              当前积分 {{ currentUser.points }} → 兑换后 {{ (currentUser.points || 0) - selectedGoods.requiredPoints }}
            </div>
          </div>
        </div>
        <el-form label-width="80px">
          <el-form-item label="收货地址">
            <el-input v-model="exchangeAddress" type="textarea" :rows="2" placeholder="请输入收货地址（必填）" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="exchangeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitExchange" :loading="exchanging">确认兑换</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const currentUser = ref(JSON.parse(localStorage.getItem('user') || '{}'))
const goodsList = ref([])
const myExchanges = ref([])
const activeTab = ref('shop')
const loadingGoods = ref(false)
const loadingRecords = ref(false)
const exchangeDialogVisible = ref(false)
const selectedGoods = ref(null)
const exchangeAddress = ref('')
const exchanging = ref(false)

const fetchGoods = async () => {
  loadingGoods.value = true
  try {
    const res = await axios.get('/api/points/goods')
    if (res.data.code === 200) goodsList.value = res.data.data
  } finally { loadingGoods.value = false }
}

const fetchMyExchanges = async () => {
  if (!currentUser.value.id) return
  loadingRecords.value = true
  try {
    const res = await axios.get(`/api/points/myExchanges?userId=${currentUser.value.id}`)
    if (res.data.code === 200) myExchanges.value = res.data.data
  } finally { loadingRecords.value = false }
}

const onTabChange = (tab) => {
  if (tab === 'records') fetchMyExchanges()
}

const openExchange = (goods) => {
  selectedGoods.value = goods
  exchangeAddress.value = currentUser.value.address || ''
  exchangeDialogVisible.value = true
}

const submitExchange = async () => {
  if (!exchangeAddress.value.trim()) return ElMessage.warning('请填写收货地址')
  exchanging.value = true
  try {
    const res = await axios.post('/api/points/exchange', null, {
      params: {
        userId: currentUser.value.id,
        goodsId: selectedGoods.value.id,
        receiverAddress: exchangeAddress.value
      }
    })
    if (res.data.code === 200) {
      ElMessage.success(res.data.data)
      exchangeDialogVisible.value = false
      // 刷新用户积分
      const userRes = await axios.get(`/api/user/info?id=${currentUser.value.id}`)
      if (userRes.data.code === 200) {
        currentUser.value = userRes.data.data
        localStorage.setItem('user', JSON.stringify(userRes.data.data))
      }
      fetchGoods()
    } else {
      ElMessage.error(res.data.data || res.data.msg)
    }
  } finally { exchanging.value = false }
}
// 添加确认收货的方法
const handleReceive = async (exchangeId) => {
  try {
    const formData = new FormData()
    formData.append('exchangeId', exchangeId)

    const res = await axios.post('/api/points/receive', formData)

    if (res.data.code === 200) {
      ElMessage.success('确认收货成功')
      // 刷新当前的兑换记录列表
      fetchMyExchanges()
    } else {
      ElMessage.error(res.data.data || res.data.msg || '操作失败')
    }
  } catch (error) {
    ElMessage.error('网络请求失败')
  }
}
onMounted(fetchGoods)
</script>

<style scoped>
.points-container { width: 100%; }
.goods-card { cursor: default; }
</style>
