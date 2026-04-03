<template>
  <div class="auth-container">
    <div class="dynamic-bg"></div>
    <el-card class="glass-card">
      <h2 class="title">加入衣享家</h2>
      <p class="subtitle">共建绿色循环与公益新生态</p>

      <el-form :model="registerForm" :rules="rules" ref="registerRef" label-width="0">
        <el-form-item prop="username">
          <el-input v-model="registerForm.username" placeholder="设置账号" clearable size="large">
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item prop="password">
          <el-input v-model="registerForm.password" type="password" placeholder="设置密码" show-password size="large">
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item prop="confirmPassword">
          <el-input v-model="registerForm.confirmPassword" type="password" placeholder="确认密码" show-password size="large">
            <template #prefix>
              <el-icon><Key /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item prop="role">
          <el-radio-group v-model="registerForm.role" class="role-group">
            <el-radio :label="0" border>普通用户</el-radio>
            <el-radio :label="1" border>入驻商家</el-radio>
          </el-radio-group>
        </el-form-item>

        <div v-if="registerForm.role === 1" class="merchant-upload-section">
          <p class="upload-label">请上传营业执照或公益资质</p>
          <el-upload
              class="avatar-uploader"
              action="/api/upload"
              :show-file-list="false"
              :on-success="handleUploadSuccess"
              :before-upload="beforeUpload"
          >
            <img v-if="registerForm.licenseUrl" :src="registerForm.licenseUrl" class="uploaded-img" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </div>

        <el-form-item>
          <el-button type="primary" class="submit-btn" @click="handleRegister" size="large" :loading="loading">
            立即注册
          </el-button>
        </el-form-item>

        <div class="action-link">
          <span>已有账号？</span>
          <el-button type="primary" link @click="goToLogin">返回登录</el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { User, Lock, Key, Plus } from '@element-plus/icons-vue'
import axios from 'axios'
import { useRouter } from 'vue-router'

const router = useRouter()
const registerRef = ref(null)
const loading = ref(false)

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  role: 0,
  licenseUrl: ''
})

const validatePass2 = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== registerForm.password) {
    callback(new Error('两次输入密码不一致!'))
  } else {
    callback()
  }
}

const rules = reactive({
  username: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于 6 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validatePass2, trigger: 'blur' }
  ]
})

const handleUploadSuccess = (res) => {
  if (res.code === 200) {
    registerForm.licenseUrl = res.data.url
    ElMessage.success('资质上传成功')
  } else {
    ElMessage.error('上传失败，请重试')
  }
}

const beforeUpload = (file) => {
  const isImage = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('资质文件只能是 JPG 或 PNG 格式!')
  }
  if (!isLt2M) {
    ElMessage.error('资质文件大小不能超过 2MB!')
  }
  return isImage && isLt2M
}

const handleRegister = () => {
  registerRef.value.validate(async (valid) => {
    if (valid) {
      if (registerForm.role === 1 && !registerForm.licenseUrl) {
        ElMessage.warning('商家必须上传相关资质证明')
        return
      }

      loading.value = true
      try {
        const res = await axios.post('/api/auth/register', registerForm)
        if (res.data.code === 200) {
          ElMessage.success(registerForm.role === 1 ? '资料提交成功，等待审核' : '注册成功，请登录')
          router.push('/login')
        } else {
          ElMessage.error(res.data.msg)
        }
      } catch (error) {
        ElMessage.error('服务器异常')
      } finally {
        loading.value = false
      }
    }
  })
}

const goToLogin = () => {
  router.push('/login')
}
</script>

<style scoped>
.auth-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
  overflow: hidden;
  background-color: #0f172a;
}

.dynamic-bg {
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle at 50% 50%, #3b82f6 0%, transparent 40%),
  radial-gradient(circle at 80% 20%, #8b5cf6 0%, transparent 40%);
  animation: rotate 20s linear infinite;
  opacity: 0.4;
  z-index: 0;
}

@keyframes rotate {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.glass-card {
  width: 420px;
  padding: 30px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(16px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
  z-index: 1;
}

.title {
  text-align: center;
  margin: 0;
  color: #1e293b;
  font-weight: 600;
  font-size: 26px;
}

.subtitle {
  text-align: center;
  color: #64748b;
  font-size: 14px;
  margin-top: 8px;
  margin-bottom: 20px;
}

.role-group {
  display: flex;
  justify-content: space-between;
  width: 100%;
}

.merchant-upload-section {
  margin-bottom: 20px;
  text-align: center;
}

.upload-label {
  font-size: 12px;
  color: #64748b;
  margin-bottom: 8px;
}

.avatar-uploader :deep(.el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: border-color 0.3s;
}

.avatar-uploader :deep(.el-upload:hover) {
  border-color: #3b82f6;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 140px;
  height: 140px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.uploaded-img {
  width: 140px;
  height: 140px;
  object-fit: cover;
  display: block;
}

.submit-btn {
  width: 100%;
  border-radius: 8px;
  font-weight: bold;
  letter-spacing: 2px;
  transition: all 0.3s;
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 15px -3px rgba(59, 130, 246, 0.5);
}

.action-link {
  text-align: center;
  font-size: 14px;
  color: #64748b;
  margin-top: 10px;
}
</style>