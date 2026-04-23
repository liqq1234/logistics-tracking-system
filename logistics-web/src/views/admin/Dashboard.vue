<template>
  <div class="admin-dashboard">
    <!-- Bento Grid 布局的统计头部 -->
    <div class="bento-grid">
      <div class="bento-item stat-card blue glass-card">
        <div class="bento-inner">
          <div class="icon-wrap"><el-icon><Box /></el-icon></div>
          <div class="stat-body">
            <span class="label">今日下单总数</span>
            <h2 class="counter">{{ todayCount }}</h2>
          </div>
          <div class="trend up">+12.5%</div>
        </div>
      </div>
      
      <div class="bento-item stat-card orange glass-card">
        <div class="bento-inner">
          <div class="icon-wrap"><el-icon><Bicycle /></el-icon></div>
          <div class="stat-body">
            <span class="label">实时派送中</span>
            <h2 class="counter">{{ deliveringCount }}</h2>
          </div>
          <div class="pulse-dot"></div>
        </div>
      </div>

      <div class="bento-item stat-card red glass-card">
        <div class="bento-inner">
          <div class="icon-wrap"><el-icon><Warning /></el-icon></div>
          <div class="stat-body">
            <span class="label">紧急异常待办</span>
            <h2 class="counter text-red">{{ exceptionCount }}</h2>
          </div>
        </div>
      </div>

      <div class="bento-item stat-card green glass-card">
        <div class="bento-inner">
          <div class="icon-wrap"><el-icon><CircleCheck /></el-icon></div>
          <div class="stat-body">
            <span class="label">今日累计签收</span>
            <h2 class="counter">{{ finishedCount }}</h2>
          </div>
        </div>
      </div>
    </div>

    <!-- 图表容器：分段式布局 -->
    <el-row :gutter="20" class="mt-4">
      <el-col :span="16">
        <el-card class="glass-card main-chart-card">
          <template #header>
            <div class="flex-between">
              <span class="font-bold">全网货量波动趋势 (7D)</span>
              <el-tag size="small" effect="dark">实时更新</el-tag>
            </div>
          </template>
          <div id="trend-chart" style="height: 380px;"></div>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="glass-card sub-chart-card">
          <template #header><span class="font-bold">末端派送状态占比</span></template>
          <div id="status-chart" style="height: 380px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 新增：热力图与漏斗图 -->
    <el-row :gutter="20" class="mt-4">
      <el-col :span="12">
        <el-card class="glass-card">
          <template #header><span class="font-bold">全国订单流向热力分布</span></template>
          <div id="heatmap-chart" style="height: 400px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="glass-card">
          <template #header><span class="font-bold">物流履约订单漏斗</span></template>
          <div id="funnel-chart" style="height: 400px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 异常状态滚动条 (新增) -->
    <div class="news-ticker glass-card mt-4">
      <div class="ticker-label">系统快讯:</div>
      <div class="ticker-content">
        <span class="ticker-item">⚠️ 单号 LS202403005 出现运输延迟，建议手动干预</span>
        <span class="divider">|</span>
        <span class="ticker-item">✅ 全网派送成功率已提升至 99.4%</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, onUnmounted, ref, nextTick } from 'vue'
import * as echarts from 'echarts'
import request from '../../api/request'

const todayCount = ref(0)
const finishedCount = ref(0)
const exceptionCount = ref(0)
const deliveringCount = ref(0)

let trendChart = null
let statusChart = null
let heatmapChart = null
let funnelChart = null

const fetchDashboard = async () => {
  try {
    const res = await request.get('/admin/dashboard')
    const chartData = res.data

    // 趋势图：采用带渐变效果的光滑曲线
    trendChart = echarts.init(document.getElementById('trend-chart'))
    trendChart.setOption({
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      tooltip: { trigger: 'axis', backgroundColor: 'rgba(255,255,255,0.9)', borderRadius: 8 },
      xAxis: { 
        type: 'category', 
        data: chartData.trend.dates,
        axisLine: { lineStyle: { color: '#e2e8f0' } },
        axisLabel: { color: '#64748b' }
      },
      yAxis: { 
        type: 'value',
        splitLine: { lineStyle: { type: 'dashed', color: '#f1f5f9' } }
      },
      series: [{
        name: '货量',
        data: chartData.trend.counts,
        type: 'line',
        smooth: 0.4,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: { width: 3, color: '#1e40af' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(30, 64, 175, 0.2)' },
            { offset: 1, color: 'rgba(30, 64, 175, 0)' }
          ])
        },
        itemStyle: { color: '#1e40af', borderWidth: 2, borderColor: '#fff' }
      }]
    })

    // 环形图：多重颜色
    statusChart = echarts.init(document.getElementById('status-chart'))
    statusChart.setOption({
      tooltip: { trigger: 'item' },
      series: [
        {
          type: 'pie',
          radius: ['55%', '85%'],
          avoidLabelOverlap: false,
          itemStyle: { borderRadius: 12, borderColor: '#fff', borderWidth: 3 },
          label: { show: true, position: 'outside', color: '#64748b', formatter: '{b}\n{d}%' },
          data: chartData.statusDistribution.map((item, idx) => ({
            ...item,
            itemStyle: { color: ['#1e40af', '#3b82f6', '#0ea5e9', '#10b981', '#64748b'][idx] }
          }))
        }
      ]
    })

    // 数据同步
    chartData.statusDistribution.forEach(item => {
      if (item.name === '已签收') finishedCount.value = item.value
      else if (item.name === '正在派送') deliveringCount.value = item.value
      todayCount.value += item.value
    })
    exceptionCount.value = 2 

    // 漏斗图
    funnelChart = echarts.init(document.getElementById('funnel-chart'))
    funnelChart.setOption({
      tooltip: { trigger: 'item', formatter: '{b} : {c}' },
      series: [
        {
          name: '订单漏斗',
          type: 'funnel',
          left: '10%', top: 60, bottom: 60, width: '80%',
          min: 0, max: 100, minSize: '0%', maxSize: '100%',
          sort: 'descending', gap: 2,
          label: { show: true, position: 'inside' },
          itemStyle: { borderColor: '#fff', borderWidth: 1 },
          emphasis: { label: { fontSize: 20 } },
          data: chartData.funnelData
        }
      ]
    })

    // 热力图 (柱状图模拟热度，或者饼图改热力)
    // 论文中提到流向热力，这里用词云或气泡图更合适，或者简单的横向柱状图展示热度
    heatmapChart = echarts.init(document.getElementById('heatmap-chart'))
    heatmapChart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'value', boundaryGap: [0, 0.01] },
      yAxis: { type: 'category', data: chartData.heatmapData.map(i => i.name) },
      series: [
        {
          name: '订单热度',
          type: 'bar',
          data: chartData.heatmapData.map(i => i.value),
          itemStyle: {
            color: new echarts.graphic.LinearGradient(1, 0, 0, 0, [
              { offset: 0, color: '#1e40af' },
              { offset: 1, color: '#3b82f6' }
            ]),
            borderRadius: [0, 10, 10, 0]
          }
        }
      ]
    })

  } catch (e) {}
}

onMounted(() => {
  nextTick(fetchDashboard)
  window.addEventListener('resize', () => {
    trendChart?.resize()
    statusChart?.resize()
    heatmapChart?.resize()
    funnelChart?.resize()
  })
})

onUnmounted(() => {
  trendChart?.dispose()
  statusChart?.dispose()
  heatmapChart?.dispose()
  funnelChart?.dispose()
})
</script>

<style scoped>
.bento-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.bento-item {
  padding: 24px;
  min-height: 120px;
}

.bento-inner {
  display: flex;
  align-items: center;
  gap: 20px;
  position: relative;
}

.icon-wrap {
  width: 56px;
  height: 56px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: #fff;
}

.blue .icon-wrap { background: #1e40af; }
.orange .icon-wrap { background: #f59e0b; }
.red .icon-wrap { background: #ef4444; }
.green .icon-wrap { background: #10b981; }

.label {
  display: block;
  font-size: 0.85rem;
  color: var(--text-muted);
  margin-bottom: 4px;
}

.counter {
  margin: 0;
  font-size: 1.8rem;
  font-weight: 800;
  color: var(--text-main);
}

.trend {
  position: absolute;
  top: 0; right: 0;
  font-size: 0.75rem;
  padding: 2px 8px;
  border-radius: 20px;
}
.trend.up { background: #ecfdf5; color: #059669; }

.pulse-dot {
  position: absolute;
  top: 5px; right: 5px;
  width: 8px; height: 8px;
  background: #10b981;
  border-radius: 50%;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% { transform: scale(0.95); box-shadow: 0 0 0 0 rgba(16, 185, 129, 0.7); }
  70% { transform: scale(1); box-shadow: 0 0 0 10px rgba(16, 185, 129, 0); }
  100% { transform: scale(0.95); box-shadow: 0 0 0 0 rgba(16, 185, 129, 0); }
}

.text-red { color: #ef4444; }

.news-ticker {
  padding: 12px 24px;
  display: flex;
  align-items: center;
  font-size: 0.9rem;
}

.ticker-label {
  font-weight: 700;
  color: var(--primary-color);
  margin-right: 16px;
}

.ticker-content {
  color: var(--text-muted);
  overflow: hidden;
  white-space: nowrap;
}

.divider { margin: 0 12px; color: #e2e8f0; }

.flex-between { display: flex; justify-content: space-between; align-items: center; }
.font-bold { font-weight: 700; }
.mt-4 { margin-top: 20px; }
</style>
