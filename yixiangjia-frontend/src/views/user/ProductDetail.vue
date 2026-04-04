<template>
  <div class="product-detail-container">
    <el-card v-if="product">
      <el-row :gutter="40">
        <el-col :span="10">
          <el-image :src="product.imageUrl" style="width: 100%; border-radius: 8px;" fit="cover"></el-image>
        </el-col>
        <el-col :span="14">
          <h2>{{ product.category }} - {{ product.brand }}</h2>
          <div class="tags">
            <el-tag>{{ product.conditionLevel }}</el-tag>
            <el-tag :type="product.publishType === 0 ? 'primary' : 'success'" style="margin-left: 10px;">
              {{ product.publishType === 0 ? '二手交易' : '公益捐赠' }}
            </el-tag>
          </div>
          <h1 class="price" v-if="product.publishType === 0">￥{{ product.price }}</h1>
          <h1 class="price" v-else>免费捐赠</h1>

          <div class="desc">
            <p><strong>物品描述：</strong></p>
            <p>{{ product.description }}</p>
          </div>

          <div class="actions" style="margin-top: 40px;">
            <el-button type="warning" size="large" @click="addToCart" :disabled="product.status !== 0">加入购物车</el-button>
            <el-button type="danger" size="large" @click="directBuy" :disabled="product.status !== 0">立即购买</el-button>
            <el-button size="large" @click="toggleFavorite">
              <el-icon :color="isFavorite ? '#f56c6c' : ''"><StarFilled v-if="isFavorite" /><Star v-else /></el-icon>
              {{ isFavorite ? '已收藏' : '收藏' }}
            </el-button>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-dialog v-model="buyDialogVisible" title="确认订单" width="400px">
      <el-form label-width="80px">
        <el-form-item label="收货地址">
          <el-input v-model="receiverAddress" type="textarea" placeholder="请输入收货地址"></el-input>
        </el-form-item>
        <div style="text-align: right; font-size: 18px; color: red;">
          总计：￥{{ product?.price }}
        </div>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="buyDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitDirectOrder" :loading="paying">模拟支付</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Star, StarFilled } from '@element-plus/icons-vue'
import axios from 'axios'

const route = useRoute()
const router = useRouter()
const product = ref(null)
const isFavorite = ref(false)
const currentUser = JSON.parse(localStorage.getItem('user') || '{}')

const buyDialogVisible = ref(false)
const receiverAddress = ref(currentUser.address || '')
const paying = ref(false)

// 修复点：使用 route.params.id 而不是 query
const productId = route.params.id

// 获取商品详情
const fetchDetail = async () => {
  const res = await axios.get(`/api/product/${productId}`)
  if(res.data.code === 200) {
    product.value = res.data.data
  }
}

// 检查收藏状态
const checkFavorite = async () => {
  if(!currentUser.id) return
  const res = await axios.get(`/api/favorite/check?userId=${currentUser.id}&productId=${productId}`)
  if(res.data.code === 200) {
    isFavorite.value = res.data.data
  }
}

// 切换收藏
const toggleFavorite = async () => {
  if(!currentUser.id) return ElMessage.warning('请先登录')
  const res = await axios.post('/api/favorite/toggle', {
    userId: currentUser.id,
    productId: product.value.id
  })
  if(res.data.code === 200) {
    ElMessage.success(res.data.data)
    isFavorite.value = !isFavorite.value
  }
}

// 加入购物车
const addToCart = async () => {
  if(!currentUser.id) return ElMessage.warning('请先登录')
  try {
    const res = await axios.post('/api/cart/add', {
      userId: currentUser.id,
      productId: product.value.id
    })
    if(res.data.code === 200) {
      ElMessage.success('已加入购物车')
    } else {
      ElMessage.error(res.data.msg)
    }
  } catch (error) {
    ElMessage.error('请求失败')
  }
}

// 直接购买唤起弹窗
const directBuy = () => {
  if(!currentUser.id) return ElMessage.warning('请先登录')
  if (product.value.userId === currentUser.id) {
    return ElMessage.warning('不能购买自己发布的闲置哦')
  }
  buyDialogVisible.value = true
}

// 提交直接购买订单
const submitDirectOrder = async () => {
  if(!receiverAddress.value) return ElMessage.warning('请填写收货地址')
  paying.value = true

  const res = await axios.post('/api/order/create', {
    productId: product.value.id,
    buyerId: currentUser.id,
    receiverAddress: receiverAddress.value
  })
  paying.value = false
  if(res.data.code === 200) {
    ElMessage.success('支付成功！')
    buyDialogVisible.value = false
    router.push('/user/orders')
  } else {
    ElMessage.error(res.data.msg)
  }
}

onMounted(() => {
  fetchDetail()
  checkFavorite()
})
</script>

<style scoped>
.product-detail-container { padding: 20px; max-width: 1000px; margin: 0 auto; }
.price { color: #f56c6c; font-size: 28px; }
.desc { margin-top: 20px; color: #666; line-height: 1.6; }
</style>