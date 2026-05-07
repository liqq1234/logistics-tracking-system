<template>
  <div class="portal-universe">
    
    <header class="portal-header animate-drop">
      <div class="logo">
        <span class="logo-text">物流跟踪<span class="highlight">管理系统</span></span>
      </div>
      <div class="public-search">
        <el-input 
          v-model="orderNo" 
          placeholder="请输入运单号进行全网追踪" 
          class="glass-input" 
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button @click="handleSearch">
              <el-icon><Search /></el-icon> 追踪
            </el-button>
          </template>
        </el-input>
      </div>
    </header>

    <main class="system-matrix">
      <!-- User System -->
      <div class="system-card user-system animate-fade-up" style="animation-delay: 0.1s" @click="$router.push('/login?role=1')">
        <div class="card-content">
          <div class="icon-wrapper"><el-icon><User /></el-icon></div>
          <h2>用户端系统</h2>
          <p class="subtitle">寄件与物流追踪平台</p>
          <div class="divider"></div>
          <ul class="feature-list">
            <li><el-icon><Select/></el-icon> 订单寄件与运费自动核算</li>
            <li><el-icon><Select/></el-icon> 运单状态与地图轨迹查询</li>
            <li><el-icon><Select/></el-icon> 地址簿管理与物流评价反馈</li>
          </ul>
          <div class="entry-btn">进入用户端 <el-icon><Right/></el-icon></div>
        </div>
      </div>

      <!-- Courier System -->
      <div class="system-card courier-system animate-fade-up" style="animation-delay: 0.2s" @click="$router.push('/login?role=2')">
        <div class="card-content">
          <div class="icon-wrapper"><el-icon><Bicycle /></el-icon></div>
          <h2>快递员系统</h2>
          <p class="subtitle">揽收与派送作业终端</p>
          <div class="divider"></div>
          <ul class="feature-list">
            <li><el-icon><Select/></el-icon> 待办任务查看与运单揽收</li>
            <li><el-icon><Select/></el-icon> 运单派送登记与异常上报</li>
            <li><el-icon><Select/></el-icon> 物流节点状态扫码更新</li>
          </ul>
          <div class="entry-btn">进入快递员端 <el-icon><Right/></el-icon></div>
        </div>
      </div>

      <!-- Admin System -->
      <div class="system-card admin-system animate-fade-up" style="animation-delay: 0.3s" @click="$router.push('/login?role=3')">
        <div class="card-content">
          <div class="icon-wrapper"><el-icon><DataBoard /></el-icon></div>
          <h2>管理端系统</h2>
          <p class="subtitle">综合业务与数据管理后台</p>
          <div class="divider"></div>
          <ul class="feature-list">
            <li><el-icon><Select/></el-icon> 网点库存监控与出入库管理</li>
            <li><el-icon><Select/></el-icon> 车队档案维护与司机运力调度</li>
            <li><el-icon><Select/></el-icon> 全局运单查询与异常工单审核</li>
          </ul>
          <div class="entry-btn">进入管理端 <el-icon><Right/></el-icon></div>
        </div>
      </div>
    </main>
    
    <footer class="portal-footer animate-fade-up" style="animation-delay: 0.5s">
      <p>B/S架构微服务设计 · 基于 Spring Boot + Vue 3 构建的现代物流追踪系统</p>
    </footer>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, User, Bicycle, DataBoard, Right, Select } from '@element-plus/icons-vue'

const orderNo = ref('')
const router = useRouter()

const handleSearch = () => {
  const sanitizedNo = orderNo.value.trim().replace(/[\u200b-\u200d\ufeff]/g, '')
  if (!sanitizedNo) {
    ElMessage.warning({ message: '请输入有效的运单号进行追踪', plain: true })
    return
  }
  router.push(`/trace/${sanitizedNo}`)
}
</script>

<style scoped>
.portal-universe {
  min-height: 100vh;
  background-color: #f8fafc;
  display: flex;
  flex-direction: column;
  position: relative;
  overflow: hidden;
  font-family: 'Inter', -apple-system, sans-serif;
}

.portal-header {
  position: relative;
  z-index: 10;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 80px 20px 60px;
  gap: 30px;
}

.logo-text {
  font-size: 2.8rem;
  font-weight: 800;
  color: #1e293b;
  letter-spacing: 1px;
}

.highlight {
  color: #3b82f6;
}

.public-search {
  width: 550px;
  max-width: 90vw;
}

.glass-input :deep(.el-input__wrapper) {
  background: #ffffff;
  border: 1px solid #e2e8f0;
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.05);
  border-radius: 25px 0 0 25px;
}
.glass-input :deep(.el-input__inner) { 
  color: #334155; 
  height: 50px;
  font-size: 1.05rem;
}
.glass-input :deep(.el-input-group__append) {
  background: #3b82f6;
  border: none;
  color: #fff;
  border-radius: 0 25px 25px 0;
  font-weight: bold;
  padding: 0 25px;
}

.system-matrix {
  position: relative;
  z-index: 10;
  flex: 1;
  display: flex;
  gap: 30px;
  padding: 0 60px 60px;
  align-items: stretch;
  max-width: 1300px;
  margin: 0 auto;
  width: 100%;
}

.system-card {
  flex: 1;
  border-radius: 24px;
  background: #ffffff;
  border: 1px solid #e2e8f0;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05), 0 2px 4px -1px rgba(0, 0, 0, 0.03);
  padding: 50px 40px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  flex-direction: column;
}

.system-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.1);
}

.user-system:hover { border-color: #3b82f6; }
.courier-system:hover { border-color: #10b981; }
.admin-system:hover { border-color: #8b5cf6; }

.icon-wrapper {
  width: 80px; height: 80px;
  border-radius: 20px;
  display: flex; justify-content: center; align-items: center;
  font-size: 36px;
  color: #fff;
  margin-bottom: 30px;
  transition: transform 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.system-card:hover .icon-wrapper { transform: scale(1.1); }

.user-system .icon-wrapper { background: linear-gradient(135deg, #3b82f6, #60a5fa); box-shadow: 0 10px 20px -5px rgba(59,130,246,0.3); }
.courier-system .icon-wrapper { background: linear-gradient(135deg, #10b981, #34d399); box-shadow: 0 10px 20px -5px rgba(16,185,129,0.3); }
.admin-system .icon-wrapper { background: linear-gradient(135deg, #8b5cf6, #a78bfa); box-shadow: 0 10px 20px -5px rgba(139,92,246,0.3); }

.system-card h2 {
  font-size: 1.8rem;
  font-weight: 800;
  color: #1e293b;
  margin: 0 0 10px;
  letter-spacing: 0px;
}

.subtitle {
  color: #64748b;
  font-size: 1.05rem;
  margin: 0 0 24px;
}

.divider {
  height: 1px;
  background: #f1f5f9;
  margin-bottom: 24px;
}

.feature-list {
  list-style: none;
  padding: 0; margin: 0;
  flex: 1;
}

.feature-list li {
  color: #475569;
  font-size: 1.05rem;
  margin-bottom: 16px;
  display: flex;
  align-items: flex-start;
  gap: 12px;
  line-height: 1.5;
}

.feature-list li .el-icon {
  color: #3b82f6;
  font-size: 20px;
  margin-top: 2px;
}
.courier-system .feature-list li .el-icon { color: #10b981; }
.admin-system .feature-list li .el-icon { color: #8b5cf6; }

.entry-btn {
  margin-top: 30px;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 1.1rem;
  font-weight: 600;
  color: #64748b;
  transition: all 0.3s;
}

.system-card:hover .entry-btn {
  gap: 15px;
}

.user-system:hover .entry-btn { color: #3b82f6; }
.courier-system:hover .entry-btn { color: #10b981; }
.admin-system:hover .entry-btn { color: #8b5cf6; }

.portal-footer {
  text-align: center;
  padding: 20px;
  color: #94a3b8;
  font-size: 0.9rem;
  position: relative;
  z-index: 10;
}

/* Animations */
.animate-drop { animation: dropDown 0.8s cubic-bezier(0.2, 0.8, 0.2, 1); }
.animate-fade-up { animation: fadeUp 0.8s cubic-bezier(0.2, 0.8, 0.2, 1) both; }

@keyframes dropDown {
  from { opacity: 0; transform: translateY(-30px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes fadeUp {
  from { opacity: 0; transform: translateY(40px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
