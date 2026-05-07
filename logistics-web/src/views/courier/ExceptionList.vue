<template>
  <div class="page-container">
    <div class="header-section">
      <div>
        <h2>异常上报中心</h2>
        <p class="subtitle">跟踪我上报的物流异常进度</p>
      </div>
      <el-button @click="fetchTickets" :loading="loading" plain>
        <el-icon><Refresh /></el-icon> 刷新状态
      </el-button>
    </div>

    <el-card class="glass-card">
      <el-table :data="ticketList" v-loading="loading">
        <el-table-column label="关联运单" min-width="150">
          <template #default="{ row }">
            <span class="mono-font text-primary font-bold">{{ row.orderNo }}</span>
          </template>
        </el-table-column>
        
        <el-table-column label="异常类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.exceptionType)" effect="light">
              {{ row.exceptionType }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="现场描述" min-width="250" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="text-gray-600">{{ row.description }}</span>
          </template>
        </el-table-column>

        <el-table-column label="处理进度" width="140">
          <template #default="{ row }">
            <div class="status-indicator">
              <el-icon :class="['status-icon', getStatusClass(row.status)]">
                <component :is="getStatusIcon(row.status)" />
              </el-icon>
              <span :class="getStatusClass(row.status)">{{ getStatusText(row.status) }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="后台反馈" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.auditRemark" class="audit-remark">
              <el-icon><ChatLineSquare /></el-icon> {{ row.auditRemark }}
            </span>
            <span v-else class="text-gray-400">等待处理反馈</span>
          </template>
        </el-table-column>

        <el-table-column label="上报时间" width="160">
          <template #default="{ row }">
            <span class="text-sm text-gray-500">{{ row.createTime }}</span>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap mt-4">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          v-model:current-page="currentPage"
          :page-size="pageSize"
          @current-change="fetchTickets"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '../../store/user'
import request from '../../api/request'
import { Refresh, WarningFilled, SuccessFilled, InfoFilled, ChatLineSquare } from '@element-plus/icons-vue'

const userStore = useUserStore()
const loading = ref(false)
const ticketList = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = 10

const fetchTickets = async () => {
  if (!userStore.userInfo?.id) return
  loading.value = true
  try {
    const res = await request.get('/exception/myPage', {
      params: {
        current: currentPage.value,
        size: pageSize,
        reporterId: userStore.userInfo.id
      }
    })
    ticketList.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const getTypeTag = (type) => {
  if (type.includes('破损')) return 'danger'
  if (type.includes('丢')) return 'danger'
  if (type.includes('拒收')) return 'warning'
  return 'info'
}

const getStatusText = (status) => {
  const map = { 0: '后台待审', 1: '处理中', 2: '已解决', 3: '已驳回' }
  return map[status] || '未知'
}

const getStatusClass = (status) => {
  const map = { 0: 'text-warning', 1: 'text-primary', 2: 'text-success', 3: 'text-danger' }
  return map[status] || 'text-gray-500'
}

const getStatusIcon = (status) => {
  if (status === 2) return SuccessFilled
  if (status === 0 || status === 1) return InfoFilled
  return WarningFilled
}

onMounted(() => {
  fetchTickets()
})
</script>

<style scoped>
.page-container {
  padding: 24px;
}

.header-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.header-section h2 {
  font-size: 1.5rem;
  margin: 0 0 4px 0;
  color: #1e293b;
}

.subtitle {
  color: #64748b;
  font-size: 0.9rem;
  margin: 0;
}

.mono-font {
  font-family: monospace;
}

.font-bold {
  font-weight: 600;
}

.text-primary { color: #3b82f6; }
.text-warning { color: #f59e0b; }
.text-success { color: #10b981; }
.text-danger { color: #ef4444; }
.text-gray-400 { color: #9ca3af; }
.text-gray-500 { color: #6b7280; }
.text-gray-600 { color: #4b5563; }

.status-indicator {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 600;
}

.status-icon {
  font-size: 16px;
}

.audit-remark {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  background: #f8fafc;
  padding: 4px 8px;
  border-radius: 6px;
  border: 1px solid #e2e8f0;
  color: #334155;
  font-size: 0.85rem;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
}
</style>
