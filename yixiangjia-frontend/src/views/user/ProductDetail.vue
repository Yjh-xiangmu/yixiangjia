<template>
  <div class="product-detail-container">
    <el-card v-if="product">
      <el-row :gutter="40">
        <el-col :span="10">
          <el-image :src="product.imageUrl" style="width: 100%; border-radius: 8px;" fit="cover"></el-image>
        </el-col>
        <el-col :span="14">
          <!-- 发布者信息 -->
          <div class="seller-info" v-if="seller">
            <el-avatar size="small" src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" />
            <span class="seller-name">{{ seller.username }}</span>
            <el-tag size="small" type="info" style="margin-left:6px;">
              {{ seller.role === 1 ? '认证商家' : '个人用户' }}
            </el-tag>
          </div>

          <h2 style="margin-top:12px;">{{ product.category }} - {{ product.brand }}</h2>
          <div class="tags">
            <el-tag>{{ product.conditionLevel }}</el-tag>
            <el-tag :type="product.publishType === 0 ? 'primary' : 'success'" style="margin-left: 10px;">
              {{ product.publishType === 0 ? '二手交易' : '公益捐赠' }}
            </el-tag>
          </div>

          <h1 class="price" v-if="product.publishType === 0">￥{{ product.price }}</h1>
          <h1 class="price donation-price" v-else>免费捐赠</h1>

          <div class="desc">
            <p><strong>物品描述：</strong></p>
            <p>{{ product.description }}</p>
            <p v-if="product.destination && product.publishType === 1">
              <strong>期望去向：</strong>{{ product.destination }}
            </p>
          </div>

          <!-- 二手交易操作 -->
          <div class="actions" v-if="product.publishType === 0" style="margin-top: 32px;">
            <el-button type="warning" size="large" @click="addToCart" :disabled="product.status !== 0">加入购物车</el-button>
            <el-button type="danger" size="large" @click="directBuy" :disabled="product.status !== 0">立即购买</el-button>
            <el-button size="large" @click="toggleFavorite">
              <el-icon :color="isFavorite ? '#f56c6c' : ''">
                <StarFilled v-if="isFavorite" /><Star v-else />
              </el-icon>
              {{ isFavorite ? '已收藏' : '收藏' }}
            </el-button>
            <el-button size="large" type="info" plain @click="contactSeller" v-if="seller && seller.id !== currentUser.id">
              咨询卖家
            </el-button>
          </div>

          <!-- 公益捐赠操作（仅供查看，去向由管理员处理） -->
          <div v-else style="margin-top: 32px;">
            <el-alert
              v-if="product.status === 0"
              title="此物品为公益捐赠，管理员将负责统一分配去向"
              type="info" :closable="false" show-icon
            />
            <el-alert
              v-else
              :title="'此捐赠物品已处理' + (product.destination ? '，去向：' + product.destination : '')"
              type="success" :closable="false" show-icon
            />
            <div style="margin-top:12px;display:flex;gap:12px;">
              <el-button size="large" @click="toggleFavorite">
                <el-icon :color="isFavorite ? '#f56c6c' : ''">
                  <StarFilled v-if="isFavorite" /><Star v-else />
                </el-icon>
                {{ isFavorite ? '已收藏' : '收藏' }}
              </el-button>
              <el-button size="large" type="info" plain @click="contactSeller" v-if="seller && seller.id !== currentUser.id">
                咨询发布者
              </el-button>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 卖家历史评价 -->
    <el-card style="margin-top:20px;" v-if="product && product.publishType === 0">
      <template #header>
        <span>卖家往期评价（{{ sellerReviews.length }} 条）</span>
      </template>
      <el-empty v-if="sellerReviews.length === 0" description="该卖家暂无历史评价" :image-size="60" />
      <div v-for="review in sellerReviews" :key="review.id" class="review-item">
        <div class="review-header">
          <el-rate v-model="review.score" disabled show-score text-color="#ff9900" size="small" />
          <span class="review-time">{{ review.createTime }}</span>
        </div>
        <div class="review-content">{{ review.content }}</div>
      </div>
    </el-card>

    <!-- 二手购买弹窗 -->
    <el-dialog v-model="buyDialogVisible" title="确认订单" width="400px">
      <el-form label-width="80px">
        <el-form-item label="收货地址">
          <el-input v-model="receiverAddress" type="textarea" placeholder="请输入收货地址"></el-input>
        </el-form-item>
        <div style="text-align: right; font-size: 18px; color: red;">总计：￥{{ product?.price }}</div>
      </el-form>
      <template #footer>
        <el-button @click="buyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitDirectOrder" :loading="paying">模拟支付</el-button>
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
const seller = ref(null)
const sellerReviews = ref([])
const isFavorite = ref(false)
const currentUser = JSON.parse(localStorage.getItem('user') || '{}')
const buyDialogVisible = ref(false)
const receiverAddress = ref(currentUser.address || '')
const paying = ref(false)
const productId = route.params.id

const fetchDetail = async () => {
  const res = await axios.get(`/api/product/${productId}`)
  if (res.data.code === 200) {
    product.value = res.data.data
    // 加载卖家信息和历史评价
    if (product.value.userId) {
      const [sellerRes, reviewRes] = await Promise.all([
        axios.get(`/api/user/info?id=${product.value.userId}`),
        axios.get(`/api/review/bySeller?sellerId=${product.value.userId}`)
      ])
      if (sellerRes.data.code === 200) seller.value = sellerRes.data.data
      if (reviewRes.data.code === 200) sellerReviews.value = reviewRes.data.data
    }
  }
}

const checkFavorite = async () => {
  if (!currentUser.id) return
  const res = await axios.get(`/api/favorite/check?userId=${currentUser.id}&productId=${productId}`)
  if (res.data.code === 200) isFavorite.value = res.data.data
}

const toggleFavorite = async () => {
  if (!currentUser.id) return ElMessage.warning('请先登录')
  const res = await axios.post('/api/favorite/toggle', { userId: currentUser.id, productId: product.value.id })
  if (res.data.code === 200) {
    ElMessage.success(res.data.data)
    isFavorite.value = !isFavorite.value
  }
}

const addToCart = async () => {
  if (!currentUser.id) return ElMessage.warning('请先登录')
  const res = await axios.post('/api/cart/add', { userId: currentUser.id, productId: product.value.id })
  if (res.data.code === 200) ElMessage.success('已加入购物车')
  else ElMessage.error(res.data.msg)
}

const directBuy = () => {
  if (!currentUser.id) return ElMessage.warning('请先登录')
  if (product.value.userId === currentUser.id) return ElMessage.warning('不能购买自己发布的闲置哦')
  buyDialogVisible.value = true
}

const contactSeller = async () => {
  if (!currentUser.id) return ElMessage.warning('请先登录')
  // 发送一条咨询初始消息，然后跳转到消息页
  await axios.post('/api/message/send', {
    senderId: currentUser.id,
    receiverId: seller.value.id,
    productId: product.value.id,
    content: `您好，我想咨询一下您发布的「${product.value.category} - ${product.value.brand}」`,
    msgType: 0
  })
  ElMessage.success('咨询消息已发送，请前往消息中心查看回复')
  router.push('/user/messages')
}

const submitDirectOrder = async () => {
  if (!receiverAddress.value) return ElMessage.warning('请填写收货地址')
  paying.value = true
  const res = await axios.post('/api/order/create', {
    productId: product.value.id,
    buyerId: currentUser.id,
    receiverAddress: receiverAddress.value
  })
  paying.value = false
  if (res.data.code === 200) {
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
.seller-info { display: flex; align-items: center; gap: 8px; padding: 10px; background: #f8fafc; border-radius: 8px; }
.seller-name { font-weight: bold; font-size: 15px; color: #334155; }
.price { color: #f56c6c; font-size: 28px; }
.donation-price { color: #67c23a; }
.desc { margin-top: 16px; color: #666; line-height: 1.6; }
.tags { margin: 12px 0; }
.review-item { padding: 12px 0; border-bottom: 1px solid #f1f5f9; }
.review-item:last-child { border-bottom: none; }
.review-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 6px; }
.review-time { font-size: 12px; color: #94a3b8; }
.review-content { font-size: 14px; color: #475569; }
</style>
