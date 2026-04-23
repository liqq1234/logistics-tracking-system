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
            <el-radio-button value="delivery">
              <el-icon class="mr-1"><Ship /></el-icon> 待派送
            </el-radio-button>
          </el-radio-group>
        </div>
      </div>
    </div>

    <!-- 任务流水表格区 -->
    <el-card class="glass-card main-list-card">
      <el-table :data="tasks" v-loading="loading" class="premium-table">
        <el-table-column label="任务详单" min-width="200">
          <template #default="{ row }">
            <div class="task-info">
              <span class="order-no mono-font">{{ row.orderNo }}</span>
              <div class="customer-preview mt-1">
                <el-icon><User /></el-icon>
                <span>{{ row.receiverName }} · {{ row.receiverPhone }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="服务地址" min-width="250">
          <template #default="{ row }">
            <div class="address-box">
              <el-icon color="#ef4444" class="mr-1"><Location /></el-icon>
              <span class="text-sm">{{ row.receiverAddress }}</span>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="实效反馈" fixed="right" width="220">
          <template #default="{ row }">
            <div class="task-actions">
              <el-button 
                type="primary" 
                size="small" 
                @click="openScan(row)"
                class="action-btn"
              >
                <el-icon class="mr-1"><Odometer /></el-icon> 录入节点
              </el-button>
              <el-button 
                type="danger" 
                size="small" 
                plain 
                @click="openException(row)"
                class="action-btn"
              >
                <el-icon class="mr-1"><Failed /></el-icon> 异常报备
              </el-button>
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
    <el-dialog v-model="scanVisible" title="数字物流节点录入" width="460px" custom-class="glass-dialog">
      <div class="scan-modal-body">
        <div class="scan-indicator mb-6">
          <div class="scan-line"></div>
          <el-icon size="60" color="var(--primary-color)"><FullScreen /></el-icon>
          <p class="text-xs opacity-60 mt-2">数字扫描头监控中 (模拟器环境)</p>
        </div>
        
        <el-form :model="scanForm" label-position="top">
          <el-row :gutter="12">
            <el-col :span="12">
              <el-form-item label="流水单号">
                <el-input v-model="scanForm.orderNo" disabled class="mono-font" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="操作流转" required>
                <el-select v-model="scanForm.actionType" class="w-full">
                  <el-option label="收件揽收" value="已揽收" />
                  <el-option label="末端派送" value="正在派送" />
                  <el-option label="中转签入" value="到达分拨中心" />
                  <el-option label="节点签离" value="离开网点" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="动态轨迹文案库">
            <el-input 
              v-model="scanForm.nodeDesc" 
              type="textarea" 
              :rows="3"
              placeholder="请输入节点具体描述..."
            />
          </el-form-item>

          <el-form-item label="地理位置注入 (经度, 纬度)">
            <div class="coords-box">
              <el-input-number v-model="scanForm.lng" :precision="6" :step="0.0001" controls-position="right" />
              <el-input-number v-model="scanForm.lat" :precision="6" :step="0.0001" controls-position="right" />
            </div>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="scanVisible = false" round>取消</el-button>
          <el-button type="primary" :loading="submitLoading" @click="submitScan" round class="submit-btn-glow">
            立即同步全网轨迹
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
  Memo, Ship, User, Location, Odometer, Failed, FullScreen, Warning, Plus
} from '@element-plus/icons-vue'
import request from '../../api/request'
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
const submitLoading = ref(false)

const scanForm = reactive({
  orderNo: '',
  actionType: '已揽收',
  nodeDesc: '',
  lng: 116.397428,
  lat: 39.90923
})

const exForm = reactive({
  orderNo: '',
  description: '',
  imageUrl: ''
})

const handleUploadSuccess = (res) => {
  if (res.code === 200) {
    exForm.imageUrl = res.data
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

const openScan = (row) => {
  scanForm.orderNo = row.orderNo
  scanForm.actionType = taskType.value === 'pickup' ? '已揽收' : '正在派送'
  scanForm.nodeDesc = taskType.value === 'pickup' ? '【揽收】货物已由快递员揽收，准备发出' : '【派送】包裹正在派送中，请保持电话畅通'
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

const openException = (row) => {
  exForm.orderNo = row.orderNo
  exForm.description = ''
  exVisible.value = true
}

const submitException = async () => {
  if (!exForm.description) return ElMessage.warning('决策依据：请填写异常描述')
  submitLoading.value = true
  try {
    await request.post('/courier/exception/report', {
      orderNo: exForm.orderNo,
      type: '运输异常', // 默认类型，或者可以增加一个选择框
      content: exForm.description,
      imageUrl: exForm.imageUrl
    })
    ElMessage.error({ message: '异常报告已发送至后台调度中心', plain: true })
    exVisible.value = false
    fetchTasks()
  } catch (e) {
  } finally {
    submitLoading.value = false
  }
}

onMounted(fetchTasks)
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

.submit-btn-glow { box-shadow: 0 4px 12px var(--primary-glow); }

.mono-font { font-family: 'Fira Code', monospace; }
.flex-between { display: flex; justify-content: space-between; align-items: center; }
.mt-1 { margin-top: 4px; }
.mt-4 { margin-top: 16px; }
.mr-1 { margin-right: 4px; }
.mb-4 { margin-bottom: 16px; }
.mb-6 { margin-bottom: 24px; }
.p-1 { padding: 4px; }
.p-2 { padding: 8px; }
.w-full { width: 100%; }

.animate-fade { animation: fadeIn 0.6s ease-out; }
@keyframes fadeIn { from { opacity: 0; } to { opacity: 1; } }
</style>
