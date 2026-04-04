<template>
  <div>
    <el-card>
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center;">
          <span>公告与规则管理</span>
          <el-button type="primary" size="small" @click="openAdd">+ 发布新公告</el-button>
        </div>
      </template>

      <div style="margin-bottom:16px;display:flex;gap:8px;align-items:center;">
        <span style="color:#64748b;font-size:14px;">筛选类型：</span>
        <el-radio-group v-model="filterType" @change="fetchNotices" size="small">
          <el-radio-button :label="null">全部</el-radio-button>
          <el-radio-button :label="0">平台规则</el-radio-button>
          <el-radio-button :label="1">公益活动</el-radio-button>
          <el-radio-button :label="2">物流通知</el-radio-button>
        </el-radio-group>
      </div>

      <el-table :data="notices" style="width:100%;" v-loading="loading" border>
        <el-table-column label="类型" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.type === 0" type="info">平台规则</el-tag>
            <el-tag v-else-if="scope.row.type === 1" type="success">公益活动</el-tag>
            <el-tag v-else type="warning">物流通知</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="公告标题" width="200" />
        <el-table-column label="内容摘要">
          <template #default="scope">
            <span style="color:#64748b;font-size:13px;">
              {{ scope.row.content?.substring(0, 60) }}{{ scope.row.content?.length > 60 ? '...' : '' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="160" />
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="scope">
            <el-button link type="primary" size="small" @click="openEdit(scope.row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="deleteNotice(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && notices.length === 0" description="暂无公告" style="margin-top:20px;" />
    </el-card>

    <!-- 发布/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑公告' : '发布新公告'" width="540px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="公告类型">
          <el-select v-model="form.type" style="width:100%;">
            <el-option :value="0" label="平台规则" />
            <el-option :value="1" label="公益活动" />
            <el-option :value="2" label="物流通知" />
          </el-select>
        </el-form-item>
        <el-form-item label="公告标题">
          <el-input v-model="form.title" placeholder="请输入公告标题" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="公告内容">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="6"
            placeholder="请输入公告正文..."
            style="font-size:14px;"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitNotice" :loading="submitting">
          {{ editingId ? '保存修改' : '立即发布' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const notices = ref([])
const loading = ref(false)
const filterType = ref(null)
const dialogVisible = ref(false)
const editingId = ref(null)
const submitting = ref(false)
const form = reactive({ type: 0, title: '', content: '' })

const fetchNotices = async () => {
  loading.value = true
  try {
    const params = filterType.value !== null ? { type: filterType.value } : {}
    const res = await axios.get('/api/notice/list', { params })
    if (res.data.code === 200) notices.value = res.data.data
    else ElMessage.error(res.data.msg)
  } catch { ElMessage.error('加载失败') }
  finally { loading.value = false }
}

const openAdd = () => {
  editingId.value = null
  form.type = 0
  form.title = ''
  form.content = ''
  dialogVisible.value = true
}

const openEdit = (row) => {
  editingId.value = row.id
  form.type = row.type
  form.title = row.title
  form.content = row.content || ''
  dialogVisible.value = true
}

const submitNotice = async () => {
  if (!form.title.trim()) return ElMessage.warning('请填写公告标题')
  if (!form.content.trim()) return ElMessage.warning('请填写公告内容')
  submitting.value = true
  try {
    let res
    if (editingId.value) {
      res = await axios.put(`/api/notice/${editingId.value}`, { ...form })
    } else {
      res = await axios.post('/api/notice/publish', { ...form })
    }
    if (res.data.code === 200) {
      ElMessage.success(res.data.data)
      dialogVisible.value = false
      fetchNotices()
    } else ElMessage.error(res.data.msg)
  } finally { submitting.value = false }
}

const deleteNotice = async (id) => {
  await ElMessageBox.confirm('确认删除该公告？删除后无法恢复。', '确认删除', { type: 'warning' })
  const res = await axios.delete(`/api/notice/${id}`)
  if (res.data.code === 200) { ElMessage.success('已删除'); fetchNotices() }
  else ElMessage.error(res.data.msg)
}

onMounted(fetchNotices)
</script>
