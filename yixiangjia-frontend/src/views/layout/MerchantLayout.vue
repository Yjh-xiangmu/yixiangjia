<template>
  <el-container class="layout-container">
    <el-aside width="220px" class="sidebar">
      <div class="logo">
        <h2>衣享家</h2>
        <span>商家端</span>
      </div>
      <el-menu :default-active="$route.path" router class="menu" background-color="#0f172a" text-color="#94a3b8" active-text-color="#10b981">
        <el-menu-item index="/merchant/dashboard">
          <el-icon><DataLine /></el-icon>
          <span>数据工作台</span>
        </el-menu-item>
        <el-menu-item index="/merchant/products">
          <el-icon><Goods /></el-icon>
          <span>商品管理</span>
        </el-menu-item>
        <el-menu-item index="/merchant/orders">
          <el-icon><Tickets /></el-icon>
          <span>订单与物流处理</span>
        </el-menu-item>
        <el-menu-item index="/merchant/donation-transparency">
          <el-icon><ChatLineRound /></el-icon>
          <span>捐赠公示</span>
        </el-menu-item>
        <el-menu-item index="/merchant/exchange">
          <el-icon><SoldOut /></el-icon>
          <span>积分商品发货</span>
        </el-menu-item>
        <el-menu-item index="/merchant/notices">
          <el-icon><Bell /></el-icon>
          <span>平台公告</span>
        </el-menu-item>
        <el-menu-item index="/merchant/messages">
          <el-icon><ChatDotRound /></el-icon>
          <span>消息中心</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <span class="greeting">商家工作区</span>
        </div>
        <div class="header-right" style="display: flex; align-items: center;">
          <span class="user-dropdown" style="margin-right: 15px;">
            <el-avatar size="small" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
            <span class="username">{{ currentUser.username || '入驻商家' }}</span>
          </span>
          <el-button type="danger" plain size="small" @click="handleLogout">退出</el-button>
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
import { DataLine, Goods, Tickets, SoldOut, ChatDotRound, ChatLineRound, Bell } from '@element-plus/icons-vue'

const router = useRouter()
const currentUser = ref({})

onMounted(() => {
  currentUser.value = JSON.parse(localStorage.getItem('user') || '{}')
})

const handleLogout = () => {
  localStorage.removeItem('user')
  router.push('/login')
}
</script>

<style scoped>
/* 样式与上方 UserLayout 完全一致，直接复用 */
.layout-container { height: 100vh; width: 100vw; display: flex; }
.sidebar { background-color: #0f172a; display: flex; flex-direction: column; box-shadow: 2px 0 8px rgba(0, 0, 0, 0.15); z-index: 10; }
.logo { height: 60px; display: flex; align-items: baseline; justify-content: center; gap: 8px; color: #fff; padding: 20px 0; border-bottom: 1px solid #1e293b; }
.logo h2 { margin: 0; font-size: 22px; letter-spacing: 1px; }
.logo span { font-size: 12px; color: #10b981; }
.menu { border-right: none; flex: 1; }
.header { height: 60px; background-color: #fff; display: flex; justify-content: space-between; align-items: center; padding: 0 24px; box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05); z-index: 9; }
.user-dropdown { display: flex; align-items: center; gap: 8px; cursor: pointer; padding: 4px 8px; border-radius: 4px; transition: background-color 0.2s; }
.user-dropdown:hover { background-color: #f1f5f9; }
.username { font-size: 14px; color: #334155; }
.main-content { background-color: #f8fafc; padding: 24px; overflow-y: auto; }
.fade-enter-active, .fade-leave-active { transition: opacity 0.2s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>