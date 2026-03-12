<template>
  <div class="home-container">
    <!-- Hero Section: Premium Gradient + Mesh -->
    <div class="hero-section gradient-bg">
      <div class="mesh-overlay"></div>
      <div class="hero-content">

        <h1 class="animate-drop">智流物流 <span class="text-white">·</span> 全网追踪</h1>
        <p class="animate-fade">智慧路由调度与实时轨迹追踪，保障您的物流安全与实效</p>
        
        <div class="search-box animate-pop">
          <el-input
            v-model="orderNo"
            placeholder="请输入运单号即刻追踪"
            size="large"
            @keyup.enter="handleSearch"
            class="custom-input"
          >
            <template #prefix>
              <el-icon class="el-input__icon"><Location /></el-icon>
            </template>
            <template #append>
              <el-button @click="handleSearch">
                搜索 <el-icon class="ml-1"><Right /></el-icon>
              </el-button>
            </template>
          </el-input>

        </div>
      </div>
    </div>

    <!-- Portal Section: Floating Portal Cards -->
    <div class="portal-section">
      <el-row :gutter="30">
        <el-col :xs="24" :sm="8">
          <div class="portal-card glass-card hover-glow" @click="$router.push('/login')">
            <div class="icon-box blue-gradient">
              <el-icon><User /></el-icon>
            </div>
            <h3>消费者端</h3>
            <p>即时查件、一键评价、安心收货</p>
            <div class="card-footer">
              <span>立即进入</span>
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="8">
          <div class="portal-card glass-card hover-glow" @click="$router.push('/login')">
            <div class="icon-box cyan-gradient">
              <el-icon><Bicycle /></el-icon>
            </div>
            <h3>快递员端</h3>
            <p>高效执勤、扫码节点、异常速报</p>
            <div class="card-footer">
              <span>开始派送</span>
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="8">
          <div class="portal-card glass-card hover-glow" @click="$router.push('/login')">
            <div class="icon-box gold-gradient">
              <el-icon><DataLine /></el-icon>
            </div>
            <h3>管理看板</h3>
            <p>全域监控、数据洞察、智慧调度</p>
            <div class="card-footer">
              <span>管理中心</span>
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- Feature Highlights -->
    <div class="feature-highlights">
      <div class="section-title">
        <span class="dot"></span>
        核心技术优势
      </div>
      <el-row :gutter="20">
        <el-col :span="6" v-for="i in 4" :key="i">
          <div class="feature-item">
            <h4>{{ ['秒级更新', '地图引擎', '安全堡垒', '异常预警'][i-1] }}</h4>
            <div class="line"></div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const orderNo = ref('')
const router = useRouter()

const handleSearch = () => {
  // 清洗输入：去除首尾空格及零宽空格等不可见字符
  const sanitizedNo = orderNo.value.trim().replace(/[\u200b-\u200d\ufeff]/g, '')
  
  if (!sanitizedNo) {
    ElMessage.warning({
      message: '波长探测失败：请输入有效的运单号',
      plain: true,
    })
    return
  }
  router.push(`/trace/${sanitizedNo}`)
}
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background: #f8fafc;
}

.hero-section {
  position: relative;
  padding: 160px 20px 180px;
  text-align: center;
  color: #fff;
  overflow: hidden;
}

.mesh-overlay {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background-image: radial-gradient(at 0% 0%, hsla(215,30%,10%,1) 0, transparent 50%), 
                    radial-gradient(at 50% 0%, hsla(200,40%,25%,1) 0, transparent 50%), 
                    radial-gradient(at 100% 0%, hsla(190,50%,25%,1) 0, transparent 50%);
  opacity: 0.8;
}

.hero-content {
  position: relative;
  z-index: 1;
}



.hero-section h1 {
  font-size: 4rem;
  font-weight: 800;
  letter-spacing: -2px;
  margin-bottom: 16px;
}

.hero-section p {
  font-size: 1.4rem;
  font-weight: 300;
  opacity: 0.85;
  max-width: 600px;
  margin: 0 auto 50px;
}

.search-box {
  max-width: 680px;
  margin: 0 auto;
  border-radius: 50px;
  padding: 8px; /* 极简边距 */
  background: rgba(255, 255, 255, 0.1) !important;
  border: 1px solid rgba(255, 255, 255, 0.2) !important;
  box-shadow: 0 10px 40px rgba(0,0,0,0.2) !important;
}

.custom-input :deep(.el-input__wrapper) {
  background: transparent !important;
  box-shadow: none !important;
  padding: 0 20px;
}

.custom-input :deep(.el-input__inner) {
  color: #fff !important;
  height: 54px;
  font-size: 1.1rem;
}

.custom-input :deep(.el-input__inner::placeholder) {
  color: rgba(255,255,255,0.4);
}

.custom-input :deep(.el-input-group__append) {
  background: #fff !important;
  border: none !important;
  border-radius: 30px !important;
  padding: 0 25px !important;
  margin: 4px;
  height: 46px;
  color: var(--primary-color) !important;
  font-weight: 700;
  transition: all 0.3s;
}

.custom-input :deep(.el-input-group__append:hover) {
  background: #f1f5f9 !important;
  transform: translateX(2px);
}



.portal-section {
  max-width: 1200px;
  margin: -80px auto 60px;
  padding: 0 20px;
  position: relative;
  z-index: 10;
}

.portal-card {
  padding: 40px 30px;
  border-radius: var(--radius-lg);
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.icon-box {
  width: 70px;
  height: 70px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  color: #fff;
  margin-bottom: 24px;
  box-shadow: 0 10px 20px -5px rgba(0,0,0,0.1);
}

.blue-gradient { background: linear-gradient(135deg, #1d4ed8, #2563eb); }
.cyan-gradient { background: linear-gradient(135deg, #0891b2, #0e7490); }
.gold-gradient { background: linear-gradient(135deg, #b45309, #d97706); }

.portal-card h3 {
  font-size: 1.4rem;
  margin: 0 0 12px;
  color: var(--text-main);
}

.portal-card p {
  color: var(--text-muted);
  font-size: 0.95rem;
  margin-bottom: 24px;
  line-height: 1.5;
}

.card-footer {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--primary-color);
  font-weight: 700;
  font-size: 0.9rem;
}

.feature-highlights {
  max-width: 1200px;
  margin: 0 auto 100px;
  padding: 0 20px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-weight: 700;
  color: var(--text-muted);
  font-size: 0.9rem;
  margin-bottom: 32px;
}

.dot {
  width: 8px;
  height: 8px;
  background: var(--primary-color);
  border-radius: 50%;
}

.feature-item h4 {
  font-size: 1.1rem;
  color: var(--text-main);
  margin-bottom: 12px;
}

.feature-item .line {
  height: 3px;
  width: 40px;
  background: var(--primary-color);
  border-radius: 2px;
}

/* Animations */
.animate-drop { animation: slideDown 0.8s cubic-bezier(0.2, 0.8, 0.2, 1); }
.animate-fade { animation: fadeIn 1s ease-out 0.2s both; }
.animate-pop { animation: popScale 0.6s cubic-bezier(0.34, 1.56, 0.64, 1); }

@keyframes slideDown {
  from { opacity: 0; transform: translateY(-40px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes popScale {
  from { opacity: 0; transform: scale(0.9); }
  to { opacity: 1; transform: scale(1); }
}

.ml-1 { margin-left: 4px; }
</style>
