<template>
  <div class="home-container">
    <el-card class="filter-card" shadow="never">
      <el-form :inline="true" :model="queryParams" class="filter-form">
        <el-form-item label="交易类型">
          <el-select v-model="queryParams.publishType" placeholder="全部" clearable @change="fetchProducts">
            <el-option label="二手售卖" :value="0" />
            <el-option label="公益捐赠" :value="1" />
          </el-select>
        </el-form-item>

        <el-form-item label="物品品类">
          <el-select v-model="queryParams.category" placeholder="全部" clearable @change="fetchProducts">
            <el-option label="上衣" value="上衣" />
            <el-option label="裤装" value="裤装" />
            <el-option label="鞋靴" value="鞋靴" />
            <el-option label="配饰" value="配饰" />
          </el-select>
        </el-form-item>

        <el-form-item label="新旧程度">
          <el-select v-model="queryParams.conditionLevel" placeholder="全部" clearable @change="fetchProducts">
            <el-option label="全新带吊牌" value="全新带吊牌" />
            <el-option label="99新" value="99新" />
            <el-option label="9成新" value="9成新" />
            <el-option label="有轻微使用痕迹" value="有轻微使用痕迹" />
          </el-select>
        </el-form-item>

        <el-form-item label="关键词查询">
          <el-input v-model="queryParams.keyword" placeholder="输入品牌或描述" clearable @keyup.enter="fetchProducts" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="fetchProducts">检索</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <div class="product-grid" v-loading="loading">
      <el-empty v-if="productList.length === 0" description="公共池暂无相关物品" />
      <el-row :gutter="20">
        <el-col :span="6" v-for="item in productList" :key="item.id" style="margin-bottom: 20px;">
          <el-card class="product-card" :body-style="{ padding: '0px' }" shadow="hover">
            <el-image :src="item.imageUrl" class="image" fit="cover">
              <template #error>
                <div class="image-slot">暂无图像资源</div>
              </template>
            </el-image>
            <div class="info-box">
              <div class="tags">
                <el-tag size="small" :type="item.publishType === 0 ? 'warning' : 'success'">
                  {{ item.publishType === 0 ? '二手售卖' : '无偿捐赠' }}
                </el-tag>
                <el-tag size="small" type="info">{{ item.conditionLevel }}</el-tag>
              </div>
              <h4 class="desc" :title="item.description">{{ item.description }}</h4>
              <div class="bottom-info">
                <span class="price" v-if="item.publishType === 0">￥{{ item.price }}</span>
                <span class="donation-text" v-else>公益项目</span>
                <el-button type="primary" link @click="viewDetail(item)">查看详情</el-button>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import { useRouter } from 'vue-router' // 引入 useRouter
const router = useRouter() // 初始化 router
const loading = ref(false)
const productList = ref([])

const queryParams = ref({
  publishType: null,
  category: '',
  conditionLevel: '',
  keyword: ''
})

const fetchProducts = async () => {
  loading.value = true
  try {
    const res = await axios.get('/api/product/list', { params: queryParams.value })
    if (res.data.code === 200) {
      productList.value = res.data.data
    } else {
      ElMessage.error(res.data.msg || '数据载入失败')
    }
  } catch (error) {
    ElMessage.error('服务器连接中断')
  } finally {
    loading.value = false
  }
}

const viewDetail = (item) => {
  router.push(`/user/product/${item.id}`)
}

onMounted(() => {
  fetchProducts()
})
</script>

<style scoped>
.home-container {
  width: 100%;
}
.filter-card {
  margin-bottom: 20px;
}
.filter-form {
  display: flex;
  flex-wrap: wrap;
}
.image {
  width: 100%;
  height: 220px;
  display: block;
}
.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
  font-size: 13px;
}
.info-box {
  padding: 16px;
}
.tags {
  margin-bottom: 10px;
  display: flex;
  gap: 8px;
}
.desc {
  margin: 0 0 12px 0;
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.bottom-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.price {
  color: #f56c6c;
  font-weight: bold;
  font-size: 18px;
}
.donation-text {
  color: #67c23a;
  font-weight: bold;
  font-size: 15px;
}
</style>