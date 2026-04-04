<template>
  <div class="profile-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>个人信息管理</span>
        </div>
      </template>
      <el-form label-width="100px" style="max-width: 520px; margin-top: 20px;" v-loading="saving">
        <el-form-item label="账号">
          <el-input v-model="userInfo.username" disabled />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="userInfo.realName" placeholder="请输入真实姓名（用于物流和纠纷处理）" />
        </el-form-item>
        <el-form-item label="联系手机">
          <el-input v-model="userInfo.phone" placeholder="请输入手机号码" maxlength="11" />
        </el-form-item>
        <el-form-item label="默认收货">
          <el-input v-model="userInfo.address" type="textarea" :rows="2" placeholder="请输入默认收货地址（下单时自动填入）" />
        </el-form-item>
        <el-form-item label="捐赠偏好">
          <el-input v-model="userInfo.donationPreference" placeholder="例如：仅捐赠儿童衣物" />
        </el-form-item>
        <el-form-item label="当前积分">
          <el-tag type="success" size="large">{{ userInfo.points || 0 }} 分</el-tag>
          <el-button link type="primary" size="small" style="margin-left:10px;" @click="$router.push('/user/points')">去兑换</el-button>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="saveProfile" :loading="saving">保存修改</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const userInfo = ref({})
const saving = ref(false)

onMounted(() => {
  // 从本地缓存读取用户信息初始化
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  userInfo.value = user
})

const saveProfile = async () => {
  saving.value = true
  try {
    // 真实调用后端更新接口
    const res = await axios.post('/api/user/update', {
      id: userInfo.value.id,
      realName: userInfo.value.realName,
      phone: userInfo.value.phone,
      address: userInfo.value.address,
      donationPreference: userInfo.value.donationPreference
    })

    if (res.data.code === 200) {
      ElMessage.success('信息保存成功')
      // 把后端返回的最新用户数据重新存入本地 localStorage，确保刷新不丢失
      localStorage.setItem('user', JSON.stringify(res.data.data))
      userInfo.value = res.data.data
    } else {
      ElMessage.error(res.data.msg || '保存失败')
    }
  } catch (error) {
    ElMessage.error('服务器连接异常')
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.profile-container { max-width: 800px; margin: 0 auto; }
</style>