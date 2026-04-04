<template>
  <div class="supervision-container">
    <el-card shadow="never">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center;">
          <span>商品与内容监管</span>
          <div style="display:flex;gap:12px;">
            <el-input
              v-model="keyword" placeholder="搜索品牌/描述/品类"
              clearable style="width:220px;" @keyup.enter="fetchProducts"
            />
            <el-select v-model="statusFilter" placeholder="全部状态" clearable style="width:120px;">
              <el-option label="在售中" :value="0" />
              <el-option label="已售出" :value="1" />
            </el-select>
            <el-button type="primary" @click="fetchProducts">检索</el-button>
          </div>
        </div>
      </template>

      <el-table :data="productList" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column label="图片" width="70">
          <template #default="scope">
            <el-image :src="scope.row.imageUrl" style="width:45px;height:45px;border-radius:4px;" fit="cover">
              <template #error><div class="img-err">无</div></template>
            </el-image>
          </template>
        </el-table-column>
        <el-table-column prop="category" label="品类" width="80" />
        <el-table-column prop="brand" label="品牌" width="100" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column label="类型" width="90">
          <template #default="scope">
            <el-tag :type="scope.row.publishType === 0 ? 'warning' : 'success'" size="small">
              {{ scope.row.publishType === 0 ? '二手售卖' : '公益捐赠' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="价格" width="90">
          <template #default="scope">
            <span v-if="scope.row.publishType === 0" style="color:#f56c6c;">￥{{ scope.row.price }}</span>
            <span v-else style="color:#67c23a;">免费</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="scope">
            <el-tag v-if="scope.row.status === 0" type="success" size="small">在售</el-tag>
            <el-tag v-else-if="scope.row.status === 1" type="info" size="small">已售</el-tag>
            <el-tag v-else type="danger" size="small">已下架</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="userId" label="发布人ID" width="90" />
        <el-table-column prop="createTime" label="发布时间" width="160" />
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="scope">
            <el-button
              link type="danger" size="small"
              @click="removeProduct(scope.row.id)"
            >强制下架</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const productList = ref([])
const keyword = ref('')
const statusFilter = ref(null)

const fetchProducts = async () => {
  loading.value = true
  try {
    const params = {}
    if (keyword.value) params.keyword = keyword.value
    if (statusFilter.value !== null && statusFilter.value !== undefined) params.status = statusFilter.value
    const res = await axios.get('/api/admin/products', { params })
    if (res.data.code === 200) productList.value = res.data.data
    else ElMessage.error(res.data.msg)
  } catch {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const removeProduct = async (id) => {
  await ElMessageBox.confirm('确认强制下架该商品？此操作不可撤销。', '监管操作', { type: 'warning' })
  const res = await axios.delete(`/api/admin/products/${id}`)
  if (res.data.code === 200) {
    ElMessage.success('已强制下架')
    fetchProducts()
  } else {
    ElMessage.error(res.data.msg)
  }
}

onMounted(fetchProducts)
</script>

<style scoped>
.supervision-container { width: 100%; }
.img-err { display: flex; justify-content: center; align-items: center; width: 100%; height: 100%; background: #f5f7fa; color: #999; font-size: 11px; }
</style>
