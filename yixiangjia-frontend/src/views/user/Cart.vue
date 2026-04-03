<template>
  <div class="cart-container">
    <el-card class="box-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>我的购物车</span>
        </div>
      </template>

      <el-table
          :data="cartData"
          style="width: 100%"
          @selection-change="handleSelectionChange"
          v-loading="loading">
        <el-table-column type="selection" width="55" />
        <el-table-column label="物品信息" width="400">
          <template #default="scope">
            <div class="product-info">
              <el-image :src="scope.row.imageUrl" class="product-img" fit="cover" />
              <div class="product-desc">
                <el-tag size="small" :type="scope.row.publishType === 0 ? 'warning' : 'success'" style="margin-bottom: 5px;">
                  {{ scope.row.publishType === 0 ? '二手售卖' : '公益项目' }}
                </el-tag>
                <div class="desc-text">{{ scope.row.description }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="单价" align="center">
          <template #default="scope">
            <span v-if="scope.row.publishType === 0" class="price">￥{{ scope.row.price }}</span>
            <span v-else class="donation-text">无偿捐赠</span>
          </template>
        </el-table-column>
        <el-table-column label="数量" align="center" width="180">
          <template #default="scope">
            <el-input-number v-model="scope.row.quantity" :min="1" size="small" />
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center">
          <template #default="scope">
            <el-button type="danger" link @click="removeCartItem(scope.row.id)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="checkout-bar">
        <div class="total-info">
          已选 <span class="highlight">{{ selectedItems.length }}</span> 件物品，
          合计金额：<span class="total-price">￥{{ totalPrice.toFixed(2) }}</span>
        </div>
        <el-button type="primary" size="large" :disabled="selectedItems.length === 0" @click="handleCheckout">
          提交订单并结算
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const cartData = ref([])
const selectedItems = ref([])
const currentUserId = 1 // 测试阶段固定，后续替换为真实登录ID

const fetchCartData = async () => {
  loading.value = true
  try {
    const res = await axios.get('/api/cart/list', { params: { userId: currentUserId } })
    if (res.data.code === 200) {
      cartData.value = res.data.data
    }
  } catch (error) {
    ElMessage.error('获取购物车失败')
  } finally {
    loading.value = false
  }
}

const handleSelectionChange = (val) => {
  selectedItems.value = val
}

const totalPrice = computed(() => {
  return selectedItems.value.reduce((sum, item) => {
    const price = item.publishType === 0 ? item.price : 0
    return sum + price * item.quantity
  }, 0)
})

const removeCartItem = (id) => {
  ElMessageBox.confirm('确定要将该物品移出购物车吗？', '提示', { type: 'warning' }).then(async () => {
    try {
      const res = await axios.delete(`/api/cart/remove/${id}`)
      if (res.data.code === 200) {
        ElMessage.success('移除成功')
        fetchCartData()
      }
    } catch (error) {
      ElMessage.error('请求失败')
    }
  }).catch(() => {})
}

const handleCheckout = () => {
  ElMessage.success('跳转至模拟支付及订单生成页')
  // 待实现：下单与模拟支付逻辑
}

onMounted(() => {
  fetchCartData()
})
</script>

<style scoped>
.cart-container { padding: 20px; }
.card-header { font-weight: bold; font-size: 16px; }
.product-info { display: flex; gap: 15px; align-items: center; }
.product-img { width: 80px; height: 80px; border-radius: 6px; }
.product-desc { display: flex; flex-direction: column; justify-content: center; }
.desc-text { font-size: 13px; color: #606266; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.price { color: #f56c6c; font-weight: bold; }
.donation-text { color: #67c23a; font-size: 13px; }
.checkout-bar { margin-top: 20px; padding: 15px 20px; background-color: #f8f9fa; display: flex; justify-content: space-between; align-items: center; border-radius: 6px; }
.total-info { font-size: 14px; color: #606266; }
.highlight { color: #409EFF; font-weight: bold; margin: 0 4px; }
.total-price { color: #f56c6c; font-size: 22px; font-weight: bold; }
</style>