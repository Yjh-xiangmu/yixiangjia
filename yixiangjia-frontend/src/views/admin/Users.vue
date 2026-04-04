<template>
  <div class="users-container">
    <div style="margin-bottom: 20px; display: flex; gap: 10px;">
      <el-select v-model="searchRole" placeholder="全部角色" clearable style="width: 150px;" @change="fetchUsers">
        <el-option label="普通用户" :value="0" />
        <el-option label="入驻商家" :value="1" />
      </el-select>
      <el-input
          v-model="searchKeyword"
          placeholder="搜索用户名"
          clearable
          style="width: 250px;"
          @keyup.enter="fetchUsers"
      >
        <template #append>
          <el-button @click="fetchUsers">搜索</el-button>
        </template>
      </el-input>
    </div>

    <el-table :data="list" style="width:100%" v-loading="loading" border>
      <el-table-column label="用户ID" prop="id" width="80" />
      <el-table-column label="用户名" prop="username" width="150" />
      <el-table-column label="角色" width="100">
        <template #default="scope">
          <el-tag type="info" v-if="scope.row.role === 0">普通用户</el-tag>
          <el-tag type="warning" v-else-if="scope.row.role === 1">商家</el-tag>
          <el-tag type="danger" v-else>管理员</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="当前状态" width="100">
        <template #default="scope">
          <el-tag type="success" v-if="scope.row.status === 1">正常</el-tag>
          <el-tag type="warning" v-else-if="scope.row.status === 0">待审核</el-tag>
          <el-tag type="danger" v-else>已封禁</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="积分" prop="points" width="100" />
      <el-table-column label="联系地址" prop="address" min-width="200" show-overflow-tooltip />
      <el-table-column label="注册时间" prop="createTime" width="160" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="scope">
          <template v-if="scope.row.role !== 2">
            <el-button
                v-if="scope.row.status === 1"
                link type="danger" size="small"
                @click="handleStatus(scope.row.id, 2)"
            >封禁账号</el-button>
            <el-button
                v-else-if="scope.row.status === 2"
                link type="success" size="small"
                @click="handleStatus(scope.row.id, 1)"
            >解除封禁</el-button>
          </template>
          <span v-else style="color:#ccc;font-size:12px;">无权限操作</span>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const list = ref([])
const searchRole = ref(null)
const searchKeyword = ref('')

const fetchUsers = async () => {
  loading.value = true
  try {
    const params = {}
    if (searchRole.value !== null && searchRole.value !== '') params.role = searchRole.value
    if (searchKeyword.value) params.keyword = searchKeyword.value

    const res = await axios.get('/api/admin/users', { params })
    if (res.data.code === 200) {
      list.value = res.data.data
    } else {
      ElMessage.error(res.data.msg)
    }
  } catch {
    ElMessage.error('列表加载失败')
  } finally {
    loading.value = false
  }
}

const handleStatus = async (userId, status) => {
  const action = status === 2 ? '封禁' : '解封'
  await ElMessageBox.confirm(`确定要${action}该用户吗？`, '操作提示', { type: 'warning' })
  const res = await axios.post('/api/admin/users/status', null, { params: { userId, status } })
  if (res.data.code === 200) {
    ElMessage.success(res.data.data)
    fetchUsers()
  } else {
    ElMessage.error(res.data.msg)
  }
}

onMounted(fetchUsers)
</script>

<style scoped>
.users-container { width: 100%; }
</style>