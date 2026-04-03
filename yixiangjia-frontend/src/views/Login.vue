<template>
  <div class="login-container">
    <el-card class="login-box">
      <h2 class="title">“衣享家”服务购物平台</h2>

      <el-form :model="loginForm" ref="loginRef" label-width="0">
        <el-form-item>
          <el-input v-model="loginForm.username" placeholder="请输入账号" clearable></el-input>
        </el-form-item>

        <el-form-item>
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" show-password></el-input>
        </el-form-item>

        <el-form-item>
          <div style="display: flex; width: 100%;">
            <el-input v-model="loginForm.captcha" placeholder="验证码" style="flex: 1; margin-right: 10px;" @keyup.enter="handleLogin"></el-input>
            <img :src="captchaUrl" @click="refreshCaptcha" alt="验证码" style="cursor: pointer; height: 32px; border-radius: 4px;">
          </div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" style="width: 100%;" @click="handleLogin">登 录</el-button>
        </el-form-item>

        <div class="register-link">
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
    // 这里的 /api 会被 vite.config.js 代理到 http://localhost:8083
    const res = await axios.post('/api/auth/login', loginForm)
    if (res.data.code === 200) {
      ElMessage.success('登录成功')
      // TODO: 登录成功后，后面根据角色跳到不同的后台页面
      console.log('登录的用户信息：', res.data.data)
    } else {
      ElMessage.error(res.data.msg)
      refreshCaptcha() // 密码或验证码错误自动刷新验证码
    }
  } catch (error) {
    ElMessage.error('服务器连接异常')
  }
}

// 跳转注册页
const goToRegister = () => {
  ElMessage.info('注册页面稍后写')
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #f3f4f6;
}

.login-box {
  width: 400px;
  padding: 20px;
  border-radius: 8px;
}

.title {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}

.register-link {
  text-align: right;
  font-size: 14px;
}
</style>