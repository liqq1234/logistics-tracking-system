<template>
  <div class="trace-detail-container animate-fade">
    <div class="floating-header glass-card">
      <el-page-header @back="$router.push('/')">
        <template #content>
          <div class="header-content">
            <span class="order-label">运单号识别：</span>
            <span class="order-no mono-font">{{ orderNo }}</span>
            <el-tag v-if="orderInfo.isException" type="danger" effect="dark" size="small" class="pulse ml-2">❗ 路线异常</el-tag>
          </div>
        </template>
      </el-page-header>
    </div>

    <div class="content-body" v-loading="loading">
      <el-row :gutter="24">
        <!-- 左侧物流信息流 -->
        <el-col :span="9">
          <div class="timeline-wrapper glass-card custom-scrollbar">
            <div class="status-summary mb-6">
              <div class="status-title">
                <el-icon :class="statusIconClass"><component :is="statusIconComponent" /></el-icon>
                <span>{{ statusTitle }}</span>
              </div>
              <p class="status-desc">{{ statusSubTitle }}</p>
            </div>
            
            <el-timeline v-if="traceList.length > 0">
              <el-timeline-item
                v-for="(trace, index) in traceList"
                :key="index"
                :type="index === 0 ? 'primary' : ''"
                :size="index === 0 ? 'large' : 'normal'"
                :hollow="index !== 0"
                placement="top"
              >
                <div class="trace-node-card glass-card">
                  <div class="node-time">{{ formatTime(trace.happenTime) }}</div>
                  <h4 :class="{'text-danger': trace.actionType.includes('异常')}" class="node-action">
                    {{ trace.actionType }}
                  </h4>
                  <p class="node-desc">{{ trace.nodeDesc }}</p>
                  <div class="node-footer">
                    <el-avatar :size="18" icon="UserFilled" />
                    <span>执行人: {{ trace.operatorName }}</span>
                  </div>
                </div>
              </el-timeline-item>
            </el-timeline>
            <el-empty v-else description="暂无全网物流轨迹" />
          </div>
        </el-col>

        <!-- 右侧地图展示 -->
        <el-col :span="15">
          <div class="map-wrapper glass-card">
            <div id="map-container"></div>
            <div class="map-overlay-panel glass-card">
              <div class="panel-item">
                <el-icon color="#3b82f6"><Promotion /></el-icon>
                <span>实时地理网格可视化</span>
              </div>
              <div class="divider"></div>
              <div class="panel-item">
                <span class="label">节点数:</span>
                <span class="val">{{ mapPoints.length }}</span>
              </div>
            </div>
            
            <div class="map-legend glass-card">
              <div class="legend-item"><span class="dot origin"></span><span>揽收地</span></div>
              <div class="legend-item"><span class="dot current"></span><span>即时位</span></div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, computed, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { Finished, Bicycle, Ship, WarningFilled, Promotion, Location, UserFilled } from '@element-plus/icons-vue'
import request from '../api/request'
import dayjs from 'dayjs'
import AMapLoader from '@amap/amap-jsapi-loader'

const route = useRoute()
// 清洗 URL 参数，移除零宽空格等不可见字符
const orderNo = ref(route.params.id ? route.params.id.trim().replace(/[\u200b-\u200d\ufeff]/g, '') : '')
const loading = ref(true)
const orderInfo = ref({})
const traceList = ref([])
const mapPoints = ref([])

let map = null
let polyline = null

const statusIconComponent = computed(() => {
  if (orderInfo.value.isException) return WarningFilled
  if (orderInfo.value.status === 4) return Finished
  if (orderInfo.value.status === 3) return Bicycle
  return Ship
})

const statusIconClass = computed(() => {
  if (orderInfo.value.isException) return 'icon-error'
  return orderInfo.value.status === 4 ? 'icon-success' : 'icon-active'
})

const statusTitle = computed(() => {
  const names = ['指令接收中', '揽收中心签入', '干线运输中', '末端派送中', '全单已投递']
  return names[orderInfo.value.status] || '查询中...'
})

const statusSubTitle = computed(() => {
  if (orderInfo.value.isException) return '检测到异常阻断，后台调度正在介入干预。'
  if (orderInfo.value.status === 4) return '货物已安全送达。点击评价告诉我们您的感受。'
  return '包裹正按照最优路由加速推进中。'
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request.get(`/trace/query/${orderNo.value}`)
    const data = res.data || {}
    orderInfo.value = data
    traceList.value = data.traces ? [...data.traces].reverse() : []
    mapPoints.value = data.mapPoints || []
    initMap()
  } catch (e) {
  } finally {
    loading.value = false
  }
}

const initMap = async () => {
  try {
    console.log('--- AMap Debug ---')
    console.log('All Env Vars:', import.meta.env)
    const key = import.meta.env.VITE_AMAP_KEY
    console.log('Detected Key:', key)
    if (!key) {
      console.error('高德地图加载失败：环境变量 VITE_AMAP_KEY 未定义。请确保 .env 文件中存在该属性并已重启开发服务器。')
      return
    }

    // 设置安全密钥
    window._AMapSecurityConfig = {
      securityJsCode: import.meta.env.VITE_AMAP_SECURITY_CODE || '0b284724c0d024dccbbddc5d5d85264b',
    }
    
    // 加载高德地图 API
    const AMap = await AMapLoader.load({
      key: key,
      version: '2.0',
      plugins: ['AMap.Polyline', 'AMap.Marker', 'AMap.Polygon']
    })

    nextTick(() => {
      map = new AMap.Map('map-container', {
        zoom: 11,
        center: [116.397428, 39.90923], 
        viewMode: '3D',
        pitch: 45
      })

      if (mapPoints.value.length > 0) {
        const path = mapPoints.value.map(p => [p.lng, p.lat])
        
        polyline = new AMap.Polyline({
          path: path,
          isOutline: true,
          outlineColor: 'rgba(255,255,255,0.8)',
          borderWeight: 2,
          strokeColor: "#2563eb", 
          strokeOpacity: 1,
          strokeWeight: 5,
          strokeStyle: "solid",
          lineJoin: 'round',
          showDir: true
        })
        map.add(polyline)
        map.setFitView()

        if (path.length > 0) {
          // 起点标记
          new AMap.Marker({
            position: path[0],
            offset: new AMap.Pixel(-10, -10),
            content: '<div class="map-dot origin"></div>',
            map: map
          })
          // 终点标记
          new AMap.Marker({
            position: path[path.length - 1],
            offset: new AMap.Pixel(-12, -12),
            content: '<div class="map-dot current"></div>',
            map: map
          })
        }

        // 新增：渲染地理网格图层 (Geographic Grid Visualization)
        renderGrid(AMap, path)
      }
    })
  } catch (error) {
    console.error('高德地图加载失败：', error)
  }
}


const formatTime = (time) => dayjs(time).format('MM-DD HH:mm')

/**
 * 渲染科技感地理网格 (模拟地理围栏与网格化管理)
 */
const renderGrid = (AMap, path) => {
  if (path.length === 0) return
  
  const bounds = map.getBounds()
  const northEast = bounds.getNorthEast()
  const southWest = bounds.getSouthWest()
  
  const lngStep = 0.05
  const latStep = 0.05
  
  // 在当前视野内生成网格线以体现“网格化追踪”概念
  for (let lng = Math.floor(southWest.lng / lngStep) * lngStep; lng <= northEast.lng; lng += lngStep) {
    new AMap.Polyline({
      path: [[lng, southWest.lat], [lng, northEast.lat]],
      strokeColor: 'rgba(37, 99, 235, 0.1)',
      strokeWeight: 1,
      map: map
    })
  }
  for (let lat = Math.floor(southWest.lat / latStep) * latStep; lat <= northEast.lat; lat += latStep) {
    new AMap.Polyline({
      path: [[southWest.lng, lat], [northEast.lng, lat]],
      strokeColor: 'rgba(37, 99, 235, 0.1)',
      strokeWeight: 1,
      map: map
    })
  }

  // 为路径上的关键节点增加“活性网格”高亮
  path.forEach((point, index) => {
    if (index % 2 === 0) { // 抽样显示，避免太密
      const square = [
        [point[0] - 0.005, point[1] - 0.005],
        [point[0] + 0.005, point[1] - 0.005],
        [point[0] + 0.005, point[1] + 0.005],
        [point[0] - 0.005, point[1] + 0.005]
      ]
      new AMap.Polygon({
        path: square,
        fillColor: '#2563eb',
        fillOpacity: 0.05,
        strokeColor: '#2563eb',
        strokeWeight: 1,
        strokeOpacity: 0.2,
        map: map
      })
    }
  })
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.trace-detail-container { padding: 32px; background: #f8fafc; min-height: 100vh; }

.floating-header { padding: 16px 24px; margin-bottom: 24px; border-radius: 20px; }
.header-content { display: flex; align-items: center; }
.order-label { color: var(--text-muted); font-size: 0.9rem; }
.order-no { font-weight: 700; color: var(--primary-color); font-size: 1.1rem; }

.content-body { margin-top: 24px; }

.timeline-wrapper { padding: 24px; height: calc(100vh - 200px); overflow-y: auto; }

.status-summary { text-align: center; padding: 20px; border-radius: 16px; background: rgba(37, 99, 235, 0.05); }
.status-title { display: flex; align-items: center; justify-content: center; gap: 12px; font-size: 1.4rem; font-weight: 800; color: var(--text-main); margin-bottom: 8px; }
.status-desc { font-size: 0.9rem; color: var(--text-muted); }

.icon-active { color: #2563eb; }
.icon-success { color: #10b981; }
.icon-error { color: #ef4444; }

.trace-node-card { padding: 16px; border: none; margin-bottom: 8px; }
.node-time { font-size: 0.75rem; color: var(--primary-color); font-weight: 700; margin-bottom: 4px; }
.node-action { font-size: 0.95rem; margin-bottom: 6px; }
.node-desc { font-size: 0.85rem; color: var(--text-muted); line-height: 1.4; }
.node-footer { display: flex; align-items: center; gap: 6px; margin-top: 10px; font-size: 0.75rem; color: var(--text-muted); border-top: 1px dotted var(--border-light); padding-top: 8px; }

.map-wrapper { height: calc(100vh - 200px); position: relative; overflow: hidden; }
#map-container { width: 100%; height: 100%; }

.map-overlay-panel { 
  position: absolute; top: 20px; left: 20px; z-index: 10;
  display: flex; align-items: center; gap: 16px; padding: 12px 20px; border-radius: 30px;
}
.panel-item { display: flex; align-items: center; gap: 8px; font-size: 0.85rem; font-weight: 600; }
.panel-item .label { color: var(--text-muted); }
.divider { width: 1px; height: 16px; background: var(--border-light); }

.map-legend { position: absolute; bottom: 20px; right: 20px; z-index: 10; padding: 12px; border-radius: 12px; display: flex; flex-direction: column; gap: 8px; }
.legend-item { display: flex; align-items: center; gap: 8px; font-size: 0.75rem; font-weight: 600; }
.dot { width: 10px; height: 10px; border-radius: 50%; }
.dot.origin { background: #64748b; }
.dot.current { background: #2563eb; box-shadow: 0 0 10px #2563eb; }

.map-dot { width: 20px; height: 20px; border-radius: 50%; border: 3px solid #fff; }
.map-dot.origin { background: #64748b; }
.map-dot.current { background: #2563eb; box-shadow: 0 0 15px #2563eb; }

.pulse { animation: pulse-shadow 2s infinite; }
@keyframes pulse-shadow { 0% { box-shadow: 0 0 0 0 rgba(239, 68, 68, 0.4); } 70% { box-shadow: 0 0 0 10px rgba(239, 68, 68, 0); } 100% { box-shadow: 0 0 0 0 rgba(239, 68, 68, 0); } }

.mono-font { font-family: 'Fira Code', monospace; }
.text-danger { color: #ef4444; }
.ml-2 { margin-left: 8px; }
.mb-6 { margin-bottom: 24px; }
.animate-fade { animation: fadeIn 0.8s ease-out; }
@keyframes fadeIn { from { opacity: 0; } to { opacity: 1; } }

/* Custom Scrollbar */
.custom-scrollbar::-webkit-scrollbar { width: 4px; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: var(--border-light); border-radius: 10px; }
</style>
