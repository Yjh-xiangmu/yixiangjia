<template>
  <div>
    <!-- 类型筛选 -->
    <el-radio-group v-model="filterType" @change="fetchNotices" style="margin-bottom:16px;">
      <el-radio-button :label="null">全部公告</el-radio-button>
      <el-radio-button :label="0">平台规则</el-radio-button>
      <el-radio-button :label="1">公益活动</el-radio-button>
      <el-radio-button :label="2">物流通知</el-radio-button>
    </el-radio-group>

    <div v-loading="loading">
      <el-empty v-if="!loading && notices.length === 0" description="暂无公告" />
      <el-card
        v-for="n in notices"
        :key="n.id"
        style="margin-bottom:12px;"
        shadow="hover"
        class="notice-card"
        @click="openNotice(n)"
      >
        <div style="display:flex;align-items:flex-start;gap:12px;">
          <el-tag :type="tagType(n.type)" style="flex-shrink:0;margin-top:2px;">{{ tagLabel(n.type) }}</el-tag>
          <div style="flex:1;min-width:0;">
            <div style="font-weight:bold;font-size:15px;color:#1e293b;margin-bottom:4px;">{{ n.title }}</div>
            <div style="font-size:13px;color:#64748b;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;">
              {{ n.content }}
            </div>
          </div>
          <div style="font-size:12px;color:#94a3b8;flex-shrink:0;white-space:nowrap;">{{ formatTime(n.createTime) }}</div>
        </div>
      </el-card>
    </div>

    <!-- 公告详情弹窗 -->
    <el-dialog v-model="dialogVisible" :title="currentNotice?.title" width="560px">
      <div style="display:flex;align-items:center;gap:8px;margin-bottom:16px;">
        <el-tag :type="tagType(currentNotice?.type)">{{ tagLabel(currentNotice?.type) }}</el-tag>
        <span style="font-size:12px;color:#94a3b8;">发布于 {{ currentNotice?.createTime }}</span>
      </div>
      <div style="font-size:14px;color:#334155;line-height:1.8;white-space:pre-wrap;">{{ currentNotice?.content }}</div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const notices = ref([])
const loading = ref(false)
const filterType = ref(null)
const dialogVisible = ref(false)
const currentNotice = ref(null)

const fetchNotices = async () => {
  loading.value = true
  try {
    const params = filterType.value !== null ? { type: filterType.value } : {}
    const res = await axios.get('/api/notice/list', { params })
    if (res.data.code === 200) notices.value = res.data.data
  } finally { loading.value = false }
}

const openNotice = (n) => {
  currentNotice.value = n
  dialogVisible.value = true
}

const tagType = (type) => {
  if (type === 0) return 'info'
  if (type === 1) return 'success'
  return 'warning'
}

const tagLabel = (type) => {
  if (type === 0) return '平台规则'
  if (type === 1) return '公益活动'
  return '物流通知'
}

const formatTime = (t) => {
  if (!t) return ''
  return String(t).slice(0, 10)
}

onMounted(fetchNotices)
</script>

<style scoped>
.notice-card { cursor: pointer; transition: box-shadow 0.2s; }
.notice-card:hover { box-shadow: 0 4px 12px rgba(0,0,0,0.1); }
</style>
