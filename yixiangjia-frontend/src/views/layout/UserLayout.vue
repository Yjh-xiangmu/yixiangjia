<template>
  <el-container class="layout-container">
    <el-aside width="220px" class="sidebar">
      <div class="logo">
        <h2>衣享家</h2>
        <span>用户端</span>
      </div>
      <el-menu :default-active="$route.path" router class="menu" background-color="#0f172a" text-color="#94a3b8" active-text-color="#38bdf8">
        <el-menu-item index="/user/home">
          <el-icon><House /></el-icon>
          <span>首页浏览与搜索</span>
        </el-menu-item>
        <el-menu-item index="/user/publish">
          <el-icon><Edit /></el-icon>
          <span>闲置发布与捐赠</span>
        </el-menu-item>
        <el-menu-item index="/user/cart">
          <el-icon><ShoppingCart /></el-icon>
          <span>购物车与收藏</span>
        </el-menu-item>
        <el-menu-item index="/user/orders">
          <el-icon><Van /></el-icon>
          <span>订单与物流跟踪</span>
        </el-menu-item>
        <el-menu-item index="/user/donation-transparency">
          <el-icon><ChatLineRound /></el-icon>
          <span>捐赠公示</span>
        </el-menu-item>
        <el-menu-item index="/user/points">
          <el-icon><Present /></el-icon>
          <span>积分商城</span>
        </el-menu-item>
        <el-menu-item index="/user/notices">
          <el-icon><Bell /></el-icon>
          <span>平台公告</span>
        </el-menu-item>
        <el-menu-item index="/user/messages">
          <el-icon><ChatDotRound /></el-icon>
          <span>消息中心</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <span class="greeting">欢迎来到衣享家平台</span>
        </div>
        <div class="header-right" style="display: flex; align-items: center;">
          <el-dropdown trigger="click" @command="handleCommand">
            <span class="user-dropdown" style="margin-right: 15px; outline: none;">
              <el-avatar size="small" src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" />
              <span class="username">{{ currentUser.username || '普通用户' }}</span>
              <el-icon style="margin-left: 5px;"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { House, Edit, ShoppingCart, Van, Present, ArrowDown, ChatLineRound, ChatDotRound, Bell } from '@element-plus/icons-vue'

const router = useRouter()
const currentUser = ref({})

onMounted(() => {
  // 从本地缓存获取当前登录用户信息
  currentUser.value = JSON.parse(localStorage.getItem('user') || '{}')
})

// 处理右上角菜单点击
const handleCommand = (command) => {
  if (command === 'logout') {
    localStorage.removeItem('user') // 清除登录态
    router.push('/login')
  } else if (command === 'profile') {
    router.push('/user/profile') // 跳往个人信息页
  }
}
</script>

<style scoped>
.layout-container { height: 100vh; width: 100vw; display: flex; }
.sidebar { background-color: #0f172a; display: flex; flex-direction: column; box-shadow: 2px 0 8px rgba(0, 0, 0, 0.15); z-index: 10; }
.logo { height: 60px; display: flex; align-items: baseline; justify-content: center; gap: 8px; color: #fff; padding: 20px 0; border-bottom: 1px solid #1e293b; }
.logo h2 { margin: 0; font-size: 22px; letter-spacing: 1px; }
.logo span { font-size: 12px; color: #38bdf8; }
.menu { border-right: none; flex: 1; }
.header { height: 60px; background-color: #fff; display: flex; justify-content: space-between; align-items: center; padding: 0 24px; box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05); z-index: 9; }
.user-dropdown { display: flex; align-items: center; gap: 8px; cursor: pointer; padding: 4px 8px; border-radius: 4px; transition: background-color 0.2s; }
.user-dropdown:hover { background-color: #f1f5f9; }
.username { font-size: 14px; color: #334155; }
.main-content { background-color: #f8fafc; padding: 24px; overflow-y: auto; }
.fade-enter-active, .fade-leave-active { transition: opacity 0.2s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>