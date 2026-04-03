<template>
  <div class="detail-container" v-loading="loading">
    <el-page-header @back="goBack" content="物品详情" style="margin-bottom: 20px;" />

    <el-card class="box-card" v-if="product">
      <div class="product-layout">
        <div class="image-section">
          <el-image :src="product.imageUrl" class="main-image" fit="cover" preview-teleported :preview-src-list="[product.imageUrl]" />
        </div>

        <div class="info-section">
          <div class="tags">
            <el-tag size="large" :type="product.publishType === 0 ? 'warning' : 'success'">
              {{ product.publishType === 0 ? '二手售卖' : '无偿捐赠' }}
            </el-tag>
            <el-tag size="large" type="info">{{ product.conditionLevel }}</el-tag>
          </div>

          <h2 class="title">{{ product.brand !== '无' && product.brand ? product.brand : product.category }}</h2>

          <div class="price-area">
            <span v-if="product.publishType === 0" class="price">￥{{ product.price }}</span>
            <span v-else class="donation">公益项目</span>
          </div>

          <div class="detail-props">
            <div class="prop-item"><span class="label">所属品类：</span>{{ product.category }}</div>
            <div class="prop-item"><span class="label">品牌名称：</span>{{ product.brand || '未提供' }}</div>
            <div class="prop-item" v-if="product.publishType === 1"><span class="label">期望去向：</span>{{ product.destination || '平台统筹分配' }}</div>
            <div class="prop-item"><span class="label">发布时间：</span>{{ new Date(product.createTime).toLocaleString() }}</div>
          </div>

          <div class="desc-box">
            <div class="label">详细描述：</div>
            <p class="desc-content">{{ product.description }}</p>
          </div>

          <div class="action-bar">
            <el-button type="primary" size="large" @click="addToCart" :loading="btnLoading">
              加入购物车
            </el-button>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const btnLoading = ref(false)
const product = ref(null)

const fetchDetail = async () => {
  loading.value = true
  try {
    const res = await axios.get(`/api/product/detail/${route.params.id}`)
    if (res.data.code === 200) {
      product.value = res.data.data
    } else {
      ElMessage.error(res.data.msg)
    }
  } catch (error) {
    ElMessage.error('获取详情失败')
  } finally {
    loading.value = false
  }
}

const addToCart = async () => {
  btnLoading.value = true
  try {
    const res = await axios.post('/api/cart/add', {
      userId: 1, // 模拟当前用户ID
      productId: product.value.id
    })
    if (res.data.code === 200) {
      ElMessage.success('已加入购物车')
    }
  } catch (error) {
    ElMessage.error('操作失败')
  } finally {
    btnLoading.value = false
  }
}

const goBack = () => {
  router.back()
}

onMounted(() => {
  if (route.params.id) {
    fetchDetail()
  }
})
</script>

<style scoped>
.detail-container { padding: 20px; }
.product-layout { display: flex; gap: 40px; }
.image-section { flex: 0 0 400px; }
.main-image { width: 100%; height: 400px; border-radius: 8px; box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1); cursor: pointer; }
.info-section { flex: 1; display: flex; flex-direction: column; }
.tags { display: flex; gap: 10px; margin-bottom: 20px; }
.title { margin: 0 0 20px 0; font-size: 24px; color: #303133; }
.price-area { margin-bottom: 30px; padding: 15px 20px; background-color: #f8f9fa; border-radius: 4px; }
.price { color: #f56c6c; font-size: 28px; font-weight: bold; }
.donation { color: #67c23a; font-size: 24px; font-weight: bold; }
.detail-props { margin-bottom: 30px; display: grid; grid-template-columns: 1fr 1fr; gap: 15px; font-size: 14px; color: #606266; }
.prop-item .label { color: #909399; }
.desc-box { margin-bottom: 40px; }
.desc-box .label { font-size: 15px; font-weight: bold; color: #303133; margin-bottom: 10px; }
.desc-content { color: #606266; line-height: 1.6; white-space: pre-wrap; }
.action-bar { margin-top: auto; }
</style>