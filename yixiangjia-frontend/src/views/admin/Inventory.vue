<template>
  <div>
    <el-card>
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center;">
          <span>积分商品库存管理</span>
          <el-button type="primary" size="small" @click="openAdd">+ 添加商品</el-button>
        </div>
      </template>

      <el-table :data="goodsList" style="width:100%;" v-loading="loading" border>
        <el-table-column label="图片" width="80">
          <template #default="scope">
            <el-image
              v-if="scope.row.imageUrl"
              :src="scope.row.imageUrl"
              style="width:44px;height:44px;border-radius:6px;"
              fit="cover"
              :preview-src-list="[scope.row.imageUrl]"
            />
            <el-tag v-else type="info" size="small">无图</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="商品名称" />
        <el-table-column label="所需积分" width="120">
          <template #default="scope">
            <span style="color:#f59e0b;font-weight:bold;font-size:15px;">{{ scope.row.requiredPoints }}</span>
            <span style="color:#94a3b8;font-size:12px;margin-left:2px;">分</span>
          </template>
        </el-table-column>
        <el-table-column label="库存" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.stock === 0 ? 'danger' : scope.row.stock <= 5 ? 'warning' : 'success'">
              {{ scope.row.stock }}
            </el-tag>
            <span v-if="scope.row.stock === 0" style="color:#f56c6c;font-size:11px;margin-left:4px;">已售罄</span>
            <span v-else-if="scope.row.stock <= 5" style="color:#e6a23c;font-size:11px;margin-left:4px;">库存紧张</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="添加时间" width="160" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button link type="primary" size="small" @click="openEdit(scope.row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="deleteGoods(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && goodsList.length === 0" description="暂无积分商品" style="margin-top:20px;" />
    </el-card>

    <!-- 添加/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑积分商品' : '添加积分商品'" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="商品名称">
          <el-input v-model="form.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品图片">
          <div>
            <el-upload
              :action="uploadUrl"
              :show-file-list="false"
              accept="image/*"
              :on-success="handleImgUpload"
              :on-error="() => ElMessage.error('图片上传失败')"
            >
              <el-button type="info" plain size="small">点击上传图片</el-button>
            </el-upload>
            <div v-if="form.imageUrl" style="margin-top:8px;display:flex;align-items:center;gap:8px;">
              <el-image :src="form.imageUrl" style="width:80px;height:80px;border-radius:6px;" fit="cover" />
              <el-button link type="danger" size="small" @click="form.imageUrl = ''">移除</el-button>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="所需积分">
          <el-input-number v-model="form.requiredPoints" :min="1" :max="99999" style="width:100%;" />
        </el-form-item>
        <el-form-item label="库存数量">
          <el-input-number v-model="form.stock" :min="0" :max="99999" style="width:100%;" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitGoods" :loading="submitting">
          {{ editingId ? '保存修改' : '添加商品' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const goodsList = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const editingId = ref(null)
const submitting = ref(false)
const uploadUrl = '/api/upload'
const form = reactive({ name: '', imageUrl: '', requiredPoints: 100, stock: 10 })

const fetchGoods = async () => {
  loading.value = true
  try {
    const res = await axios.get('/api/points/allGoods')
    if (res.data.code === 200) goodsList.value = res.data.data
    else ElMessage.error(res.data.msg)
  } finally { loading.value = false }
}

const openAdd = () => {
  editingId.value = null
  form.name = ''
  form.imageUrl = ''
  form.requiredPoints = 100
  form.stock = 10
  dialogVisible.value = true
}

const openEdit = (row) => {
  editingId.value = row.id
  form.name = row.name
  form.imageUrl = row.imageUrl || ''
  form.requiredPoints = row.requiredPoints
  form.stock = row.stock
  dialogVisible.value = true
}

const handleImgUpload = (response) => {
  if (response.code === 200) form.imageUrl = response.data.url
  else ElMessage.error('图片上传失败')
}

const submitGoods = async () => {
  if (!form.name.trim()) return ElMessage.warning('请填写商品名称')
  submitting.value = true
  try {
    let res
    if (editingId.value) {
      res = await axios.put(`/api/points/goods/${editingId.value}`, { ...form })
    } else {
      res = await axios.post('/api/points/goods/add', { ...form })
    }
    if (res.data.code === 200) {
      ElMessage.success(res.data.data)
      dialogVisible.value = false
      fetchGoods()
    } else ElMessage.error(res.data.msg)
  } finally { submitting.value = false }
}

const deleteGoods = async (id) => {
  await ElMessageBox.confirm('确认删除该积分商品？删除后用户将无法兑换。', '确认删除', { type: 'warning' })
  const res = await axios.delete(`/api/points/goods/${id}`)
  if (res.data.code === 200) { ElMessage.success('已删除'); fetchGoods() }
  else ElMessage.error(res.data.msg)
}

onMounted(fetchGoods)
</script>
