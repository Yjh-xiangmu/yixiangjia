<template>
  <div class="cart-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的购物车</span>
        </div>
      </template>

      <el-table :data="cartList" style="width: 100%" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column label="商品图片" width="120">
          <template #default="scope">
            <el-image :src="scope.row.productImageUrl" style="width: 60px; height: 60px; border-radius: 4px;" fit="cover"></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="productCategory" label="品类" width="120" />
        <el-table-column prop="productPrice" label="单价(元)" width="120">
          <template #default="scope">
            <span style="color: #f56c6c">￥{{ scope.row.productPrice }}</span>
          </template>
        </el-table-column>
        <el-table-column label="数量" width="120">
          <template #default>
            <span>1</span> </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="scope">
            <el-button link type="danger" @click="removeCart(scope.row.id)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="checkout-bar">
        <div>已选择 <span style="color: #f56c6c; font-weight: bold;">{{ selectedList.length }}</span> 件商品</div>
        <div class="right">
          <span class="total-price">合计：￥{{ totalPrice.toFixed(2) }}</span>
          <el-button type="danger" size="large" :disabled="selectedList.length === 0" @click="checkoutDialogVisible = true">
            去结算
          </el-button>
        </div>
      </div>
    </el-card>

    <el-dialog v-model="checkoutDialogVisible" title="确认订单" width="400px">
      <el-form label-width="80px">
        <el-form-item label="收货地址">
          <el-input v-model="receiverAddress" type="textarea" placeholder="请输入收货地址"></el-input>
        </el-form-item>
        <div style="text-align: right; font-size: 18px; color: red;">
          需支付：￥{{ totalPrice.toFixed(2) }}
        </div>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="checkoutDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitBatchOrder" :loading="paying">确认并模拟支付</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const cartList = ref([])
const selectedList = ref([])
const currentUser = JSON.parse(localStorage.getItem('user') || '{}')

const checkoutDialogVisible = ref(false)
const receiverAddress = ref(currentUser.address || '')
const paying = ref(false)

// 获取购物车列表(假设后端CartController有连表查商品信息的接口)
const fetchCart = async () => {
  if(!currentUser.id) return
  // 这里调用你自己的查购物车接口
  const res = await axios.get(`/api/cart/list?userId=${currentUser.id}`)
  if(res.data.code === 200) {
    cartList.value = res.data.data
  }
}

// 勾选状态变化
const handleSelectionChange = (val) => {
  selectedList.value = val
}

// 计算总价
const totalPrice = computed(() => {
  return selectedList.value.reduce((sum, item) => sum + item.productPrice, 0)
})

// 移除购物车单项
const removeCart = async (cartId) => {
  await ElMessageBox.confirm('确定要移除该商品吗?', '提示', { type: 'warning' })
  const res = await axios.delete(`/api/cart/${cartId}`)
  if(res.data.code === 200) {
    ElMessage.success('移除成功')
    fetchCart()
  }
}

// 提交批量订单
const submitBatchOrder = async () => {
  if(!receiverAddress.value) return ElMessage.warning('请填写收货地址')
  paying.value = true

  const cartIds = selectedList.value.map(item => item.id)

  setTimeout(async () => {
    const res = await axios.post('/api/order/create', {
      cartIds: cartIds,
      buyerId: currentUser.id,
      receiverAddress: receiverAddress.value
    })
    paying.value = false
    if(res.data.code === 200) {
      ElMessage.success('支付成功，商品已买下！')
      checkoutDialogVisible.value = false
      router.push('/profile')
    } else {
      ElMessage.error(res.data.msg)
    }
  }, 1000)
}

onMounted(() => {
  fetchCart()
})
</script>

<style scoped>
.cart-container { padding: 20px; max-width: 1000px; margin: 0 auto; }
.checkout-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding: 15px 20px;
  background-color: #f8f9fa;
  border-radius: 4px;
}
.right { display: flex; align-items: center; }
.total-price { font-size: 20px; color: #f56c6c; font-weight: bold; margin-right: 20px; }
</style>