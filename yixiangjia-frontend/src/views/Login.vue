<template>
  <div class="auth-container">
    <div class="dynamic-bg"></div>

    <el-card class="glass-card">
      <h2 class="title">“衣享家”服务平台</h2>
      <p class="subtitle">欢迎回来，共建绿色循环</p>

      <el-form :model="loginForm" ref="loginRef" label-width="0">
        <el-form-item>
          <el-input v-model="loginForm.username" placeholder="请输入账号" clearable size="large">
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item>
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" show-password size="large">
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item>
          <div class="captcha-wrapper">
            <el-input
                v-model="loginForm.captcha"
                placeholder="请输入验证码"
                size="large"
                class="captcha-input"
                @keyup.enter="handleLogin"
            >
              <template #prefix>
                <el-icon><Key /></el-icon>
              </template>
            </el-input>
            <img :src="captchaUrl" @click="refreshCaptcha" alt="验证码" class="captcha-img" title="点击刷新验证码">
          </div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" class="submit-btn" size="large" @click="handleLogin">登 录</el-button>
        </el-form-item>

        <div class="action-link">
          <span>还没有账号？</span>
          <el-button type="primary" link @click="goToRegister">去注册</el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import { useRouter } from 'vue-router'

const router = useRouter()

// 登录表单数据
const loginForm = reactive({
  username: '',
  password: '',
  captcha: ''
})

// 验证码图片地址，使用 /api 走代理
const captchaUrl = ref('/api/auth/captcha')

// 刷新验证码
const refreshCaptcha = () => {
  captchaUrl.value = `/api/auth/captcha?t=${new Date().getTime()}`
}

// 登录逻辑
const handleLogin = async () => {
  if (!loginForm.username || !loginForm.password || !loginForm.captcha) {
    ElMessage.warning('请填写完整的登录信息')
    return
  }

  try {
    const res = await axios.post('/api/auth/login', loginForm)
    if (res.data.code === 200) {
      ElMessage.success('登录成功')

      // 【核心修复点】：必须把后端返回的用户信息存进本地缓存，否则后面的页面都不认识你！
      const user = res.data.data
      localStorage.setItem('user', JSON.stringify(user))

      // 根据不同的角色，自动跳转到对应的界面
      if (user.role === 0) {
        router.push('/user/home')       // 普通用户去首页
      } else if (user.role === 1) {
        router.push('/merchant/dashboard') // 商家去商家后台
      } else if (user.role === 2) {
        router.push('/admin/dashboard')    // 管理员去管理后台
      }

    } else {
      ElMessage.error(res.data.msg)
      refreshCaptcha() // 密码或验证码错误自动刷新验证码
    }
  } catch (error) {
    ElMessage.error('服务器连接异常')
  }
}

// 跳转注册页
// 跳转注册页
const goToRegister = () => {
  router.push('/register')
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

/* 动态流光背景 */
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

/* 毛玻璃卡片设计 */
.glass-card {
  width: 420px;
  padding: 30px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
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
  margin-bottom: 30px;
}

.captcha-wrapper {
  display: flex;
  width: 100%;
  align-items: center;
  gap: 12px;
}

.captcha-input {
  flex: 1;
}

.captcha-img {
  cursor: pointer;
  height: 40px; /* 与 Element Plus size="large" 高度对齐 */
  border-radius: 4px;
  border: 1px solid #dcdfe6;
  transition: opacity 0.3s;
}

.captcha-img:hover {
  opacity: 0.8;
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