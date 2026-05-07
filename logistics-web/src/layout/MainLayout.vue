<template>
  <el-container class="main-layout">
    <!-- 侧边栏：采用悬浮玻璃感设计 -->
    <el-aside width="240px" v-if="roleType" class="aside-wrapper">
      <div class="aside-content glass-card">
        <div class="logo-container">
          <div class="logo-icon gradient-bg">
            <el-icon color="#fff"><Promotion /></el-icon>
          </div>
          <h2 class="text-gradient">智流物流</h2>
        </div>
        
        <el-menu
          :default-active="$route.path"
          router
          class="aside-menu"
        >
          <el-menu-item v-if="roleType === 1" index="/user/address">
            <el-icon><Notebook /></el-icon>
            <span>地址簿</span>
          </el-menu-item>
          <el-menu-item v-if="roleType === 1" index="/user/order/submit">
            <el-icon><Position /></el-icon>
            <span>我要寄件</span>
          </el-menu-item>
          <el-menu-item v-if="roleType === 1" index="/user/orders">
            <el-icon><List /></el-icon>
            <span>我的订单</span>
          </el-menu-item>

          <el-menu-item v-if="roleType === 2" index="/courier/tasks">
            <el-icon><Bicycle /></el-icon>
            <span>任务看板</span>
          </el-menu-item>
          <el-menu-item v-if="roleType === 2" index="/courier/grab">
            <el-icon><Monitor /></el-icon>
            <span>待指派池</span>
          </el-menu-item>
          <el-menu-item v-if="roleType === 2" index="/courier/exceptions">
            <el-icon><Warning /></el-icon>
            <span>异常工单</span>
          </el-menu-item>
          <el-menu-item v-if="roleType === 2" index="/courier/performance">
            <el-icon><DataLine /></el-icon>
            <span>绩效看板</span>
          </el-menu-item>

          <el-menu-item v-if="roleType === 3" index="/admin/dashboard">
            <el-icon><DataBoard /></el-icon>
            <span>数据大屏</span>
          </el-menu-item>
          <el-menu-item v-if="roleType === 3" index="/admin/inventory">
            <el-icon><Box /></el-icon>
            <span>网点库存</span>
          </el-menu-item>
          <el-menu-item v-if="roleType === 3" index="/admin/orders">
            <el-icon><Box /></el-icon>
            <span>全球运单</span>
          </el-menu-item>
          <el-menu-item v-if="roleType === 3" index="/admin/exceptions">
            <el-icon><Warning /></el-icon>
            <span>异常工单</span>
          </el-menu-item>
          <el-menu-item v-if="roleType === 3" index="/admin/users">
            <el-icon><UserFilled /></el-icon>
            <span>人员管理</span>
          </el-menu-item>
          <el-menu-item v-if="roleType === 3" index="/admin/performance">
            <el-icon><Trophy /></el-icon>
            <span>网点绩效</span>
          </el-menu-item>
        </el-menu>

        <div class="aside-footer">
          <el-button type="info" plain block @click="router.push('/')" icon="HomeFilled" class="w-full">
            返回首屏
          </el-button>
        </div>
      </div>
    </el-aside>

    <el-container class="content-container">
      <el-header height="70px" class="header-glass flex-between">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>{{ $route.meta.title || '控制台' }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <div class="user-info-chip glass-card">
            <el-avatar :size="32" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" class="mr-2" />
            <el-dropdown @command="handleCommand">
              <span class="user-name clickable">
                {{ userInfo?.username || '用户' }}
                <el-icon class="ml-1"><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="logout" icon="SwitchButton">退出系统</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </el-header>

      <el-main class="page-main">
        <router-view v-slot="{ Component }">
          <transition name="page-fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import request from '../api/request'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const router = useRouter()

const userInfo = computed(() => userStore.userInfo)
const roleType = computed(() => Number(userStore.roleType))

const handleCommand = async (command) => {
  if (command === 'logout') {
    try {
      await request.post('/auth/logout')
      userStore.logout()
      ElMessage.success('已安全退出')
      router.push('/login')
    } catch (e) {}
  }
}
</script>

<style scoped>
.main-layout {
  height: 100vh;
  background: var(--bg-main);
  padding: 16px;
  gap: 16px;
}

.aside-wrapper {
  height: 100%;
  z-index: 100;
  position: relative;
}

.aside-content {
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 24px 12px;
  border-radius: var(--radius-lg);
}

.logo-container {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 12px 32px;
}

.logo-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  box-shadow: 0 4px 12px var(--primary-glow);
}

.logo-container h2 {
  margin: 0;
  font-size: 1.25rem;
  letter-spacing: -1px;
}

.aside-menu {
  flex: 1;
  border-right: none;
  background: transparent;
}

.el-menu-item {
  height: 50px;
  line-height: 50px;
  margin-bottom: 8px;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.el-menu-item:hover {
  background: var(--primary-glow) !important;
  color: var(--primary-color);
}

.el-menu-item.is-active {
  background: var(--primary-color) !important;
  color: #fff !important;
  box-shadow: 0 4px 12px var(--primary-glow);
}

.aside-footer {
  padding-top: 20px;
  border-top: 1px solid var(--border-light);
}

.content-container {
  overflow-y: auto;
}

.header-glass {
  background: rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(12px);
  border-radius: var(--radius-md);
  margin-bottom: 16px;
  padding: 0 24px;
}

.user-info-chip {
  display: flex;
  align-items: center;
  padding: 6px 14px;
  border-radius: 30px;
  background: #fff;
}

.user-name {
  font-weight: 600;
  font-size: 0.9rem;
  display: flex;
  align-items: center;
}

.page-main {
  padding: 0;
  overflow-y: visible;
}

/* Page Transition */
.page-fade-enter-active, .page-fade-leave-active {
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
}
.page-fade-enter-from {
  opacity: 0;
  transform: translateX(20px);
}
.page-fade-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}

.w-full { width: 100%; }
.ml-1 { margin-left: 4px; }
.mr-2 { margin-right: 8px; }
.clickable { cursor: pointer; }
</style>
