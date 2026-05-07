<template>
  <div class="page-container">
    <div class="header-section mb-6">
      <h2 class="text-gradient">个人绩效与收入看板</h2>
      <p class="text-muted">实时掌握您的运单情况与预计收入</p>
    </div>

    <!-- 顶部统计卡片 -->
    <div class="stat-cards-grid mb-6">
      <div class="stat-card glass-card animate-slide-up" style="animation-delay: 0.1s">
        <div class="stat-icon income-bg"><el-icon><Money /></el-icon></div>
        <div class="stat-info">
          <p class="stat-title">今日预估收入 (元)</p>
          <h3 class="stat-value text-primary">¥ {{ stats.todayIncome || '0.00' }}</h3>
        </div>
      </div>
      
      <div class="stat-card glass-card animate-slide-up" style="animation-delay: 0.2s">
        <div class="stat-icon pickup-bg"><el-icon><Bicycle /></el-icon></div>
        <div class="stat-info">
          <p class="stat-title">今日揽收单量</p>
          <h3 class="stat-value text-success">{{ stats.todayPickup || 0 }}</h3>
        </div>
      </div>

      <div class="stat-card glass-card animate-slide-up" style="animation-delay: 0.3s">
        <div class="stat-icon delivery-bg"><el-icon><Box /></el-icon></div>
        <div class="stat-info">
          <p class="stat-title">今日派送单量</p>
          <h3 class="stat-value text-warning">{{ stats.todayDelivery || 0 }}</h3>
        </div>
      </div>

      <div class="stat-card glass-card animate-slide-up" style="animation-delay: 0.4s">
        <div class="stat-icon rating-bg"><el-icon><StarFilled /></el-icon></div>
        <div class="stat-info">
          <p class="stat-title">综合服务评分</p>
          <h3 class="stat-value text-danger">{{ stats.rating || '5.0' }}</h3>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <el-row :gutter="24">
      <el-col :span="16">
        <el-card class="glass-card chart-card animate-fade">
          <template #header>
            <div class="card-header">
              <span class="font-bold">近7日揽收/派件走势</span>
            </div>
          </template>
          <div ref="lineChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="glass-card chart-card animate-fade">
          <template #header>
            <div class="card-header">
              <span class="font-bold">今日工作状态比</span>
            </div>
          </template>
          <div ref="pieChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { Money, Bicycle, Box, StarFilled } from '@element-plus/icons-vue'
import request from '../../api/request'
import * as echarts from 'echarts'

const stats = ref({})
const lineChartRef = ref(null)
const pieChartRef = ref(null)
let lineChart = null
let pieChart = null

const fetchStats = async () => {
  try {
    const res = await request.get('/courier/stats/performance')
    stats.value = res.data
    initCharts(res.data.weeklyTrend)
  } catch (e) {
    console.error('获取绩效数据失败')
  }
}

const initCharts = (trendData) => {
  if (!trendData) return

  // Line Chart
  if (lineChartRef.value) {
    lineChart = echarts.init(lineChartRef.value)
    lineChart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['揽收单量', '派送单量'] },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', boundaryGap: false, data: trendData.map(d => d.day) },
      yAxis: { type: 'value' },
      series: [
        {
          name: '揽收单量',
          type: 'line',
          smooth: true,
          itemStyle: { color: '#10b981' },
          areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(16,185,129,0.3)' },
            { offset: 1, color: 'rgba(16,185,129,0.05)' }
          ])},
          data: trendData.map(d => d.pickup)
        },
        {
          name: '派送单量',
          type: 'line',
          smooth: true,
          itemStyle: { color: '#3b82f6' },
          areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(59,130,246,0.3)' },
            { offset: 1, color: 'rgba(59,130,246,0.05)' }
          ])},
          data: trendData.map(d => d.delivery)
        }
      ]
    })
  }

  // Pie Chart
  if (pieChartRef.value) {
    pieChart = echarts.init(pieChartRef.value)
    pieChart.setOption({
      tooltip: { trigger: 'item' },
      legend: { top: 'bottom' },
      series: [
        {
          name: '今日状态',
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: false,
          itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
          label: { show: false, position: 'center' },
          emphasis: {
            label: { show: true, fontSize: 20, fontWeight: 'bold' }
          },
          labelLine: { show: false },
          data: [
            { value: stats.value.todayPickup, name: '揽收', itemStyle: { color: '#10b981' } },
            { value: stats.value.todayDelivery, name: '派送', itemStyle: { color: '#3b82f6' } },
            { value: stats.value.totalExceptions || 0, name: '异常', itemStyle: { color: '#ef4444' } }
          ]
        }
      ]
    })
  }
}

const handleResize = () => {
  if (lineChart) lineChart.resize()
  if (pieChart) pieChart.resize()
}

onMounted(() => {
  fetchStats()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  if (lineChart) lineChart.dispose()
  if (pieChart) pieChart.dispose()
})
</script>

<style scoped>
.page-container {
  padding: 24px;
}

.stat-cards-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 24px;
  gap: 16px;
  background: #fff;
  border-radius: 16px;
  transition: transform 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 16px;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 28px;
  color: #fff;
}

.income-bg { background: linear-gradient(135deg, #60a5fa, #3b82f6); box-shadow: 0 4px 12px rgba(59,130,246,0.3); }
.pickup-bg { background: linear-gradient(135deg, #34d399, #10b981); box-shadow: 0 4px 12px rgba(16,185,129,0.3); }
.delivery-bg { background: linear-gradient(135deg, #fbbf24, #f59e0b); box-shadow: 0 4px 12px rgba(245,158,11,0.3); }
.rating-bg { background: linear-gradient(135deg, #f87171, #ef4444); box-shadow: 0 4px 12px rgba(239,68,68,0.3); }

.stat-info { display: flex; flex-direction: column; }
.stat-title { color: #64748b; font-size: 0.9rem; margin: 0 0 4px 0; font-weight: 500; }
.stat-value { font-size: 1.8rem; margin: 0; font-weight: 700; }

.text-primary { color: #3b82f6; }
.text-success { color: #10b981; }
.text-warning { color: #f59e0b; }
.text-danger { color: #ef4444; }

.chart-card {
  height: 400px;
  display: flex;
  flex-direction: column;
}

:deep(.el-card__body) {
  flex: 1;
  padding: 10px;
}

.chart-container {
  width: 100%;
  height: 100%;
  min-height: 300px;
}

.animate-slide-up { animation: slideUp 0.5s ease-out both; }
.animate-fade { animation: fadeIn 0.8s ease-out; }

@keyframes slideUp { from { opacity: 0; transform: translateY(20px); } to { opacity: 1; transform: translateY(0); } }
@keyframes fadeIn { from { opacity: 0; } to { opacity: 1; } }
</style>
