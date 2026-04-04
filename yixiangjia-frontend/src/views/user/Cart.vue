<template>
  <div class="cart-container">
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <!-- ===== 购物车 Tab ===== -->
      <el-tab-pane label="我的购物车" name="cart">
        <el-card shadow="never">
          <el-table :data="cartList" style="width: 100%" @selection-change="handleSelectionChange" v-loading="cartLoading">
            <el-table-column type="selection" width="55" />
            <el-table-column label="商品图片" width="120">
              <template #default="scope">
                <el-image :src="scope.row.productImageUrl" style="width: 60px; height: 60px; border-radius: 4px;" fit="cover">
                  <template #error><div class="img-err">无图</div></template>
                </el-image>
              </template>
            </el-table-column>
            <el-table-column prop="productCategory" label="品类" width="120" />
            <el-table-column prop="productPrice" label="单价(元)" width="120">
              <template #default="scope">
                <span style="color: #f56c6c">￥{{ scope.row.productPrice }}</span>
              </template>
            </el-table-column>
            <el-table-column label="数量" width="80">
              <template #default><span>1</span></template>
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
      </el-tab-pane>

      <!-- ===== 收藏 Tab ===== -->
      <el-tab-pane label="我的收藏" name="favorite">
        <el-card shadow="never">
          <el-empty v-if="!favoriteLoading && favoriteList.length === 0" description="暂无收藏商品" />
          <div class="fav-grid" v-loading="favoriteLoading">
            <el-row :gutter="20">
              <el-col :span="6" v-for="item in favoriteList" :key="item.favoriteId" style="margin-bottom: 20px;">
                <el-card class="fav-card" :body-style="{ padding: '0px' }" shadow="hover">
                  <el-image :src="item.product.imageUrl" class="fav-image" fit="cover">
                    <template #error><div class="img-err">暂无图片</div></template>
                  </el-image>
                  <div class="fav-info">
                    <div class="fav-tags">
                      <el-tag size="small" :type="item.product.publishType === 0 ? 'warning' : 'success'">
                        {{ item.product.publishType === 0 ? '二手售卖' : '公益捐赠' }}
                      </el-tag>
                      <el-tag size="small" type="info">{{ item.product.conditionLevel }}</el-tag>
                    </div>
                    <h4 class="fav-desc" :title="item.product.description">{{ item.product.description }}</h4>
                    <div class="fav-bottom">
                      <span class="fav-price" v-if="item.product.publishType === 0">￥{{ item.product.price }}</span>
                      <span class="fav-donation" v-else>公益项目</span>
                      <div class="fav-actions">
                        <el-button type="primary" link size="small" @click="goDetail(item.product.id)">查看</el-button>
                        <el-button type="danger" link size="small" @click="cancelFavorite(item.product.id, item.favoriteId)">取消收藏</el-button>
                      </div>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 结算弹窗 -->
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
const currentUser = JSON.parse(localStorage.getItem('user') || '{}')

// ===== 购物车 =====
const activeTab = ref('cart')
const cartList = ref([])
const cartLoading = ref(false)
const selectedList = ref([])
const checkoutDialogVisible = ref(false)
const receiverAddress = ref(currentUser.address || '')
const paying = ref(false)

const fetchCart = async () => {
  if (!currentUser.id) return
  cartLoading.value = true
  try {
    const res = await axios.get(`/api/cart/list?userId=${currentUser.id}`)
    if (res.data.code === 200) {
      cartList.value = res.data.data
    }
  } finally {
    cartLoading.value = false
  }
}

const handleSelectionChange = (val) => {
  selectedList.value = val
}

const totalPrice = computed(() => {
  return selectedList.value.reduce((sum, item) => sum + item.productPrice, 0)
})

const removeCart = async (cartId) => {
  await ElMessageBox.confirm('确定要移除该商品吗?', '提示', { type: 'warning' })
  const res = await axios.delete(`/api/cart/${cartId}`)
  if (res.data.code === 200) {
    ElMessage.success('移除成功')
    fetchCart()
  }
}

const submitBatchOrder = async () => {
  if (!receiverAddress.value) return ElMessage.warning('请填写收货地址')
  paying.value = true
  const cartIds = selectedList.value.map(item => item.id)

  setTimeout(async () => {
    try {
      const res = await axios.post('/api/order/create', {
        cartIds: cartIds,
        buyerId: currentUser.id,
        receiverAddress: receiverAddress.value
      })
      if (res.data.code === 200) {
        ElMessage.success('支付成功，商品已买下！')
        checkoutDialogVisible.value = false
        fetchCart()
        router.push('/user/orders')
      } else {
        ElMessage.error(res.data.msg)
      }
    } finally {
      paying.value = false
    }
  }, 1000)
}

// ===== 收藏 =====
const favoriteList = ref([])
const favoriteLoading = ref(false)

const fetchFavorites = async () => {
  if (!currentUser.id) return
  favoriteLoading.value = true
  try {
    const res = await axios.get(`/api/favorite/list?userId=${currentUser.id}`)
    if (res.data.code === 200) {
      favoriteList.value = res.data.data
    } else {
      ElMessage.error(res.data.msg || '收藏列表获取失败')
    }
  } catch {
    ElMessage.error('服务器连接异常')
  } finally {
    favoriteLoading.value = false
  }
}

const cancelFavorite = async (productId) => {
  const res = await axios.post('/api/favorite/toggle', {
    userId: currentUser.id,
    productId: productId
  })
  if (res.data.code === 200) {
    ElMessage.success('已取消收藏')
    fetchFavorites()
  }
}

const goDetail = (productId) => {
  router.push(`/user/product/${productId}`)
}

const handleTabChange = (tab) => {
  if (tab === 'favorite') {
    fetchFavorites()
  }
}

onMounted(() => {
  fetchCart()
})
</script>

<style scoped>
.cart-container { width: 100%; }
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
.img-err {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
  font-size: 12px;
}
.fav-grid { margin-top: 10px; }
.fav-image { width: 100%; height: 200px; display: block; }
.fav-info { padding: 12px; }
.fav-tags { display: flex; gap: 6px; margin-bottom: 8px; }
.fav-desc {
  margin: 0 0 10px 0;
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.fav-bottom { display: flex; justify-content: space-between; align-items: center; }
.fav-price { color: #f56c6c; font-weight: bold; font-size: 16px; }
.fav-donation { color: #67c23a; font-weight: bold; font-size: 14px; }
.fav-actions { display: flex; gap: 4px; }
</style>
