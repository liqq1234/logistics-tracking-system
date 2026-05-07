<template>
  <div class="user-orders animate-fade">
    <div class="header-section mb-6">
      <h2 class="text-gradient">订单追踪与管理</h2>
      <p class="text-muted">实时管理您的寄/收件订单，反馈服务体验</p>
    </div>

    <!-- 顶部统计/过滤器联合体 -->
    <div class="filter-bar glass-card mb-6 p-4">
      <div class="flex-between">
        <div class="left-stats">
          <span class="muted-text">订单汇总: </span>
          <span class="highlight-text">{{ total }}</span>
        </div>
        <el-tabs v-model="statusFilter" class="tab-filter" @tab-change="fetchOrders">
          <el-tab-pane label="全量" name="all" />
          <el-tab-pane label="待揽收" name="pending" />
          <el-tab-pane label="运输中" name="transporting" />
          <el-tab-pane label="已归档" name="finished" />
        </el-tabs>
      </div>
    </div>

    <!-- 订单列表展示区 -->
    <div class="order-list-grid" v-loading="loading">
      <el-row :gutter="20">
        <el-col :span="24" v-for="order in orders" :key="order.orderNo" class="mb-4">
          <div class="order-item-card glass-card hover-glow">
            <div class="item-header">
              <div class="order-id">
                <el-icon class="mr-1"><Ticket /></el-icon>
                <span class="mono-font">{{ order.orderNo }}</span>
              </div>
              <div class="order-status" :class="statusClass[order.status]">
                <span class="status-dot"></span>
                {{ getStatusName(order.status) }}
                <el-icon v-if="order.isException" class="exception-warn"><WarningFilled /></el-icon>
              </div>
            </div>

            <div class="item-body">
              <div class="location-flow">
                <div class="node">
                  <div class="node-label">发货方</div>
                  <div class="node-name">{{ order.senderName }}</div>
                </div>
                <div class="flow-line">
                  <el-icon><Right /></el-icon>
                  <div class="dashed-border"></div>
                </div>
                <div class="node">
                  <div class="node-label">收货方</div>
                  <div class="node-name">{{ order.receiverName }}</div>
                </div>
              </div>

              <div class="meta-info">
                <div class="meta-item">
                  <span class="label">下单时间:</span>
                  <span class="val">{{ formatTime(order.createTime) }}</span>
                </div>
                <div class="meta-item">
                  <span class="label">联系方式:</span>
                  <span class="val">{{ order.receiverPhone }}</span>
                </div>
              </div>
            </div>

            <div class="item-footer">
              <el-button type="primary" link @click="$router.push(`/trace/${order.orderNo}`)">
                <el-icon class="mr-1"><Position /></el-icon> 实时追踪
              </el-button>
              
              <div class="actions">
                <el-button 
                  v-if="order.status === 2 || order.status === 3" 
                  type="success" 
                  round
                  size="small" 
                  @click="handleConfirm(order)"
                >确认签收</el-button>
                
                <el-button 
                  v-if="order.status === 4 && order.scoreSpeed === 0" 
                  type="warning" 
                  plain
                  round
                  size="small" 
                  @click="showReview(order)"
                >评价服务</el-button>
                
                <div v-if="order.status === 4 && order.scoreSpeed > 0" class="reviewed-tag">
                  <el-icon><CircleCheck /></el-icon> 已评价
                </div>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-empty v-if="!loading && orders.length === 0" description="暂无相关物流记录" />
      
      <div class="pagination-wrap mt-4" v-if="total > 0">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          :page-size="pageSize"
          v-model:current-page="currentPage"
          @current-change="fetchOrders"
        />
      </div>
    </div>

    <!-- 评价弹窗：采用毛玻璃模态 -->
    <el-dialog v-model="reviewVisible" title="服务质量反馈" width="380px" custom-class="glass-dialog">
      <div class="review-dialog-body">
        <div class="order-summary mb-4">
          <span class="label">评价订单:</span>
          <span class="val mono-font">{{ reviewForm.orderNo }}</span>
        </div>
        <el-form :model="reviewForm" label-position="top">
          <el-form-item label="时效感知 (物流速度)">
            <el-rate v-model="reviewForm.speedScore" :texts="['极慢', '较慢', '一般', '较快', '极速']" show-text />
          </el-form-item>
          <el-form-item label="网点服务 (人员态度)">
            <el-rate v-model="reviewForm.serviceScore" :texts="['差劲', '不满意', '普通', '满意', '非常棒']" show-text />
          </el-form-item>
          <el-form-item label="详细评价内容">
            <el-input v-model="reviewForm.reviewContent" type="textarea" :rows="3" placeholder="您的建议是我们前进的动力..." />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="reviewVisible = false" round>取消</el-button>
          <el-button type="primary" @click="submitReview" :loading="reviewLoading" round class="submit-btn-glow">
            提交宝贵意见
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import request from '../../api/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Ticket, Right, Position, WarningFilled, CircleCheck, Ticket as TicketIcon } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const orders = ref([])
const loading = ref(false)
const statusFilter = ref('all')
const total = ref(0)
const currentPage = ref(1)
const pageSize = 10

const reviewVisible = ref(false)
const reviewLoading = ref(false)
const reviewForm = reactive({
  orderNo: '',
  speedScore: 5,
  serviceScore: 5,
  reviewContent: ''
})

const statusClass = ['status-0', 'status-1', 'status-2', 'status-3', 'status-4']

const fetchOrders = async () => {
  loading.value = true
  try {
    const res = await request.get('/user/orders', {
      params: {
        type: statusFilter.value,
        pageNum: currentPage.value,
        pageSize: pageSize
      }
    })
    orders.value = res.data.records
    total.value = res.data.total
  } catch (e) {
  } finally {
    loading.value = false
  }
}

const handleConfirm = (row) => {
  ElMessageBox.confirm('您确定已收到包裹且完好无损吗？', '确认签收', {
    confirmButtonText: '确定签收',
    cancelButtonText: '取消',
    type: 'success',
    roundButton: true
  }).then(async () => {
    await request.post('/user/orders/confirm', { orderNo: row.orderNo })
    ElMessage.success({ message: '确认成功！感谢您选择智流物流', plain: true })
    fetchOrders()
  })
}

const showReview = (row) => {
  reviewForm.orderNo = row.orderNo
  reviewForm.speedScore = 5
  reviewForm.serviceScore = 5
  reviewForm.reviewContent = ''
  reviewVisible.value = true
}

const submitReview = async () => {
  reviewLoading.value = true
  try {
    await request.post('/user/orders/review', reviewForm)
    ElMessage.success('您的评价将推进我们做得更好')
    reviewVisible.value = false
    fetchOrders()
  } catch (e) {
  } finally {
    reviewLoading.value = false
  }
}

const getStatusName = (s) => {
  const names = ['待发货', '已揽收', '运输中', '正在派送', '已签收']
  return names[s] || '未知'
}

const formatTime = (t) => dayjs(t).format('YYYY-MM-DD HH:mm')

onMounted(fetchOrders)
</script>

<style scoped>
.user-orders { padding: 24px; }

.header-section h2 { font-size: 1.8rem; margin-bottom: 8px; }

.left-stats .muted-text { color: var(--text-muted); font-size: 0.9rem; }
.left-stats .highlight-text { font-size: 1.2rem; font-weight: 800; color: var(--primary-color); margin-left: 8px; }

.tab-filter :deep(.el-tabs__header) { margin-bottom: 0; border: none; }
.tab-filter :deep(.el-tabs__nav-wrap::after) { display: none; }
.tab-filter :deep(.el-tabs__item) { font-size: 0.95rem; font-weight: 600; }

.order-item-card {
  padding: 24px; display: flex; flex-direction: column; gap: 20px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.item-header { display: flex; justify-content: space-between; align-items: center; }
.order-id { display: flex; align-items: center; font-size: 1rem; color: var(--text-main); }
.mono-font { font-family: 'Fira Code', monospace; font-weight: 600; }

.order-status {
  display: flex; align-items: center; gap: 8px; padding: 4px 14px;
  border-radius: 20px; font-size: 0.85rem; font-weight: 700;
}
.status-dot { width: 6px; height: 6px; border-radius: 50%; background: currentColor; }

.status-0 { background: #f1f5f9; color: #64748b; }
.status-1 { background: #eff6ff; color: #3b82f6; }
.status-2 { background: #f5f3ff; color: #8b5cf6; }
.status-3 { background: #fffbeb; color: #f59e0b; }
.status-4 { background: #ecfdf5; color: #10b981; }

.exception-warn { color: #ef4444; margin-left: 4px; animation: blink 1.5s infinite; }
@keyframes blink { 0% { opacity: 1; } 50% { opacity: 0.3; } 100% { opacity: 1; } }

.location-flow { 
  display: flex; align-items: center; gap: 32px; 
  background: rgba(248, 250, 252, 0.5); padding: 20px; border-radius: 12px;
}
.node-label { font-size: 0.75rem; color: var(--text-muted); margin-bottom: 4px; }
.node-name { font-weight: 700; font-size: 1.1rem; color: var(--text-main); }

.flow-line { flex: 1; display: flex; align-items: center; gap: 8px; color: var(--border-light); }
.dashed-border { flex: 1; height: 1px; border-top: 2px dashed currentColor; }

.meta-info { display: flex; gap: 40px; }
.meta-item .label { font-size: 0.8rem; color: var(--text-muted); margin-right: 8px; }
.meta-item .val { font-size: 0.85rem; font-weight: 500; }

.item-footer { 
  border-top: 1px solid var(--border-light); padding-top: 16px; 
  display: flex; justify-content: space-between; align-items: center;
}

.reviewed-tag { display: flex; align-items: center; gap: 4px; color: var(--text-muted); font-size: 0.85rem; font-weight: 600; }

.pagination-wrap { display: flex; justify-content: center; }

.review-dialog-body { padding: 10px 0; }
.order-summary .label { font-size: 0.85rem; color: var(--text-muted); margin-right: 12px; }
.order-summary .val { color: var(--primary-color); }

.submit-btn-glow { box-shadow: 0 4px 12px var(--primary-glow); }

.animate-fade { animation: slideUp 0.6s ease-out; }
@keyframes slideUp { from { opacity: 0; transform: translateY(20px); } to { opacity: 1; transform: translateY(0); } }

.mb-4 { margin-bottom: 16px; }
.mb-6 { margin-bottom: 24px; }
.mt-4 { margin-top: 16px; }
.mr-1 { margin-right: 4px; }
.p-4 { padding: 16px; }
</style>
