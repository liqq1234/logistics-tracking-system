<template>
  <div class="trace-detail-container animate-fade">
    <div class="floating-header glass-card">
      <el-page-header @back="$router.push('/')">
        <template #content>
          <div class="header-content">
            <span class="order-label">运单号识别：</span>
            <span class="order-no mono-font">{{ orderNo }}</span>
            <el-tag v-if="orderInfo.routingCode" type="warning" effect="dark" size="small" class="ml-2 pulse-warning">
              <el-icon><Guide /></el-icon> {{ orderInfo.routingCode }}
            </el-tag>
            <el-tag v-if="orderInfo.isException" type="danger" effect="dark" size="small" class="pulse ml-2">❗ 路线异常</el-tag>
          </div>
          <!-- 智能 ETA 显示 (新增) -->
          <div v-if="etaText" class="eta-container animate-fade mt-2">
            <el-tag effect="plain" type="success" size="large">
              <el-icon><Timer /></el-icon> 智能预测：距终点 <strong>{{ distanceText }}</strong>，预计行驶 <strong>{{ etaText }}</strong>
            </el-tag>
          </div>

          <!-- 提货柜取件码超大高亮展示 -->
          <div v-if="pickupCode" class="mt-4 animate-fade">
            <el-alert
              type="success"
              :closable="false"
              show-icon
              effect="dark"
            >
              <template #title>
                <div style="font-size: 16px; display: flex; align-items: center; gap: 10px;">
                  包裹已放置于智能提货柜！取件码：
                  <span style="font-size: 24px; font-weight: 800; letter-spacing: 4px; font-family: monospace;">{{ pickupCode }}</span>
                </div>
              </template>
            </el-alert>
          </div>
          
          <!-- 工业级物流信息面板 (方案A) -->
          <div class="industrial-info-panel mt-4" v-if="orderInfo.deliveryType">
            <el-descriptions :column="4" size="small" border class="glass-desc">
              <el-descriptions-item label="物流产品" label-class-name="my-label">
                <el-tag size="small" type="primary">{{ orderInfo.deliveryType || '经济件' }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="包裹体积" label-class-name="my-label">
                {{ orderInfo.volume ? orderInfo.volume + ' m³' : '未测算' }}
              </el-descriptions-item>
              <el-descriptions-item label="预估运费" label-class-name="my-label">
                <strong class="text-danger">¥{{ orderInfo.freightFee?.toFixed(2) || '0.00' }}</strong> 
                <span class="text-xs text-muted">({{ orderInfo.paymentMethod }})</span>
              </el-descriptions-item>
              <el-descriptions-item v-if="orderInfo.status === 4" label="签收凭证" label-class-name="my-label">
                <el-tag size="small" type="success">{{ orderInfo.signType || '系统自动签收' }}</el-tag>
              </el-descriptions-item>
            </el-descriptions>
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
                  <div v-if="trace.carrierVehicle" class="mt-1 mb-1">
                    <el-tag size="small" effect="plain" type="primary">
                      <el-icon><Van /></el-icon> 承运车辆: <span class="mono-font">{{ trace.carrierVehicle }}</span>
                    </el-tag>
                  </div>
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
import { Finished, Bicycle, Ship, WarningFilled, Promotion, Location, UserFilled, Timer, Guide, Van } from '@element-plus/icons-vue'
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

// 新增：智能 ETA 状态
const etaText = ref('')
const distanceText = ref('')

// 新增：提取提货柜取件码
const pickupCode = computed(() => {
  const dropTrace = traceList.value.find(t => t.actionType === '代投签收')
  if (dropTrace && dropTrace.nodeDesc) {
    const match = dropTrace.nodeDesc.match(/取件码：(\d{6})/)
    if (match) return match[1]
  }
  return null
})

let map = null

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
    const res = await request.get(`/api/trace/query/${orderNo.value}`)
    const data = res.data || {}
    orderInfo.value = data
    traceList.value = data.traces || []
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
    
    // 加载高德地图 API (引入 Driving 插件)
    const AMap = await AMapLoader.load({
      key: key,
      version: '2.0',
      plugins: ['AMap.Driving', 'AMap.Marker', 'AMap.Polygon']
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
        
        if (path.length >= 2) {
          // 方案二：使用真实的驾车/货车路径规划 API
          const driving = new AMap.Driving({
            map: map,
            hideMarkers: true, // 我们自定义起点终点样式
            showTraffic: true, // 显示实时路况（红绿黄）
            autoFitView: true
          })

          const startLngLat = new AMap.LngLat(path[0][0], path[0][1])
          const endLngLat = new AMap.LngLat(path[path.length - 1][0], path[path.length - 1][1])
          
          let waypoints = []
          if (path.length > 2) {
             waypoints = path.slice(1, path.length - 1).map(p => new AMap.LngLat(p[0], p[1]))
          }

          driving.search(startLngLat, endLngLat, { waypoints }, (status, result) => {
            if (status === 'complete') {
              const route = result.routes[0]
              // 计算 ETA (Estimated Time of Arrival)
              distanceText.value = (route.distance / 1000).toFixed(1) + ' 公里'
              
              const hours = Math.floor(route.time / 3600)
              const minutes = Math.floor((route.time % 3600) / 60)
              if (hours > 0) {
                etaText.value = `${hours}小时 ${minutes}分钟`
              } else {
                etaText.value = `${minutes}分钟`
              }
            } else {
              console.log('路径规划失败，可能因测试坐标跨海或无法驾车到达', result)
            }
          })
        }

        if (mapPoints.value.length > 0) {
          mapPoints.value.forEach((point, index) => {
            let content = ''
            let offset = new AMap.Pixel(-15, -15)
            let zIndex = 100
            
            if (index === 0) {
              content = `<div class="custom-marker origin-marker"><span class="icon">📦</span><span class="label">发件地</span></div>`
              offset = new AMap.Pixel(-25, -45)
            } else if (index === mapPoints.value.length - 1) {
              content = `<div class="custom-marker truck-marker pulse-truck"><span class="icon">🚚</span><span class="label">当前位置</span></div>`
              offset = new AMap.Pixel(-30, -50)
              zIndex = 999
            } else {
              const action = point.actionType || ''
              if (action.includes('中转') || action.includes('分拨') || action.includes('到达')) {
                content = `<div class="custom-marker hub-marker"><span class="icon">🏭</span><span class="label">中转仓</span></div>`
                offset = new AMap.Pixel(-25, -40)
              } else {
                content = '<div class="map-dot origin"></div>'
                offset = new AMap.Pixel(-10, -10)
              }
            }
            
            new AMap.Marker({
              position: [point.lng, point.lat],
              offset: offset,
              content: content,
              zIndex: zIndex,
              map: map
            })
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

.pulse-warning { animation: pulse-warning-shadow 2s infinite; }
@keyframes pulse-warning-shadow { 0% { box-shadow: 0 0 0 0 rgba(245, 158, 11, 0.4); } 70% { box-shadow: 0 0 0 10px rgba(245, 158, 11, 0); } 100% { box-shadow: 0 0 0 0 rgba(245, 158, 11, 0); } }

/* Custom Map Markers */
.custom-marker { display: flex; flex-direction: column; align-items: center; justify-content: center; width: 50px; }
.custom-marker .icon { font-size: 28px; filter: drop-shadow(0 4px 6px rgba(0,0,0,0.3)); margin-bottom: 2px; }
.custom-marker .label { font-size: 10px; font-weight: 700; padding: 2px 6px; border-radius: 4px; color: white; white-space: nowrap; box-shadow: 0 2px 4px rgba(0,0,0,0.2); }

.origin-marker .label { background: #64748b; }
.hub-marker .label { background: #f59e0b; }
.truck-marker .icon { font-size: 36px; }
.truck-marker .label { background: #2563eb; }

.pulse-truck { animation: float-truck 2s ease-in-out infinite; }
@keyframes float-truck { 0% { transform: translateY(0); } 50% { transform: translateY(-10px); } 100% { transform: translateY(0); } }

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
