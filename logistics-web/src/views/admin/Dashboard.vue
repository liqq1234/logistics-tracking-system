<template>
  <div class="admin-dashboard-pro">
    <!-- 顶部数字展板 -->
    <div class="digital-header animate-slide-down">
      <div class="header-left">
        <h1 class="logo-text">智流物流·云监控中心</h1>
        <div class="live-indicator">
          <span class="dot"></span>
          LIVE 系统实效监控中
        </div>
      </div>
      <div class="header-right">
        <div class="time-box">{{ currentTime }}</div>
      </div>
    </div>

    <!-- 核心指标卡片 -->
    <div class="stats-row">
      <div v-for="item in coreStats" :key="item.label" class="stat-glass-card">
        <div class="card-glow"></div>
        <div class="stat-content">
          <span class="stat-label">{{ item.label }}</span>
          <div class="stat-value">
            <span class="number">{{ item.value }}</span>
            <span class="unit">{{ item.unit }}</span>
          </div>
          <div class="stat-footer" :class="item.trend > 0 ? 'up' : 'down'">
            <el-icon><CaretTop v-if="item.trend > 0" /><CaretBottom v-else /></el-icon>
            {{ Math.abs(item.trend) }}% 较昨日
          </div>
        </div>
      </div>
    </div>

    <!-- 主体内容区 -->
    <el-row :gutter="20" class="main-content mt-4">
      <!-- 左侧：全网热力地图 -->
      <el-col :span="14">
        <div class="map-container glass-card">
          <div class="card-title">全网订单地理分布热力图</div>
          <div id="china-map" class="map-chart"></div>
          <div class="map-legend">
            <div class="legend-item"><span class="dot high"></span> 核心枢纽</div>
            <div class="legend-item"><span class="dot mid"></span> 繁忙网点</div>
            <div class="legend-item"><span class="dot low"></span> 正常运行</div>
          </div>
        </div>
      </el-col>

      <!-- 右侧：趋势与比例 -->
      <el-col :span="10">
        <div class="right-stack">
          <div class="glass-card chart-box">
            <div class="card-title">全网货量波动趋势 (7D)</div>
            <div id="pro-trend-chart" style="height: 220px;"></div>
          </div>
          <div class="glass-card chart-box mt-4">
            <div class="card-title">物流履约订单漏斗</div>
            <div id="pro-funnel-chart" style="height: 220px;"></div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 底部：实时动态与运力预警 -->
    <el-row :gutter="20" class="mt-4 pb-4">
      <el-col :span="8">
        <div class="glass-card mini-card">
          <div class="card-title">实时物流流水</div>
          <div class="log-list">
            <div v-for="(log, idx) in recentLogs" :key="idx" class="log-item">
              <span class="log-time">{{ log.time }}</span>
              <span class="log-msg">{{ log.msg }}</span>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="glass-card mini-card">
          <div class="card-title">异常阻断预警</div>
          <div class="exception-alert">
            <div class="alert-icon"><el-icon><Warning /></el-icon></div>
            <div class="alert-info">
              <p class="alert-title">高危：包裹破损阻断 (3单)</p>
              <p class="alert-desc">需立即介入处理，防止投诉率上升</p>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="glass-card mini-card">
          <div class="card-title">今日运力负荷</div>
          <div class="fleet-load">
            <el-progress type="dashboard" :percentage="72" :color="progressColors" />
            <p class="load-text">干线资源占用率: <strong>72.5%</strong></p>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import request from '../../api/request'
import axios from 'axios'
import { CaretTop, CaretBottom, Warning } from '@element-plus/icons-vue'

const currentTime = ref(new Date().toLocaleTimeString())
const coreStats = ref([
  { label: '今日下单总数', value: '0', unit: '单', trend: 12.4 },
  { label: '实时派送中', value: '0', unit: '单', trend: -2.1 },
  { label: '紧急异常待办', value: '2', unit: '件', trend: 0 },
  { label: '今日累计签收', value: '0', unit: '单', trend: 8.5 }
])

const recentLogs = ref([
  { time: '16:45', msg: '快件 LS20240430001 已到达北京分拨中心' },
  { time: '16:42', msg: '快递员 张三 已揽收单号 LS20240430099' },
  { time: '16:38', msg: '单号 LS20240430023 客户签收成功' }
])

const progressColors = [
  { color: '#f56c6c', percentage: 20 },
  { color: '#e6a23c', percentage: 40 },
  { color: '#5cb87a', percentage: 60 },
  { color: '#1989fa', percentage: 80 },
  { color: '#6f7ad3', percentage: 100 },
]

let mapChart = null
let trendChart = null
let funnelChart = null
let timer = null

const initCharts = async () => {
  try {
    const res = await request.get('/admin/dashboard')
    const data = res.data

    // 更新核心指标
    coreStats.value[0].value = data.trend.counts.reduce((a, b) => a + b, 0)
    data.statusDistribution.forEach(s => {
      if (s.name === '正在派送') coreStats.value[1].value = s.value
      if (s.name === '已签收') coreStats.value[3].value = s.value
    })

    // 1. 地图初始化
    const chinaJsonRes = await axios.get('https://geo.datav.aliyun.com/areas_v3/bound/100000_full.json')
    echarts.registerMap('china', chinaJsonRes.data)
    
    mapChart = echarts.init(document.getElementById('china-map'))
    const mapData = (data.provinceData || []).map(i => ({
      name: i.province,
      value: i.count
    }))

    mapChart.setOption({
      tooltip: { trigger: 'item', backgroundColor: 'rgba(15, 23, 42, 0.9)', borderColor: '#1e40af', textStyle: { color: '#fff' } },
      visualMap: {
        min: 0, max: 100, left: 'left', top: 'bottom', text: ['高', '低'],
        calculable: true, inRange: { color: ['#e0f2fe', '#3b82f6', '#1e3a8a'] }
      },
      series: [{
        name: '订单量',
        type: 'map', map: 'china',
        label: { show: false },
        itemStyle: { areaColor: '#f1f5f9', borderColor: '#cbd5e1' },
        emphasis: { itemStyle: { areaColor: '#bfdbfe' }, label: { show: true, color: '#1e3a8a' } },
        data: mapData
      }]
    })

    // 2. 趋势图
    trendChart = echarts.init(document.getElementById('pro-trend-chart'))
    trendChart.setOption({
      grid: { top: 20, left: 40, right: 20, bottom: 30 },
      xAxis: { type: 'category', data: data.trend.dates, axisLabel: { color: '#64748b', fontSize: 10 } },
      yAxis: { type: 'value', splitLine: { lineStyle: { type: 'dashed', color: '#e2e8f0' } } },
      series: [{
        data: data.trend.counts, type: 'line', smooth: true,
        lineStyle: { width: 4, color: '#3b82f6' },
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(59, 130, 246, 0.3)' }, { offset: 1, color: 'rgba(59, 130, 246, 0)' }]) }
      }]
    })

    // 3. 漏斗图
    funnelChart = echarts.init(document.getElementById('pro-funnel-chart'))
    funnelChart.setOption({
      tooltip: { trigger: 'item' },
      series: [{
        type: 'funnel', left: '10%', width: '80%',
        label: { position: 'inside', color: '#fff' },
        data: data.funnelData.map((i, idx) => ({ ...i, itemStyle: { color: ['#1e40af', '#3b82f6', '#0ea5e9', '#22d3ee', '#94a3b8'][idx] } }))
      }]
    })

  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  nextTick(initCharts)
  timer = setInterval(() => {
    currentTime.value = new Date().toLocaleTimeString()
  }, 1000)
  window.addEventListener('resize', () => {
    mapChart?.resize()
    trendChart?.resize()
    funnelChart?.resize()
  })
})

onUnmounted(() => {
  clearInterval(timer)
  mapChart?.dispose()
  trendChart?.dispose()
  funnelChart?.dispose()
})
</script>

<style scoped>
.admin-dashboard-pro {
  padding: 24px;
  background: #f8fafc;
  min-height: calc(100vh - 60px);
}

.digital-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.logo-text {
  font-size: 24px;
  font-weight: 900;
  background: linear-gradient(135deg, #1e40af 0%, #3b82f6 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  margin: 0;
}

.live-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #64748b;
  margin-top: 4px;
}

.dot {
  width: 8px; height: 8px;
  background: #10b981;
  border-radius: 50%;
  box-shadow: 0 0 8px #10b981;
  animation: blink 1.5s infinite;
}

@keyframes blink { 0% { opacity: 1; } 50% { opacity: 0.4; } 100% { opacity: 1; } }

.time-box {
  font-family: 'Fira Code', monospace;
  font-weight: 700;
  color: #1e293b;
  padding: 8px 16px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.1);
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.stat-glass-card {
  position: relative;
  background: #fff;
  padding: 24px;
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.7);
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.card-glow {
  position: absolute;
  top: -50%; left: -50%;
  width: 200%; height: 200%;
  background: radial-gradient(circle at 50% 50%, rgba(59, 130, 246, 0.05) 0%, transparent 50%);
}

.stat-label { font-size: 14px; color: #64748b; }
.stat-value { margin: 12px 0; display: flex; align-items: baseline; gap: 4px; }
.number { font-size: 32px; font-weight: 800; color: #1e293b; }
.unit { font-size: 14px; color: #94a3b8; }
.stat-footer { font-size: 12px; display: flex; align-items: center; gap: 4px; }
.stat-footer.up { color: #059669; }
.stat-footer.down { color: #dc2626; }

.glass-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  border: 1px solid rgba(255, 255, 255, 0.7);
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.05);
}

.card-title { font-size: 16px; font-weight: 700; color: #1e293b; margin-bottom: 16px; }

.map-container { height: 480px; position: relative; }
.map-chart { height: 400px; width: 100%; }

.map-legend {
  position: absolute;
  bottom: 20px; left: 20px;
  display: flex; flex-direction: column; gap: 8px;
}
.legend-item { display: flex; align-items: center; gap: 8px; font-size: 12px; color: #64748b; }
.legend-item .dot { width: 10px; height: 10px; box-shadow: none; animation: none; }
.dot.high { background: #1e3a8a; }
.dot.mid { background: #3b82f6; }
.dot.low { background: #e0f2fe; }

.right-stack { display: flex; flex-direction: column; gap: 20px; }
.chart-box { height: 260px; }

.mini-card { height: 180px; }

.log-list { display: flex; flex-direction: column; gap: 8px; }
.log-item { font-size: 12px; display: flex; gap: 12px; }
.log-time { color: #94a3b8; font-family: monospace; }
.log-msg { color: #475569; }

.exception-alert {
  display: flex; gap: 16px; align-items: center; padding: 12px;
  background: #fff1f2; border-radius: 12px; border: 1px solid #fecaca;
}
.alert-icon { font-size: 24px; color: #e11d48; }
.alert-title { font-weight: 700; color: #9f1239; font-size: 14px; margin: 0; }
.alert-desc { font-size: 12px; color: #e11d48; margin: 4px 0 0; }

.fleet-load { text-align: center; }
.load-text { font-size: 13px; color: #64748b; margin-top: 8px; }

.animate-slide-down { animation: slideDown 0.6s cubic-bezier(0.16, 1, 0.3, 1); }
@keyframes slideDown { from { transform: translateY(-20px); opacity: 0; } to { transform: translateY(0); opacity: 1; } }
.mt-4 { margin-top: 20px; }
.pb-4 { padding-bottom: 20px; }
</style>
