<template>
  <div class="products-container">
    <div class="toolbar">
      <el-button type="primary" @click="openPublishDialog">+ 发布新商品</el-button>
    </div>

    <el-tabs v-model="activeTab" @tab-change="filterProducts">
      <el-tab-pane label="在售中" name="0" />
      <el-tab-pane label="已售出" name="1" />
      <el-tab-pane label="捐赠发布" name="donation" />
    </el-tabs>

    <el-table :data="filteredList" style="width: 100%" v-loading="loading">
      <el-table-column label="图片" width="80">
        <template #default="scope">
          <el-image :src="scope.row.imageUrl" style="width:50px;height:50px;border-radius:4px;" fit="cover">
            <template #error><div class="img-err">无图</div></template>
          </el-image>
        </template>
      </el-table-column>
      <el-table-column prop="category" label="品类" width="80" />
      <el-table-column prop="brand" label="品牌" width="100" />
      <el-table-column prop="conditionLevel" label="新旧程度" width="130" />
      <el-table-column label="价格" width="100">
        <template #default="scope">
          <span v-if="scope.row.publishType === 0" style="color:#f56c6c;font-weight:bold;">
            ￥{{ scope.row.price }}
          </span>
          <el-tag v-else type="success" size="small">免费捐赠</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 0" type="success" size="small">在售</el-tag>
          <el-tag v-else-if="scope.row.status === 1" type="info" size="small">已售</el-tag>
          <el-tag v-else type="danger" size="small">已下架</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="发布时间" />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="scope">
          <el-button
            v-if="scope.row.status === 0"
            link type="danger" size="small"
            @click="removeProduct(scope.row.id)"
          >下架</el-button>
          <span v-else style="color:#ccc;font-size:12px;">-</span>
        </template>
      </el-table-column>
    </el-table>

    <!-- 发布商品弹窗 -->
    <el-dialog v-model="publishDialogVisible" title="发布商品" width="560px" @close="resetForm">
      <el-form :model="form" label-width="90px">
        <el-form-item label="发布类型">
          <el-radio-group v-model="form.publishType">
            <el-radio :value="0">二手售卖</el-radio>
            <el-radio :value="1">公益捐赠</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="物品图片">
          <el-upload action="/api/upload" :show-file-list="false" :on-success="handleUploadSuccess">
            <img v-if="form.imageUrl" :src="form.imageUrl" style="width:100px;height:100px;object-fit:cover;border-radius:4px;" />
            <el-button v-else>点击上传图片</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="物品品类">
          <el-select v-model="form.category" placeholder="请选择">
            <el-option label="上衣" value="上衣" />
            <el-option label="裤装" value="裤装" />
            <el-option label="鞋靴" value="鞋靴" />
            <el-option label="配饰" value="配饰" />
          </el-select>
        </el-form-item>
        <el-form-item label="品牌名称">
          <el-input v-model="form.brand" placeholder="如无品牌填'无'" />
        </el-form-item>
        <el-form-item label="新旧程度">
          <el-select v-model="form.conditionLevel" placeholder="请选择">
            <el-option label="全新带吊牌" value="全新带吊牌" />
            <el-option label="99新" value="99新" />
            <el-option label="9成新" value="9成新" />
            <el-option label="有轻微使用痕迹" value="有轻微使用痕迹" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="form.publishType === 0" label="预期价格">
          <el-input-number v-model="form.price" :min="0.01" :precision="2" :step="10" />
        </el-form-item>
        <el-form-item v-if="form.publishType === 1" label="期望去向">
          <el-input v-model="form.destination" placeholder="如：贫困山区儿童" />
        </el-form-item>
        <el-form-item label="详细描述">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="publishDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPublish" :loading="publishing">确认发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const currentUser = JSON.parse(localStorage.getItem('user') || '{}')
const loading = ref(false)
const allProducts = ref([])
const activeTab = ref('0')
const publishDialogVisible = ref(false)
const publishing = ref(false)

const form = reactive({
  publishType: 0, imageUrl: '', category: '', brand: '',
  conditionLevel: '', price: 0, destination: '', description: '',
  userId: currentUser.id
})

const filteredList = computed(() => {
  if (activeTab.value === 'donation') {
    return allProducts.value.filter(p => p.publishType === 1)
  }
  return allProducts.value.filter(p => p.publishType === 0 && String(p.status) === activeTab.value)
})

const fetchProducts = async () => {
  if (!currentUser.id) return
  loading.value = true
  try {
    const res = await axios.get(`/api/product/myList?userId=${currentUser.id}`)
    if (res.data.code === 200) allProducts.value = res.data.data
  } finally {
    loading.value = false
  }
}

const filterProducts = () => {} // Tab 切换由 computed 自动处理

const removeProduct = async (id) => {
  await ElMessageBox.confirm('确认下架该商品吗？', '提示', { type: 'warning' })
  const res = await axios.delete(`/api/product/${id}`)
  if (res.data.code === 200) {
    ElMessage.success('已下架')
    fetchProducts()
  } else {
    ElMessage.error(res.data.msg)
  }
}

const openPublishDialog = () => { publishDialogVisible.value = true }

const handleUploadSuccess = (res) => {
  if (res.code === 200) { form.imageUrl = res.data.url; ElMessage.success('图片上传成功') }
}

const submitPublish = async () => {
  if (!form.imageUrl || !form.category || !form.conditionLevel) {
    return ElMessage.warning('请填写图片、品类和新旧程度')
  }
  if (form.publishType === 1) form.price = 0
  publishing.value = true
  try {
    const res = await axios.post('/api/product/publish', form)
    if (res.data.code === 200) {
      ElMessage.success('发布成功')
      publishDialogVisible.value = false
      fetchProducts()
    } else {
      ElMessage.error(res.data.msg)
    }
  } finally {
    publishing.value = false
  }
}

const resetForm = () => {
  Object.assign(form, {
    publishType: 0, imageUrl: '', category: '', brand: '',
    conditionLevel: '', price: 0, destination: '', description: ''
  })
}

onMounted(fetchProducts)
</script>

<style scoped>
.products-container { width: 100%; }
.toolbar { margin-bottom: 16px; }
.img-err { width: 100%; height: 100%; background: #f5f7fa; color: #999; font-size: 11px; display: flex; align-items: center; justify-content: center; }
</style>
