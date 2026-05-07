<template>
  <div class="courier-tasks animate-fade">
    <div class="header-section mb-6">
      <div class="flex-between">
        <div>
          <h2 class="text-gradient">快递员执勤终端</h2>
          <p class="text-muted">当前归属节点：<el-tag size="small" effect="plain">{{ stationName }}</el-tag></p>
        </div>
        <div class="status-tabs glass-card p-1">
          <el-radio-group v-model="taskType" size="default" @change="fetchTasks">
            <el-radio-button value="pickup">
              <el-icon class="mr-1"><Memo /></el-icon> 待揽收
            </el-radio-button>
            <el-radio-button value="transit">
              <el-icon class="mr-1"><Promotion /></el-icon> 运输中
            </el-radio-button>
            <el-radio-button value="delivery">
              <el-icon class="mr-1"><Ship /></el-icon> 待派送
            </el-radio-button>
            <el-radio-button value="finished">
              <el-icon class="mr-1"><SuccessFilled /></el-icon> 已完成
            </el-radio-button>
          </el-radio-group>
        </div>
      </div>
    </div>

    <!-- 任务流水表格区 -->
    <el-card class="glass-card main-list-card">
      <el-table :data="tasks" v-loading="loading" class="premium-table">
        <el-table-column label="任务详单" min-width="220">
          <template #default="{ row }">
            <div class="task-info">
              <div class="flex-items-center">
                <span class="order-no mono-font">{{ row.orderNo }}</span>
                <el-tag v-if="row.routingCode" size="small" type="warning" effect="dark" class="ml-2 routing-code">
                  <el-icon><Guide /></el-icon> {{ row.routingCode }}
                </el-tag>
              </div>
              <div class="tag-row mt-1">
                <el-tag v-if="row.isAutoAssign" size="mini" type="primary" effect="light">系统指派</el-tag>
                <el-tag v-else size="mini" type="success" effect="light">手动认领</el-tag>
                <el-tag size="mini" type="info" class="ml-1">{{ row.goodsName || '通用包裹' }} ({{ row.weight }}kg)</el-tag>
              </div>
              <div class="customer-preview mt-2">
                <el-icon><User /></el-icon>
                <span class="font-bold">{{ row.receiverName }}</span>
                <span class="text-muted ml-1">· {{ row.receiverPhone }}</span>
              </div>
              <div class="time-preview text-xs text-muted mt-1">
                <el-icon class="mr-1"><Clock /></el-icon> 下单: {{ formatTime(row.createTime) }}
              </div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="服务地址" min-width="250">
          <template #default="{ row }">
            <div class="address-box">
              <div class="region-info text-xs text-muted mb-1">
                {{ row.receiverProvince }} {{ row.receiverCity }}
              </div>
              <div class="detail-addr flex-items-start">
                <el-icon color="#ef4444" class="mr-1 mt-1"><Location /></el-icon>
                <span class="text-sm font-bold">{{ row.receiverAddress }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="实效反馈" fixed="right" width="240">
          <template #default="{ row }">
            <!-- 待揽收：录入节点 + 异常报备 -->
            <div class="task-actions" v-if="taskType === 'pickup'">
              <el-button type="primary" size="small" @click="openScan(row)" class="action-btn">
                <el-icon class="mr-1"><Odometer /></el-icon> 录入揽收
              </el-button>
              <el-button type="danger" size="small" plain @click="openException(row)" class="action-btn">
                <el-icon class="mr-1"><Failed /></el-icon> 异常
              </el-button>
            </div>
            <!-- 运输中：查看轨迹 + 录入节点 -->
            <div class="task-actions" v-else-if="taskType === 'transit'">
              <el-tag type="primary" effect="plain" round class="mr-2">
                <el-icon class="mr-1"><Promotion /></el-icon> 运输中
              </el-tag>
              <el-button type="primary" size="small" @click="openScan(row)" class="action-btn">
                <el-icon class="mr-1"><Odometer /></el-icon> 录入节点
              </el-button>
            </div>
            <!-- 待派送：录入节点 + 放提货柜 + 异常 -->
            <div class="task-actions" v-else-if="taskType === 'delivery'">
              <el-button type="primary" size="small" @click="openScan(row)" class="action-btn">
                <el-icon class="mr-1"><Odometer /></el-icon> 派送
              </el-button>
              <el-button type="success" size="small" @click="openLockerDrop(row)" class="action-btn">
                <el-icon class="mr-1"><Box /></el-icon> 放提货柜
              </el-button>
              <el-button type="danger" size="small" plain @click="openException(row)" class="action-btn">
                <el-icon class="mr-1"><Failed /></el-icon> 异常
              </el-button>
            </div>
            <!-- 已完成：状态标签 -->
            <div v-else>
              <el-tag type="success" effect="dark" round>
                <el-icon class="mr-1"><SuccessFilled /></el-icon> 已签收
              </el-tag>
            </div>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-footer mt-4">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          :page-size="pageSize"
          v-model:current-page="currentPage"
          @current-change="fetchTasks"
        />
      </div>
    </el-card>

    <!-- 扫码录入弹窗 -->
    <el-dialog v-model="scanVisible" :title="scanDialogTitle" width="460px" custom-class="glass-dialog">
      <div class="scan-modal-body">
        <div class="scan-indicator mb-6">
          <div class="scan-line"></div>
          <el-icon size="60" color="var(--primary-color)"><FullScreen /></el-icon>
          <p class="text-xs opacity-60 mt-2">数字物流感知系统 (核心引擎运行中)</p>
        </div>
        
        <el-form :model="scanForm" label-position="top">
          <el-row :gutter="12">
            <el-col :span="12">
              <el-form-item label="流水单号">
                <el-input v-model="scanForm.orderNo" disabled class="mono-font" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="当前操作">
                <el-tag :type="scanActionTagType" effect="dark" size="large" class="w-full" style="text-align:center; font-size:14px; height:32px; line-height:32px;">
                  {{ scanActionLabel }}
                </el-tag>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="轨迹描述">
            <el-input 
              v-model="scanForm.nodeDesc" 
              type="textarea" 
              :rows="2"
              placeholder="系统已自动生成描述..."
            />
          </el-form-item>

          <!-- 隐藏的地理位置注入 -->
          <div v-show="false">
            <el-form-item label="地理位置注入 (经度, 纬度)">
              <div class="coords-box">
                <el-input-number v-model="scanForm.lng" :precision="6" :step="0.0001" controls-position="right" />
                <el-input-number v-model="scanForm.lat" :precision="6" :step="0.0001" controls-position="right" />
              </div>
            </el-form-item>
          </div>

          <!-- 智能路由流转建议：仅揽收/运输中页面显示 -->
          <div class="route-stepper mt-4 mb-4" v-if="taskType === 'pickup' || taskType === 'transit'">
            <div class="stepper-header mb-2 flex-between">
              <span class="text-xs font-bold text-primary"><el-icon><Guide /></el-icon> 智能路由流转建议</span>
              <el-tag size="small" type="info" round>全链路节点</el-tag>
            </div>
            <div class="steps-container">
              <div 
                v-for="(node, index) in plannedNodes" 
                :key="index"
                class="step-item"
                :class="{ 'is-next': index === currentStepIndex }"
                @click="applyRouteNode(node, index)"
              >
                <div class="step-icon">
                  <el-icon v-if="index < currentStepIndex"><CircleCheckFilled /></el-icon>
                  <span v-else>{{ index + 1 }}</span>
                </div>
                <div class="step-content">
                  <div class="step-title">{{ node.hubName }}</div>
                  <div class="step-desc text-xs">{{ node.actionType }}</div>
                </div>
                <el-button link type="primary" size="small" class="sync-btn">同步</el-button>
              </div>
            </div>
          </div>
        </el-form>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="scanVisible = false" round>取消</el-button>
          
          <!-- 常规模式：手动提交当前坐标 -->
          <el-button 
            v-if="plannedNodes.length === 0"
            type="primary" :loading="submitLoading" @click="submitScan" round class="submit-btn-glow"
          >
            {{ taskType === 'pickup' ? '确认揽收' : '确认派送' }}
          </el-button>
          
          <!-- 路由模拟模式：防呆设计，仅提供关闭按钮，强制用户点击节点同步 -->
          <el-button 
            v-else
            type="primary" @click="scanVisible = false" round
          >
            完成同步并关闭
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 驿站/提货柜代投弹窗 -->
    <el-dialog v-model="lockerVisible" title="智能提货柜代投" width="400px" custom-class="glass-dialog">
      <div class="p-2 text-center">
        <el-icon size="48" color="#10b981" class="mb-4"><Box /></el-icon>
        <p class="text-lg font-bold mb-2">生成取件码并结束派送</p>
        <p class="text-sm text-gray-500 mb-6">系统将自动通知用户凭取件码前往智能柜取件</p>
        
        <div class="pickup-code-display mb-6">
          <span class="text-3xl tracking-widest text-primary font-mono font-bold">{{ generatedCode }}</span>
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="lockerVisible = false" round>取消</el-button>
          <el-button type="success" :loading="submitLoading" @click="submitLockerDrop" round class="submit-btn-glow">
            确认放入提货柜
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 异常上报弹窗 -->
    <el-dialog v-model="exVisible" title="异常预警上报" width="400px">
      <div class="p-2">
        <div class="warning-banner mb-4">
          <el-icon><Warning /></el-icon>
          <span>异常上报后，运单将进入阻断状态需由管理员解除</span>
        </div>
        <el-form :model="exForm" label-position="top">
          <el-form-item label="影响单号">
            <el-input v-model="exForm.orderNo" disabled class="mono-font" />
          </el-form-item>
          <el-form-item label="异常分类 (必填)">
            <el-select v-model="exForm.exceptionType" class="w-full">
              <el-option label="包裹破损" value="包裹破损" />
              <el-option label="疑似丢件" value="疑似丢件" />
              <el-option label="客户拒收" value="客户拒收" />
              <el-option label="交通延误" value="交通延误" />
              <el-option label="其他异常" value="其他异常" />
            </el-select>
          </el-form-item>
          <el-form-item label="实况描述 (必填)">
            <el-input 
              v-model="exForm.description" 
              type="textarea" 
              :rows="4"
              placeholder="请详细描述外包装破损、丢包或收方拒收等原因..." 
            />
          </el-form-item>
          <el-form-item label="现场图证 (可选)">
            <el-upload
              class="anomaly-upload"
              action="/api/courier/upload"
              :on-success="handleUploadSuccess"
              :limit="1"
              list-type="picture-card"
            >
              <el-icon><Plus /></el-icon>
            </el-upload>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="exVisible = false" round>暂时返回</el-button>
          <el-button type="danger" :loading="submitLoading" @click="submitException" round>确认提交阻断申请</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive, computed } from 'vue'
import { useUserStore } from '../../store/user'
import { 
  Memo, Ship, User, Location, Odometer, Failed, FullScreen, Warning, Plus, Box, Guide, Van, Position, Clock, CircleCheckFilled, SuccessFilled, Promotion
} from '@element-plus/icons-vue'
import request from '../../api/request'
import dayjs from 'dayjs'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const stationName = computed(() => userStore.userInfo?.stationName || '核心枢纽站')

const tasks = ref([])
const loading = ref(false)
const taskType = ref('pickup')
const total = ref(0)
const currentPage = ref(1)
const pageSize = 10

const scanVisible = ref(false)
const exVisible = ref(false)
const lockerVisible = ref(false)
const submitLoading = ref(false)

const generatedCode = ref('')
const currentOrderNo = ref('')
const allHubs = ref([])
const selectedHubId = ref('')
const plannedNodes = ref([])
const currentStepIndex = ref(0)
const autoDispatchLoading = ref(false)

const scanForm = reactive({
  orderNo: '',
  actionType: '已揽收',
  nodeDesc: '',
  carrierVehicle: '',
  lng: null,
  lat: null
})

const exForm = reactive({
  orderNo: '',
  exceptionType: '包裹破损',
  description: '',
  imageUrl: ''
})

const handleUploadSuccess = (res) => {
  if (res.code === 200) {
    exForm.imageUrl = res.data
  }
}

const onHubChange = (hubId) => {
  const hub = allHubs.value.find(h => h.id === hubId)
  if (hub) {
    scanForm.lng = hub.lng
    scanForm.lat = hub.lat
    scanForm.actionType = '到达分拨中心'
    scanForm.nodeDesc = '到达' + hub.name
    ElMessage.success(`模拟成功：已切换至 ${hub.city} 枢纽坐标`)
  }
}

const fetchRoutePath = async (orderNo) => {
  try {
    const res = await request.get(`/api/trace/route-path/${orderNo}`)
    if (res.code === 200) {
      plannedNodes.value = res.data || []
      currentStepIndex.value = 0
      
      // 如果是揽收阶段且获取到了规划路径，自动定位到第一个节点（起运枢纽）
      if (taskType.value === 'pickup' && plannedNodes.value.length > 0) {
        const firstNode = plannedNodes.value[0]
        applyRouteNode(firstNode, 0)
      }
    }
  } catch (error) {
    console.error('加载预设路线失败', error)
  }
}

const applyRouteNode = async (node, index) => {
  // 直接提交该节点轨迹到后端，无需二次确认
  try {
    const traceData = {
      orderNo: scanForm.orderNo,
      actionType: node.actionType,
      nodeDesc: node.nodeDesc,
      lng: node.lng,
      lat: node.lat,
      carrierVehicle: node.carrierVehicle || ''
    }
    await request.post('/courier/trace/add', traceData)
    currentStepIndex.value = index + 1
    ElMessage.success({ message: `✅ 已同步节点：${node.hubName}`, plain: true })
    
    // 同步完最后一个节点后自动关闭弹窗并刷新列表
    if (index >= plannedNodes.value.length - 1) {
      scanVisible.value = false
      fetchTasks()
    }
  } catch (error) {
    ElMessage.error('节点同步失败，请重试')
  }
}

const fetchHubs = async () => {
  try {
    const res = await request.get('/api/trace/hubs')
    if (res.code === 200) {
      allHubs.value = res.data
    }
  } catch (error) {
    console.error('加载枢纽列表失败', error)
  }
}


const triggerAutoDispatch = async () => {
  autoDispatchLoading.value = true
  try {
    const res = await request.post('/api/trace/auto-dispatch', { orderNo: scanForm.orderNo })
    if (res.code === 200) {
      ElMessage.success('智能流转指令已下发！包裹将在云端自动流转，请去用户界面观察效果')
      scanVisible.value = false
    } else {
      ElMessage.error(res.message || '指令下发失败')
    }
  } catch (error) {
    ElMessage.error('服务请求异常')
  } finally {
    autoDispatchLoading.value = false
  }
}

const fetchTasks = async () => {
  loading.value = true
  try {
    const res = await request.get('/courier/tasks', {
      params: {
        type: taskType.value,
        pageNum: currentPage.value,
        pageSize: pageSize
      }
    })
    tasks.value = res.data.records
    total.value = res.data.total
  } catch (e) {
  } finally {
    loading.value = false
  }
}

const getStatusName = (s) => ['待发货', '已揽收', '运输中', '派送中', '已签收'][s] || '未知'
const formatTime = (t) => t ? dayjs(t).format('MM-DD HH:mm') : '-'

const scanDialogTitle = computed(() => {
  const titles = { pickup: '揽收录入', transit: '中转录入', delivery: '派送录入' }
  return titles[taskType.value] || '物流节点录入'
})

const scanActionLabel = computed(() => {
  const labels = { '已揽收': '📦 揽收取件', '正在派送': '🚚 末端派送', '到达分拨中心': '🏢 中转签入' }
  return labels[scanForm.actionType] || scanForm.actionType
})

const scanActionTagType = computed(() => {
  const types = { '已揽收': 'primary', '正在派送': 'success', '到达分拨中心': 'warning' }
  return types[scanForm.actionType] || 'info'
})

const openScan = (row) => {
  scanForm.orderNo = row.orderNo
  
  // 根据当前标签页自动确定操作类型
  if (taskType.value === 'pickup') {
    scanForm.actionType = '已揽收'
    scanForm.nodeDesc = '【揽收】货物已由快递员揽收，准备发出'
  } else if (taskType.value === 'transit') {
    scanForm.actionType = '到达分拨中心'
    scanForm.nodeDesc = '【中转】包裹已到达当前中转节点'
  } else {
    scanForm.actionType = '正在派送'
    scanForm.nodeDesc = '【派送】包裹正在派送中，请保持电话畅通'
  }
  
  // 已按要求移除抓取快递员真实坐标的逻辑
  
  // 加载该订单的预设路线
  fetchRoutePath(row.orderNo)
  
  scanVisible.value = true
}

const submitScan = async () => {
  if (!scanForm.actionType) return ElMessage.warning('请选择操作意图')
  submitLoading.value = true
  try {
    await request.post('/courier/trace/add', scanForm)
    ElMessage.success('全网轨迹同步成功')
    scanVisible.value = false
    fetchTasks()
  } catch (e) {
  } finally {
    submitLoading.value = false
  }
}

const openLockerDrop = (row) => {
  currentOrderNo.value = row.orderNo
  generatedCode.value = Math.floor(100000 + Math.random() * 900000).toString()
  lockerVisible.value = true
}

const submitLockerDrop = async () => {
  submitLoading.value = true
  try {
    const dropForm = {
      orderNo: currentOrderNo.value,
      actionType: '代投签收',
      nodeDesc: `【代投】包裹已安全放置于智能提货柜，取件码：${generatedCode.value}，请凭码取件。`,
      lng: null,
      lat: null
    }
    await request.post('/courier/trace/add', dropForm)
    ElMessage.success(`代投成功，取件码 ${generatedCode.value} 已推送给用户`)
    lockerVisible.value = false
    fetchTasks()
  } catch (e) {
  } finally {
    submitLoading.value = false
  }
}

const openException = (row) => {
  exForm.orderNo = row.orderNo
  exForm.exceptionType = '包裹破损'
  exForm.description = ''
  exForm.imageUrl = ''
  exVisible.value = true
}

const submitException = async () => {
  if (!exForm.description) return ElMessage.warning('决策依据：请填写异常描述')
  submitLoading.value = true
  try {
    await request.post('/exception/report', {
      orderNo: exForm.orderNo,
      exceptionType: exForm.exceptionType,
      description: exForm.description,
      photoUrl: exForm.imageUrl,
      reporterId: userStore.userInfo?.id,
      reporterName: userStore.userInfo?.username
    })
    ElMessage.success('异常工单已提交至后台处理中心')
    exVisible.value = false
    fetchTasks()
  } catch (e) {
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  fetchTasks()
  fetchHubs()
})
</script>

<style scoped>
.courier-tasks { padding: 24px; }

.header-section h2 { font-size: 1.8rem; margin-bottom: 4px; }

.status-tabs { display: inline-block; border-radius: 12px; }
:deep(.el-radio-button__inner) { border: none !important; border-radius: 8px !important; transition: 0.3s; }
:deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  box-shadow: 0 4px 10px var(--primary-glow) !important;
}

.premium-table { border-radius: 12px; overflow: hidden; border: 1px solid var(--border-light); }

.task-info { display: flex; flex-direction: column; }
.order-no { font-size: 0.95rem; color: var(--primary-color); }
.customer-preview { font-size: 0.8rem; color: var(--text-muted); display: flex; align-items: center; gap: 4px; }

.address-box { display: flex; align-items: flex-start; color: var(--text-main); font-weight: 500; line-height: 1.4; }

.task-actions { display: flex; gap: 8px; }
.action-btn { border-radius: 20px; font-weight: 700; }

.scan-modal-body { text-align: center; }
.scan-indicator { position: relative; padding: 20px 0; border: 1px dashed var(--border-light); border-radius: 12px; background: rgba(0,0,0,0.02); }
.scan-line { position: absolute; top: 0; left: 0; right: 0; height: 2px; background: var(--primary-color); animation: scanLoop 2s infinite linear; }
@keyframes scanLoop { 0% { top: 0; } 100% { top: 100%; } }

.coords-box { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
:deep(.el-input-number) { width: 100%; }

.warning-banner { 
  display: flex; align-items: center; gap: 8px; padding: 10px 16px; 
  background: #fef2f2; color: #b91c1c; border-radius: 8px; font-size: 0.8rem; font-weight: 600;
}

.pickup-code-display {
  background: #f0fdf4;
  border: 2px dashed #86efac;
  border-radius: 12px;
  padding: 16px;
  margin: 0 auto;
  width: 80%;
}

.text-center { text-align: center; }
.text-lg { font-size: 1.125rem; }
.text-xl { font-size: 1.25rem; }
.text-3xl { font-size: 2rem; }
.font-bold { font-weight: 700; }
.tracking-widest { letter-spacing: 0.25em; }
.text-primary { color: #3b82f6; }
.text-gray-500 { color: #6b7280; }

.submit-btn-glow { box-shadow: 0 4px 12px var(--primary-glow); }

.mono-font { font-family: 'Fira Code', monospace; }
.flex-between { display: flex; justify-content: space-between; align-items: center; }
.flex-center { display: flex; justify-content: center; align-items: center; }
.w-full { width: 100%; }
.ml-1 { margin-left: 4px; }
.ml-2 { margin-left: 8px; }
.mt-4 { margin-top: 16px; }
.mb-4 { margin-bottom: 16px; }

/* Route Stepper */
.route-stepper {
  background: #fdfcfe;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 14px;
  text-align: left;
}
.steps-container {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.step-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 12px;
  border-radius: 8px;
  background: #fff;
  border: 1px solid #f1f5f9;
  cursor: pointer;
  transition: 0.2s;
  position: relative;
}
.step-item:hover {
  background: #f8fafc;
  border-color: var(--primary-color);
}
.step-item.is-next {
  border: 2px solid var(--primary-color);
  background: #eff6ff;
}
.step-icon {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: #f1f5f9;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  font-weight: 800;
  color: #64748b;
}
.is-next .step-icon { background: var(--primary-color); color: #fff; }
.step-content { flex: 1; }
.step-title { font-size: 0.85rem; font-weight: 700; color: var(--text-main); }
.step-desc { color: var(--text-muted); }
.sync-btn { opacity: 0; transition: 0.2s; }
.step-item:hover .sync-btn { opacity: 1; }

.animate-fade { animation: fadeIn 0.6s ease-out; }
@keyframes fadeIn { from { opacity: 0; } to { opacity: 1; } }
</style>
