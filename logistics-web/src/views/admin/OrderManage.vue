<template>
  <div class="admin-orders animate-fade">
    <div class="header-section mb-6">
      <h2 class="text-gradient">全网运单调度核心</h2>
      <p class="text-muted">实时监控全链路物流状态，及时响应异常波动</p>
    </div>

    <!-- 顶层 Bento 统计 -->
    <div class="bento-stats mb-6">
      <div class="stat-box glass-card mini blue">
        <span class="label">当前总单量</span>
        <div class="value">{{ total }}</div>
      </div>
      <div class="stat-box glass-card mini red">
        <span class="label">待处理异常</span>
        <div class="value">{{ exceptions.filter(e => e.status === 1).length }}</div>
      </div>
    </div>

    <!-- 运单列表区 -->
    <el-card class="glass-card main-list-card">
      <template #header>
        <div class="flex-between">
          <div class="title-with-icon">
            <el-icon class="mr-2"><Box /></el-icon>
            <span>流转中运单</span>
          </div>
          <div class="search-compact">
            <el-input
              v-model="queryParam.orderNo"
              placeholder="搜索单号..."
              class="compact-input"
              @keyup.enter="handleSearch"
            >
              <template #prefix><el-icon><Search /></el-icon></template>
            </el-input>
            <el-button :icon="Filter" @click="showFilter = !showFilter" circle />
          </div>
        </div>
      </template>

      <!-- 展开式过滤器 -->
      <transition name="el-zoom-in-top">
        <div v-if="showFilter" class="expanded-filter glass-card mb-4">
          <el-form :inline="true" :model="queryParam" size="small" class="p-4">
            <el-form-item label="收件手机">
              <el-input v-model="queryParam.receiverPhone" placeholder="手机号" clearable />
            </el-form-item>
            <el-form-item label="状态流向">
              <el-select v-model="queryParam.status" placeholder="流向过滤" clearable style="width: 120px">
                <el-option label="待发货" :value="0" />
                <el-option label="已揽收" :value="1" />
                <el-option label="运输中" :value="2" />
                <el-option label="派送中" :value="3" />
                <el-option label="已签收" :value="4" />
              </el-select>
            </el-form-item>
            <el-form-item label="深度异常">
              <el-switch v-model="queryParam.isException" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSearch">应用筛选</el-button>
              <el-button @click="resetQuery">重置条件</el-button>
            </el-form-item>
          </el-form>
        </div>
      </transition>

      <el-table :data="orders" v-loading="loading" class="premium-table">
        <el-table-column prop="orderNo" label="运单流水号" min-width="170">
          <template #default="{ row }">
            <span class="mono-font">{{ row.orderNo }}</span>
          </template>
        </el-table-column>
        <el-table-column label="收寄节点" min-width="200">
          <template #default="{ row }">
            <div class="node-flow">
              <span class="node">{{ row.senderName }}</span>
              <el-icon class="mx-1"><Right /></el-icon>
              <span class="node active">{{ row.receiverName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="节点时戳" min-width="160">
          <template #default="{ row }">
            <span class="text-sm opacity-60">{{ formatTime(row.createTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="物流状态" width="120">
          <template #default="{ row }">
            <div class="status-badge" :class="statusClass[row.status]">
              <span class="dot"></span>
              {{ getStatusName(row.status) }}
            </div>
          </template>
        </el-table-column>
        <el-table-column label="健康度" width="100">
          <template #default="{ row }">
            <el-tooltip v-if="row.isException" content="检测到物流延迟或包裹受损">
              <el-tag type="danger" size="small" effect="dark" class="pulse">❗ 异常</el-tag>
            </el-tooltip>
            <el-tag v-else type="success" size="small" effect="dark">✓ 正常</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="满意度" width="100">
          <template #default="{ row }">
            <div v-if="row.scoreSpeed > 0" class="rating-mini">
              <el-icon color="#f59e0b"><StarFilled /></el-icon>
              <span>{{ ((row.scoreSpeed + row.scoreService) / 2).toFixed(1) }}</span>
            </div>
            <span v-else class="opacity-30">-</span>
          </template>
        </el-table-column>
        <el-table-column label="调度" fixed="right" width="100">
          <template #default="{ row }">
            <el-button type="primary" link @click="$router.push(`/trace/${row.orderNo}`)">
              踪迹 <el-icon class="ml-1"><Position /></el-icon>
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-footer">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          :page-size="pageSize"
          v-model:current-page="currentPage"
          @current-change="handleSearch"
        />
      </div>
    </el-card>

    <!-- 优先级：异常阻断处理区 -->
    <div class="exception-center mt-6">
      <div class="section-title mb-4">
        <el-icon color="#ef4444" class="mr-2"><WarningFilled /></el-icon>
        <span>异常阻断干预 (High Priority)</span>
      </div>
      <el-row :gutter="20">
        <el-col :span="12" v-for="ex in exceptions.filter(e => e.status === 1)" :key="ex.id">
          <div class="exception-item glass-card mb-3">
            <div class="ex-left">
              <span class="ex-order mono-font">{{ ex.orderNo }}</span>
              <p class="ex-desc">{{ ex.description }}</p>
              <!-- 新增：图片证据预览 -->
              <div v-if="ex.imageUrl" class="ex-image mt-2">
                <el-image 
                  :src="ex.imageUrl" 
                  :preview-src-list="[ex.imageUrl]"
                  class="preview-img"
                  fit="cover"
                />
              </div>
            </div>
            <el-button type="danger" size="small" plain @click="handleResolve(ex)">解除阻断</el-button>
          </div>
        </el-col>
        <el-col :span="24" v-if="exceptions.filter(e => e.status === 1).length === 0">
          <div class="empty-placeholder glass-card">
            <el-icon size="40" class="opacity-20"><CircleCheckFilled /></el-icon>
            <p>全网处于健康流转状态，暂无待处理阻断</p>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { Search, Filter, Box, Right, Position, StarFilled, WarningFilled, CircleCheckFilled } from '@element-plus/icons-vue'
import request from '../../api/request'
import dayjs from 'dayjs'
import { ElMessage, ElMessageBox } from 'element-plus'

const orders = ref([])
const exceptions = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = 10
const showFilter = ref(false)

const queryParam = reactive({
  orderNo: '',
  receiverPhone: '',
  status: null,
  isException: false
})

const statusClass = ['status-pending', 'status-received', 'status-shipping', 'status-delivering', 'status-finished']

const handleSearch = async () => {
  loading.value = true
  try {
    const res = await request.post('/admin/orders/search', queryParam, {
      params: { pageNum: currentPage.value, pageSize }
    })
    orders.value = res.data.records
    total.value = res.data.total
  } catch (e) {
  } finally {
    loading.value = false
  }
}

const fetchExceptions = async () => {
  try {
    const res = await request.get('/admin/exceptions')
    exceptions.value = res.data.records
  } catch (e) {}
}

const handleResolve = (row) => {
  ElMessageBox.prompt('管控决策备注', '人工异常干预', {
    confirmButtonText: '执行决策',
    cancelButtonText: '取消',
    inputPlaceholder: '例如：已协调网点加急补发，单号关联正常。'
  }).then(async ({ value }) => {
    await request.post('/admin/exceptions/resolve', { id: row.id, result: value })
    ElMessage.success('干预决策已记录，阻断状态已解除')
    handleSearch()
    fetchExceptions()
  })
}

const resetQuery = () => {
  queryParam.orderNo = ''
  queryParam.receiverPhone = ''
  queryParam.status = null
  queryParam.isException = false
  handleSearch()
}

const getStatusName = (s) => ['待发货', '已揽收', '运输中', '派送中', '已签收'][s] || '未知'
const formatTime = (t) => dayjs(t).format('YYYY-MM-DD HH:mm')

onMounted(() => {
  handleSearch()
  fetchExceptions()
})
</script>

<style scoped>
.admin-orders { padding: 24px; }

.header-section h2 { font-size: 1.8rem; margin-bottom: 8px; }

.bento-stats { display: flex; gap: 16px; }
.stat-box {
  flex: 1; padding: 20px;
  display: flex; flex-direction: column; gap: 4px;
}
.stat-box.blue { border-left: 4px solid #3b82f6; }
.stat-box.red { border-left: 4px solid #ef4444; }
.stat-box .label { font-size: 0.85rem; color: var(--text-muted); }
.stat-box .value { font-size: 1.5rem; font-weight: 800; color: var(--text-main); }

.title-with-icon { display: flex; align-items: center; font-weight: 700; }

.search-compact { display: flex; gap: 12px; }
.compact-input { width: 220px; }

.expanded-filter {
  background: rgba(255,255,255,0.4);
  backdrop-filter: blur(8px);
  border: 1px dashed var(--border-light);
}

.premium-table {
  border-radius: 12px; overflow: hidden;
  border: 1px solid var(--border-light);
}

.mono-font { font-family: 'Fira Code', monospace; letter-spacing: -0.5px; font-weight: 500; }

.node-flow { display: flex; align-items: center; font-size: 0.9rem; }
.node { color: var(--text-muted); }
.node.active { color: var(--text-main); font-weight: 600; }

.status-badge {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 4px 12px; border-radius: 20px; font-size: 0.8rem; font-weight: 600;
  background: #f1f5f9; color: #64748b;
}
.status-badge .dot { width: 6px; height: 6px; border-radius: 50%; background: currentColor; }

.status-pending { color: #64748b; background: #f1f5f9; }
.status-received { color: #3b82f6; background: #eff6ff; }
.status-shipping { color: #8b5cf6; background: #f5f3ff; }
.status-delivering { color: #f59e0b; background: #fffbeb; }
.status-finished { color: #10b981; background: #ecfdf5; }

.rating-mini { display: flex; align-items: center; gap: 4px; font-weight: 700; color: #f59e0b; }

.section-title { display: flex; align-items: center; font-weight: 700; font-size: 1rem; }

.exception-item {
  padding: 16px; display: flex; justify-content: space-between; align-items: center;
  border: 1px solid rgba(239, 68, 68, 0.1);
}
.ex-order { font-size: 0.9rem; color: #ef4444; }
.ex-desc { font-size: 0.85rem; color: var(--text-muted); margin: 4px 0 0; }
.preview-img { width: 80px; height: 60px; border-radius: 8px; border: 1px solid var(--border-light); }

.empty-placeholder {
  height: 120px; display: flex; flex-direction: column; align-items: center; justify-content: center;
  color: var(--text-muted); font-size: 0.9rem; gap: 8px;
}

.pulse { animation: pulse-shadow 2s infinite; }
@keyframes pulse-shadow {
  0% { box-shadow: 0 0 0 0 rgba(239, 68, 68, 0.4); }
  70% { box-shadow: 0 0 0 10px rgba(239, 68, 68, 0); }
  100% { box-shadow: 0 0 0 0 rgba(239, 68, 68, 0); }
}

.flex-between { display: flex; justify-content: space-between; align-items: center; }
.mx-1 { margin-left: 4px; margin-right: 4px; }
.mr-2 { margin-right: 8px; }
.ml-1 { margin-left: 4px; }
.mt-6 { margin-top: 24px; }
.mb-6 { margin-bottom: 24px; }
.mb-4 { margin-bottom: 16px; }
.opacity-60 { opacity: 0.6; }
.opacity-30 { opacity: 0.3; }
.opacity-20 { opacity: 0.2; }
.text-sm { font-size: 0.875rem; }
.p-4 { padding: 16px; }
</style>
