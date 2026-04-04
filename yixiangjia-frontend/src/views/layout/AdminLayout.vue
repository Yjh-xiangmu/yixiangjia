<template>
  <el-container class="layout-container">
    <el-aside width="220px" class="sidebar">
      <div class="logo">
        <h2>衣享家</h2>
        <span>系统管理</span>
      </div>
      <el-menu :default-active="$route.path" router class="menu" background-color="#0f172a" text-color="#94a3b8" active-text-color="#f59e0b">
        <el-menu-item index="/admin/dashboard">
          <el-icon><PieChart /></el-icon>
          <span>数据可视化大屏</span>
        </el-menu-item>

        <el-menu-item index="/admin/users">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>

        <el-menu-item index="/admin/audit">
          <el-icon><Stamp /></el-icon>
          <span>资质与信息审核</span>
        </el-menu-item>
        <el-menu-item index="/admin/supervision">
          <el-icon><Filter /></el-icon>
          <span>商品与内容监管</span>
        </el-menu-item>
        <el-menu-item index="/admin/projects">
          <el-icon><OfficeBuilding /></el-icon>
          <span>公益项目管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/disputes">
          <el-icon><Warning /></el-icon>
          <span>订单与纠纷处理</span>
        </el-menu-item>
        <el-menu-item index="/admin/announcements">
          <el-icon><Bell /></el-icon>
          <span>公告与规则管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/inventory">
          <el-icon><Box /></el-icon>
          <span>积分商品库存</span>
        </el-menu-item>
        <el-menu-item index="/admin/exchange">
          <el-icon><SoldOut /></el-icon>
          <span>积分兑换订单</span>
        </el-menu-item>
        <el-menu-item index="/admin/messages">
          <el-icon><ChatDotRound /></el-icon>
          <span>用户消息中心</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <span class="greeting">平台管理中心</span>
        </div>
        <div class="header-right" style="display: flex; align-items: center;">
          <span class="user-dropdown" style="margin-right: 15px;">
            <el-avatar size="small" src="https://cube.elemecdn.com/9/c2/f0ee8a3c7c9638a54940382568c9dpng.png" />
            <span class="username">超级管理员</span>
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
import { useRouter } from 'vue-router'
import {
  PieChart,
  Stamp,
  Filter,
  OfficeBuilding,
  Warning,
  Bell,
  Box,
  ChatDotRound,
  User,
  SoldOut
} from '@element-plus/icons-vue'

const router = useRouter()
const handleLogout = () => { router.push('/login') }
</script>

<style scoped>
/* 样式复用 */
.layout-container { height: 100vh; width: 100vw; display: flex; }
.sidebar { background-color: #0f172a; display: flex; flex-direction: column; box-shadow: 2px 0 8px rgba(0, 0, 0, 0.15); z-index: 10; }
.logo { height: 60px; display: flex; align-items: baseline; justify-content: center; gap: 8px; color: #fff; padding: 20px 0; border-bottom: 1px solid #1e293b; }
.logo h2 { margin: 0; font-size: 22px; letter-spacing: 1px; }
.logo span { font-size: 12px; color: #f59e0b; }
.menu { border-right: none; flex: 1; }
.header { height: 60px; background-color: #fff; display: flex; justify-content: space-between; align-items: center; padding: 0 24px; box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05); z-index: 9; }
.user-dropdown { display: flex; align-items: center; gap: 8px; cursor: pointer; padding: 4px 8px; border-radius: 4px; transition: background-color 0.2s; }
.user-dropdown:hover { background-color: #f1f5f9; }
.username { font-size: 14px; color: #334155; }
.main-content { background-color: #f8fafc; padding: 24px; overflow-y: auto; }
.fade-enter-active, .fade-leave-active { transition: opacity 0.2s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>